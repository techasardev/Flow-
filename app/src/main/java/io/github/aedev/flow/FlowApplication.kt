package io.github.aedev.flow

import androidx.media3.common.util.UnstableApi
import io.github.aedev.flow.data.model.ShortVideo
import io.github.aedev.flow.data.shorts.ShortPlaybackStreams
import io.github.aedev.flow.player.shorts.ShortsPlayerPool
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import io.github.aedev.flow.data.shorts.ShortsStreamResolver
import io.github.aedev.flow.ui.screens.shorts.shortsTargetHeight
import io.github.aedev.flow.ui.screens.shorts.isOnWifi
import coil3.request.ImageRequest
import io.github.aedev.flow.data.local.HomeFeedCacheFilters
import io.github.aedev.flow.data.local.HomeFeedCacheRepository
import io.github.aedev.flow.data.shorts.ShortsFeedRepository
import io.github.aedev.flow.ui.screens.home.HomeFeedCache
import kotlinx.coroutines.delay
import android.app.Application
import android.content.Context
import android.util.Log
import androidx.compose.material3.ComposeMaterial3Flags
import androidx.compose.material3.ExperimentalMaterial3Api
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import dagger.hilt.android.HiltAndroidApp
import io.github.aedev.flow.data.local.PlayerPreferences
import io.github.aedev.flow.data.profile.ActiveProfile
import io.github.aedev.flow.data.profile.PostSwitchWork
import io.github.aedev.flow.data.profile.ProfileWebView
import io.github.aedev.flow.data.repository.YouTubePlaylistRepository
import io.github.aedev.flow.data.repository.YouTubeRepository
import io.github.aedev.flow.innertube.ChannelBrowseCache
import io.github.aedev.flow.innertube.InnerTubeBodyGate
import io.github.aedev.flow.innertube.YouTube
import io.github.aedev.flow.network.AppProxyManager
import io.github.aedev.flow.network.VpnStateMonitor
import io.github.aedev.flow.notification.NotificationHelper
import io.github.aedev.flow.platform.memory.DeviceTier
import io.github.aedev.flow.player.GlobalPlayerState
import io.github.aedev.flow.player.PlaybackShutdown
import io.github.aedev.flow.player.SleepTimerManager
import io.github.aedev.flow.player.stream.StreamClientChoice
import io.github.aedev.flow.ui.screens.home.HomeFeedLanguageReset
import io.github.aedev.flow.utils.ActivityCreationBreadcrumbs
import io.github.aedev.flow.utils.AppLanguageManager
import io.github.aedev.flow.utils.FlowCrashHandler
import io.github.aedev.flow.utils.NetworkState
import io.github.aedev.flow.utils.PerformanceDispatcher
import io.github.aedev.flow.utils.cipher.PipePipeNsigDecoder
import io.github.aedev.flow.utils.contentYouTubeLocale
import io.github.aedev.flow.utils.potoken.VisitorIdentityStore
import io.github.aedev.flow.utils.potoken.WebPoTokenSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class FlowApplication :
    Application(),
    SingletonImageLoader.Factory {
    @Inject
    lateinit var imageLoader: dagger.Lazy<ImageLoader>

    @Inject
    lateinit var playlistRepository: YouTubePlaylistRepository

    @Inject
    lateinit var vpnStateMonitor: VpnStateMonitor

    @Inject
    lateinit var visitorIdentityStore: VisitorIdentityStore

    @Inject
    internal lateinit var homeFeedLanguageReset: HomeFeedLanguageReset

    @Inject
    lateinit var postSwitchWork: PostSwitchWork

    @Inject
    lateinit var deviceTier: DeviceTier

    @Inject
    lateinit var youTubeRepository: dagger.Lazy<YouTubeRepository>

    @Inject
    lateinit var homeFeedCacheRepository: dagger.Lazy<HomeFeedCacheRepository>

    @Inject
    lateinit var shortsFeedRepository: dagger.Lazy<ShortsFeedRepository>

    @Inject
    lateinit var shortsStreamResolver: dagger.Lazy<ShortsStreamResolver>

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile private var imageLoaderCreated = false

    private fun obtainImageLoader(): ImageLoader {
        imageLoaderCreated = true
        return imageLoader.get()
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader = obtainImageLoader()

    companion object {
        private const val TAG = "FlowApplication"
        lateinit var appContext: Context
            private set
    }

    override fun attachBaseContext(base: Context) {
        ActiveProfile.attach(base)
        super.attachBaseContext(AppLanguageManager.wrapContext(base, AppLanguageManager.resolveLanguageTag(base)))
    }

    @OptIn(ExperimentalCoroutinesApi::class, ExperimentalMaterial3Api::class)
    override fun onCreate() {
        ProfileWebView.applySuffix(this)
        super.onCreate()
        ComposeMaterial3Flags.isAnchoredDraggableComponentsStrictOffsetCheckEnabled = false
        appContext = applicationContext

        applicationScope.launch(PerformanceDispatcher.diskIO) {
            runCatching {
                val cachedCards = homeFeedCacheRepository.get().loadLastFeedCards(HomeFeedCacheFilters())
                if (cachedCards.isNotEmpty() && !HomeFeedCache.isFresh()) {
                    val cachedVideos = cachedCards.map { it.video }
                    HomeFeedCache.needsBackgroundRefresh = true
                    HomeFeedCache.update(cachedVideos, HomeFeedCache.shorts)
                    cachedVideos.take(12).forEach { video ->
                        val url: String? = video.thumbnailUrl
                        if (!url.isNullOrBlank()) {
                            obtainImageLoader().enqueue(ImageRequest.Builder(this@FlowApplication).data(url).build())
                        }
                    }
                }
            }
        }

        applicationScope.launch {
            cacheDir.resolve("innertube_http_cache").deleteRecursively()
        }

        val playerPreferences = PlayerPreferences(this)

        FlowCrashHandler.install(this)
        registerActivityLifecycleCallbacks(ActivityCreationBreadcrumbs())
        YouTube.limitResponsesInFlight(InnerTubeBodyGate.permitsFor(deviceTier.isSmallHeap))
        if (deviceTier.isSmallHeap) YouTube.limitChannelBrowseChars(ChannelBrowseCache.SMALL_HEAP_MAX_CHARS)

        try {
            io.github.aedev.flow.utils.cipher.CipherDeobfuscator.initialize(this)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize CipherDeobfuscator", e)
        }

        PipePipeNsigDecoder.initialize(this)
        NotificationHelper.createNotificationChannels(this)

        applicationScope.launch {
            postSwitchWork.runIfSwitched()
        }
        SleepTimerManager.attachExitCallback { PlaybackShutdown.closeApp(this) }

        val warmups =
            StartupWarmups(this) {
                delay(300L)
                runCatching {
                    val warmedShorts = shortsFeedRepository.get().prewarmFeed()
                    warmedShorts.take(4).forEach { short ->
                        val url: String? = short.thumbnailUrl
                        if (!url.isNullOrBlank()) {
                            obtainImageLoader().enqueue(ImageRequest.Builder(this@FlowApplication).data(url).build())
                        }
                    }
                    val targetHeight =
                        shortsTargetHeight(
                            isWifi = isOnWifi(this@FlowApplication),
                            wifiQuality = playerPreferences.shortsQualityWifi.first(),
                            cellularQuality = playerPreferences.shortsQualityCellular.first(),
                        )
                    val preferredLang = playerPreferences.preferredAudioLanguage.first()
                    val resolver = shortsStreamResolver.get()
                    val resolved =
                        coroutineScope {
                            warmedShorts.take(2).map { short ->
                                async {
                                    runCatching { resolver.resolve(short.id, targetHeight, preferredLang) }
                                        .getOrNull()
                                        ?.let { short to it }
                                }
                            }.awaitAll().filterNotNull()
                        }
                    if (resolved.isNotEmpty()) {
                        prebufferWarmedShorts(resolved)
                    }
                }
            }
        warmups.startWithFirstActivity()

        applicationScope.launch {
            playerPreferences.proxyConfig
                .distinctUntilChanged()
                .flatMapLatest { config ->
                    if (config.watchesVpn()) {
                        vpnStateMonitor.vpnActive().map { vpnActive -> config to vpnActive }
                    } else {
                        flowOf(config to false)
                    }
                }.collectLatest { (proxyConfig, vpnActive) ->
                    applyProxyConfig(proxyConfig, vpnActive)
                    warmups.onProxyApplied()
                }
        }

        applicationScope.launch {
            playerPreferences.meteredWifiAsMobile.distinctUntilChanged().collect(NetworkState::setMeteredWifiIsMobile)
        }
        applicationScope.launch {
            playerPreferences.streamClient.distinctUntilChanged().collect(StreamClientChoice::set)
        }

        YouTube.onVisitorDataChanged = visitorIdentityStore::save
        WebPoTokenSession.bindIdentityStore(visitorIdentityStore)
        applicationScope.launch {
            try {
                visitorIdentityStore.restore()?.let { restored ->
                    YouTube.visitorData = restored
                }
            } catch (e: Exception) {
                Log.w(TAG, "visitorData restore error: ${e.message}")
            }
            warmups.onIdentityRestored()
        }

        applicationScope.launch {
            AppLanguageManager.appliedLanguage.filterNotNull().collect { tag ->
                if (playerPreferences.appLanguage.first() != tag) playerPreferences.setAppLanguage(tag)
            }
        }

        applicationScope.launch {
            combine(
                AppLanguageManager.appliedLanguage.filterNotNull(),
                playerPreferences.contentLanguage,
                playerPreferences.trendingRegion,
            ) { appLanguage, contentLanguage, region ->
                contentYouTubeLocale(appLanguage, contentLanguage, region, AppLanguageManager.deviceLocale(this@FlowApplication))
            }.distinctUntilChanged().collectLatest { newLocale ->
                YouTube.locale = newLocale
                homeFeedLanguageReset.onContentLanguage(newLocale.hl)
            }
        }
    }


    @androidx.annotation.OptIn(UnstableApi::class)
    private suspend fun prebufferWarmedShorts(items: List<Pair<ShortVideo, ShortPlaybackStreams>>) {
        withContext(Dispatchers.Main) {
            val pool = ShortsPlayerPool.getInstance()
            if (!pool.isReady()) pool.initialize(this@FlowApplication)
            if (pool.isPlaying() || pool.getCurrentVideoId() != null) return@withContext
            items.forEachIndexed { idx, (short, stream) ->
                pool.prepare(
                    index = idx,
                    videoId = short.id,
                    videoUrl = stream.videoUrl,
                    audioUrl = stream.audioUrl,
                    shouldPlay = false,
                    videoDashManifest = stream.videoDashManifest,
                    audioDashManifest = stream.audioDashManifest,
                    loudnessGainDb = stream.loudnessGainDb,
                    videoAdaptiveManifest = stream.videoAdaptiveManifest,
                    captions = stream.captions,
                )
            }
        }
    }

    private fun applyProxyConfig(
        config: io.github.aedev.flow.network.AppProxyConfig,
        vpnActive: Boolean,
    ) {
        AppProxyManager.update(config, vpnActive)
        YouTube.proxy = AppProxyManager.currentProxy()
        YouTube.proxyAuth = AppProxyManager.currentHttpProxyAuthorizationHeader()
    }

    override fun onTerminate() {
        super.onTerminate()
        PerformanceDispatcher.shutdown()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        FlowCrashHandler.recordPhase("memory", "FlowApplication.onLowMemory")
        releaseVolatileMemory()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        FlowCrashHandler.recordPhase("memory", "FlowApplication.onTrimMemory level=$level")
        if (AppMemoryTrim.releasesRefetchableCaches(level)) {
            releaseRefetchableCaches()
        }
        if (AppMemoryTrim.releasesVolatileMemory(level)) {
            releaseVolatileMemory()
        }
        if (AppMemoryTrim.releasesChannelPages(level)) YouTube.trimMemory()
    }

    private fun releaseRefetchableCaches() {
        if (::youTubeRepository.isInitialized) {
            youTubeRepository.get().trimWatchCache(keepVideoId = GlobalPlayerState.currentVideo.value?.id)
        }
    }

    @androidx.annotation.OptIn(UnstableApi::class)
    private fun releaseVolatileMemory() {
        if (imageLoaderCreated) imageLoader.get().memoryCache?.clear()
        ShortsPlayerPool.getInstance().trimWhenHidden()
        if (::playlistRepository.isInitialized) playlistRepository.trimMemory()
        if (::youTubeRepository.isInitialized) {
            val repository = youTubeRepository.get()
            repository.trimWatchCache(keepVideoId = GlobalPlayerState.currentVideo.value?.id)
            repository.trimMetadataCaches()
        }
    }
}

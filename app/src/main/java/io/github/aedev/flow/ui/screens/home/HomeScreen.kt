package io.github.aedev.flow.ui.screens.home

import androidx.compose.animation.core.CubicBezierEasing
import kotlinx.coroutines.Job
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import io.github.aedev.flow.ui.screens.home.chips.ChipFeed
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.aedev.flow.data.model.Channel
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import io.github.aedev.flow.ui.components.layout.FlowTopToastHost
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.aedev.flow.R
import io.github.aedev.flow.data.local.HomeFeedColumns
import io.github.aedev.flow.data.local.HomeViewMode
import io.github.aedev.flow.data.local.PlayerPreferences
import io.github.aedev.flow.data.local.VideoHistoryEntry
import io.github.aedev.flow.data.model.Video
import io.github.aedev.flow.data.shorts.queue.ShortsQueueSource
import io.github.aedev.flow.player.DeepFlowManager
import io.github.aedev.flow.ui.OnTabReselected
import io.github.aedev.flow.ui.TabScrollEventBus
import io.github.aedev.flow.ui.components.layout.LocalFlowBottomInsets
import io.github.aedev.flow.ui.components.layout.floatAboveBottomChrome
import io.github.aedev.flow.ui.components.layout.navigation.FlowTab
import io.github.aedev.flow.ui.components.layout.topbar.FlowScrollAwayLayout
import io.github.aedev.flow.ui.components.layout.topbar.FlowTopBar
import io.github.aedev.flow.ui.components.layout.topbar.rememberFlowScrollAwayState
import io.github.aedev.flow.ui.components.rememberFeedGridLayout
import io.github.aedev.flow.ui.components.shared.FlowPullToRefreshBox
import io.github.aedev.flow.ui.components.shared.card.LocalVideoCardThumbnailOverlay
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import io.github.aedev.flow.ui.screens.home.chips.FUSION_TOP_TABS
import io.github.aedev.flow.ui.screens.home.chips.HomeChip
import io.github.aedev.flow.ui.screens.home.chips.HomeChipRow
import io.github.aedev.flow.ui.screens.subscriptions.SubscriptionsScreen
import io.github.aedev.flow.ui.utils.reachUnderStatusBar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private const val MILLIS_PER_SECOND = 1000L

// Below this a preview has shown too little to be worth resuming from; the video opens as any other.
private const val MIN_HANDOFF_POSITION_MS = 1_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onVideoClick: (Video) -> Unit,
    onOpenPreview: (Video, positionMs: Long) -> Unit,
    onShortClick: (ShortsQueueSource) -> Unit,
    onChannelClick: (Channel) -> Unit = {},
    onSearchClick: () -> Unit,
    showSearchAction: Boolean = true,
    onNavigateToHistory: () -> Unit = {},
    onOpenShortsFeed: () -> Unit = {},
    onPlayMix: (videos: List<Video>, title: String) -> Unit = { _, _ -> },
    onOpenDownloads: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val preferences = remember(context) { PlayerPreferences(context) }
    val topBarHideOnScroll by preferences.topBarHideOnScroll.collectAsStateWithLifecycle(initialValue = true)
    val homeViewMode by preferences.homeViewMode.collectAsStateWithLifecycle(initialValue = HomeViewMode.GRID)
    val homeFeedColumns by preferences.homeFeedColumns.collectAsStateWithLifecycle(initialValue = HomeFeedColumns.AUTO)
    val homeFeedEnabled by preferences.homeFeedEnabled.collectAsStateWithLifecycle(initialValue = true)
    val refreshHomeOnReselect by preferences.refreshHomeOnReselect.collectAsStateWithLifecycle(initialValue = true)
    val showAppLogoIcon by preferences.showAppLogoIcon.collectAsStateWithLifecycle(initialValue = true)
    val deepFlowActive by preferences.deepFlowActive.collectAsStateWithLifecycle(initialValue = false)

    val gridStates = rememberHomeGridStates()
    val coroutineScope = rememberCoroutineScope()
    val chips by viewModel.chips.collectAsStateWithLifecycle()
    var isSubsManaging by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(chips.selected) {
        if (chips.selected != HomeChip.RecentlyUploaded.key) isSubsManaging = false
    }
    val headerState = rememberFlowScrollAwayState()
    val headerSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val tabKeys = remember { FUSION_TOP_TABS.map { it.first } }
    val tabSlideSpec = remember { tween<Float>(durationMillis = 300, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)) }
    var tabScrollJob by remember { mutableStateOf<Job?>(null) }
    val tabPagerState = rememberPagerState(initialPage = tabKeys.indexOf(chips.selected).coerceAtLeast(0), pageCount = { tabKeys.size })
    val cachedChipFeeds = remember { mutableStateMapOf<String, ChipFeed>() }
    val latestSelectedChip by rememberUpdatedState(chips.selected)
    LaunchedEffect(chips.selected, chips.feed) {
        val f = chips.feed
        if (f != null && f != ChipFeed.Loading) cachedChipFeeds[chips.selected] = f
    }
    LaunchedEffect(tabPagerState) {
        snapshotFlow { tabPagerState.settledPage }.distinctUntilChanged().collect { page ->
            val key = tabKeys.getOrNull(page) ?: return@collect
            if (latestSelectedChip != key) {
                headerState.show(headerSpec)
                viewModel.selectChip(key)
            }
        }
    }
    LaunchedEffect(chips.selected) {
        val idx = tabKeys.indexOf(chips.selected)
        if (idx >= 0 && !tabPagerState.isScrollInProgress && tabPagerState.currentPage != idx) {
            tabPagerState.animateScrollToPage(idx, animationSpec = tabSlideSpec)
        }
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshFailed = stringResource(R.string.home_refresh_failed)
    val retryLabel = stringResource(R.string.retry)

    LaunchedEffect(viewModel) {
        viewModel.refreshFailures.collectLatest {
            val result = snackbarHostState.showSnackbar(refreshFailed, actionLabel = retryLabel, duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) viewModel.refreshFeed()
        }
    }

    HomeFeedEffects(
        viewModel = viewModel,
        uiState = uiState,
        chips = chips,
        gridStates = gridStates,
        homeFeedEnabled = homeFeedEnabled,
        refreshHomeOnReselect = refreshHomeOnReselect,
    )

    val previewViewModel: HomePreviewViewModel = hiltViewModel()
    HomePreviewEffects(
        viewModel = previewViewModel,
        gridState = gridStates.feed,
        videos = uiState.videos,
        enabled = homeFeedEnabled && chips.isAll && homeViewMode != HomeViewMode.LIST,
    )
    val openVideo: (Video) -> Unit = { video ->
        viewModel.noteOpened(video.id)
        val previewedTo = previewViewModel.openAt(video.id)
        if (previewedTo != null && previewedTo >= MIN_HANDOFF_POSITION_MS) onOpenPreview(video, previewedTo) else onVideoClick(video)
    }
    val previewOverlay =
        rememberHomePreviewOverlay(previewViewModel) { videoId ->
            uiState.videos.firstOrNull { it.id == videoId }?.let(openVideo)
        }

    val haptic = LocalHapticFeedback.current
    val homeLabel = stringResource(R.string.nav_home)
    val deepFlowLabel = stringResource(R.string.deep_flow_mode_title)
    val reselectHome: () -> Unit = { TabScrollEventBus.emitScrollToTop(FlowTab.Home.route) }
    val toggleDeepFlow: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        coroutineScope.launch { DeepFlowManager.toggle(context) }
    }
    val logoClicks = Modifier.homeLogoClicks(homeLabel, deepFlowLabel, onClick = reselectHome, onLongClick = {})
    OnTabReselected(FlowTab.Home.route) { headerState.show(headerSpec) }
    BackHandler(enabled = (tabPagerState.currentPage != 0 || tabPagerState.targetPage != 0 || !chips.isAll) && !isSubsManaging) {
        tabScrollJob?.cancel()
        tabScrollJob =
            coroutineScope.launch {
                headerState.show(headerSpec)
                if (tabPagerState.currentPage != 0) {
                    tabPagerState.animateScrollToPage(0, animationSpec = tabSlideSpec)
                } else {
                    viewModel.selectChip(HomeChip.All.key)
                }
            }
    }


    Scaffold(
        modifier = modifier.fillMaxSize().reachUnderStatusBar(),
        contentWindowInsets = WindowInsets(0.dp),
        snackbarHost = {
            FlowTopToastHost(snackbarHostState, Modifier.floatAboveBottomChrome(LocalFlowBottomInsets.current))
        },
    ) { padding ->
        FlowScrollAwayLayout(
            modifier = Modifier.padding(padding),
            state = headerState,
            hideOnScroll = topBarHideOnScroll && !isSubsManaging,
            showHeader = !isSubsManaging,
            header = {
                FlowTopBar(
                    title = {
                        Text(
                            stringResource(R.string.app_name_uppercase),
                            modifier = logoClicks,
                            style =
                                MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp,
                                ),
                        )
                    },
                    leading =
                        if (showAppLogoIcon) {
                            {
                                FlowHeaderLogoIcon(
                                    isDeepFlowActive = false,
                                    modifier = Modifier.size(32.dp).then(logoClicks),
                                )
                            }
                        } else {
                            null
                        },
                    actions = {
                        if (showSearchAction) {
                            IconButton(onClick = onSearchClick) {
                                Icon(
                                    ImageVector.vectorResource(R.drawable.ic_yt_search_outline),
                                    contentDescription = stringResource(R.string.search),
                                )
                            }
                        }
                    },
                )
                if (homeFeedEnabled) {
                    HomeChipRow(
                        state = chips,
                        pagerPosition = { tabPagerState.currentPage + tabPagerState.currentPageOffsetFraction },
                        onSelect = { key ->
                            val idx = tabKeys.indexOf(key)
                            if (idx >= 0 && tabPagerState.currentPage != idx) {
                                tabScrollJob?.cancel()
                                tabScrollJob =
                                    coroutineScope.launch {
                                        headerState.show(headerSpec)
                                        tabPagerState.animateScrollToPage(idx, animationSpec = tabSlideSpec)
                                    }
                            } else {
                                coroutineScope.launch { headerState.show(headerSpec) }
                                viewModel.selectChip(key)
                            }
                        },
                    )
                }
            },
        ) { topPadding ->
            HorizontalPager(
                state = tabPagerState,
                userScrollEnabled = homeFeedEnabled && !isSubsManaging,
                beyondViewportPageCount = 1,
                flingBehavior =
                    PagerDefaults.flingBehavior(
                        state = tabPagerState,
                        pagerSnapDistance = PagerSnapDistance.atMost(1),
                        snapPositionalThreshold = 0.30f,
                        snapAnimationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 300f),
                    ),
                key = { tabKeys[it] },
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                val pageKey = tabKeys[page]
                if (pageKey == HomeChip.RecentlyUploaded.key) {
                    SubscriptionsScreen(
                        onVideoClick = openVideo,
                        onShortClick = onShortClick,
                        onChannelClick = onChannelClick,
                        onOpenSearch = onSearchClick,
                        showGlobalSearchAction = false,
                        embeddedTopPadding = if (isSubsManaging) 0.dp else topPadding,
                        onManageModeChange = { isSubsManaging = it },
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    val isHomePage = pageKey == HomeChip.All.key
                    val pageChips =
                        when {
                            isHomePage -> chips.copy(selected = HomeChip.All.key, feed = null, isRefreshing = false)
                            chips.selected == pageKey -> chips
                            else -> chips.copy(selected = pageKey, feed = cachedChipFeeds[pageKey] ?: ChipFeed.Loading, isRefreshing = false)
                        }
                    ResettableHomePullToRefreshBox(
                        resetKey = isHomePage && uiState.isLoading && uiState.videos.isEmpty(),
                        isRefreshing = if (isHomePage) uiState.isRefreshing else pageChips.isRefreshing,
                        onRefresh = { if (isHomePage) viewModel.refreshFeed() else viewModel.refreshSelectedChip() },
                        indicatorTopPadding = topPadding,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        CompositionLocalProvider(LocalVideoCardThumbnailOverlay provides previewOverlay) {
                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                HomeFeedBody(
                                    viewModel = viewModel,
                                    uiState = uiState,
                                    chips = pageChips,
                                    gridStates = gridStates,
                                    feedLayout = rememberFeedGridLayout(maxWidth, homeFeedColumns),
                                    isListView = homeViewMode == HomeViewMode.LIST,
                                    homeFeedEnabled = homeFeedEnabled,
                                    onVideoClick = openVideo,
                                    onPlayMix = onPlayMix,
                                    onShortClick = onShortClick,
                                    onNavigateToHistory = onNavigateToHistory,
                                    onOpenShortsFeed = onOpenShortsFeed,
                                    onOpenDownloads = onOpenDownloads,
                                    topPadding = topPadding,
                                    headerOffsetPx = { headerState.headerOffsetPx },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Deliberately not data/model's VideoHistoryEntry.toVideo(): that one carries isShort, which would
// reroute a resumed short to the Shorts player instead of the video player.
internal fun VideoHistoryEntry.toResumeVideo(): Video =
    Video(
        id = videoId,
        title = title,
        channelName = channelName,
        channelId = channelId,
        thumbnailUrl = thumbnailUrl,
        duration = (duration / MILLIS_PER_SECOND).toInt(),
        viewCount = 0L,
        uploadDate = "",
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResettableHomePullToRefreshBox(
    resetKey: Boolean,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    indicatorTopPadding: Dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    key(resetKey) {
        FlowPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            indicatorTopPadding = indicatorTopPadding,
            modifier = modifier,
            content = content,
        )
    }
}

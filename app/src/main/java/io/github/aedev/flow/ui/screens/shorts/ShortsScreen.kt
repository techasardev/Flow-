package io.github.aedev.flow.ui.screens.shorts

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.graphics.graphicsLayer
import io.github.aedev.flow.ui.components.layout.FlowTopToastHost
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.animation.core.spring
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.aedev.flow.R
import io.github.aedev.flow.data.local.PlayerPreferences
import io.github.aedev.flow.data.model.toVideo
import io.github.aedev.flow.data.shorts.queue.ShortsQueueSource
import io.github.aedev.flow.player.GlobalPlayerState
import io.github.aedev.flow.player.shorts.ShortsPlayerPool
import io.github.aedev.flow.ui.components.shared.CommentSortFilter
import io.github.aedev.flow.ui.components.shared.FlowCommentsBottomSheet
import io.github.aedev.flow.ui.components.shared.FlowDescriptionBottomSheet
import io.github.aedev.flow.ui.components.shared.FlowErrorState
import io.github.aedev.flow.ui.components.shared.FlowLoadingIndicator
import io.github.aedev.flow.ui.components.shared.MediaSheetSlot
import io.github.aedev.flow.ui.components.shared.applyVideoCommentFilters
import io.github.aedev.flow.ui.components.shared.defaultSheetExpandedHeight
import io.github.aedev.flow.ui.components.shared.oldestCommentsNote
import io.github.aedev.flow.ui.components.shared.rememberVideoShareAction
import io.github.aedev.flow.ui.components.shared.timedCommentOrders
import io.github.aedev.flow.ui.components.shared.videoCommentSortFor
import io.github.aedev.flow.ui.components.shorts.SHORTS_SHEET_HEIGHT_FRACTION
import io.github.aedev.flow.ui.components.shorts.ShortsDownloadSheet
import io.github.aedev.flow.ui.components.shorts.ShortsReelActions
import io.github.aedev.flow.ui.components.shorts.ShortsReelPage
import io.github.aedev.flow.ui.components.shorts.ShortsSettingsSheet
import io.github.aedev.flow.ui.components.shorts.ShortsSettingsSheetState
import io.github.aedev.flow.ui.components.shorts.ShortsTopBar
import io.github.aedev.flow.ui.components.shorts.rememberShortsReelSettings
import io.github.aedev.flow.ui.components.shorts.rememberShortsSheetInsetState
import io.github.aedev.flow.ui.theme.PlayerScrim
import io.github.aedev.flow.ui.utils.rememberIsOnWifi
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlin.math.abs

private val SnackbarBottomPadding = 80.dp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShortsScreen(
    source: ShortsQueueSource,
    onBack: () -> Unit,
    onChannelClick: (String) -> Unit,
    bottomNavOverlayPadding: Dp = 0.dp,
    modifier: Modifier = Modifier,
    onSearch: (() -> Unit)? = null,
    viewModel: ShortsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val playerPreferences = remember(context) { PlayerPreferences(context) }
    val reelSettings = rememberShortsReelSettings(playerPreferences)
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    val shareVideo = rememberVideoShareAction()

    val isInPip by GlobalPlayerState.isInPipMode.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()
    val undoLabel = stringResource(R.string.undo)
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { message ->
            val result =
                snackbarHostState.showSnackbar(
                    message = message.text,
                    actionLabel = message.undo?.let { undoLabel },
                    duration = SnackbarDuration.Short,
                )
            if (result == SnackbarResult.ActionPerformed) message.undo?.invoke()
            viewModel.clearSnackbar()
        }
    }

    val isWifi = rememberIsOnWifi()
    // Null until DataStore has actually emitted. Resolving against a placeholder height would key
    // the playback-stream cache differently from the ViewModel's prefetch (which reads the real
    // preference), guaranteeing a miss — and the correction would then re-resolve and reload all
    // three pooled players on every entry to the screen.
    val shortsQualityPair by remember(playerPreferences) {
        playerPreferences.shortsQualityWifi.combine(playerPreferences.shortsQualityCellular, ::Pair)
    }.collectAsState(initial = null)
    val shortsTargetHeight by remember(isWifi, shortsQualityPair) {
        derivedStateOf { shortsQualityPair?.let { (wifi, cellular) -> shortsTargetHeight(isWifi, wifi, cellular) } }
    }

    var showCommentsSheet by remember { mutableStateOf(false) }
    var showDescriptionSheet by remember { mutableStateOf(false) }
    var keyHoldActive by remember { mutableStateOf(false) }
    val settingsSheet = remember { ShortsSettingsSheetState() }
    var commentSortFilter by remember { mutableStateOf(CommentSortFilter.TOP) }
    val comments by viewModel.commentsState.collectAsState()
    val isLoadingComments by viewModel.isLoadingComments.collectAsState()
    val commentSortOptions by viewModel.commentSortOptions.collectAsState()
    val isLoadingMoreComments by viewModel.isLoadingMoreComments.collectAsState()
    val hasMoreComments by viewModel.hasMoreComments.collectAsState()
    val commentTotalText by viewModel.commentTotalText.collectAsState()
    val commentsDisabled by viewModel.commentsDisabled.collectAsState()
    val oldestCommentsCapped by viewModel.oldestCommentsCapped.collectAsState()
    val descriptionPages by viewModel.shortDescriptionPages.collectAsState()
    val visibleComments =
        remember(comments, commentSortFilter) {
            applyVideoCommentFilters(comments, commentSortFilter)
        }

    LaunchedEffect(source) { viewModel.load(source) }

    // Release the pool on the way out — unless a later Shorts screen has claimed it in the meantime.
    // An external /shorts/ link arriving while the Shorts tab is open pushes a second destination,
    // and the outgoing screen's dispose runs after the incoming one has already prepared its players.
    val shortsLifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(shortsLifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onScreenHidden()
                Lifecycle.Event.ON_RESUME -> viewModel.onScreenVisible()
                else -> Unit
            }
        }
        shortsLifecycleOwner.lifecycle.addObserver(observer)
        onDispose { shortsLifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var pendingDismissRequest by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var pendingDismissedPair by remember { mutableStateOf<Pair<String, String>?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val playerPool = ShortsPlayerPool.getInstance()
        val observer =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> playerPool.setScreenVisible(true)
                    Lifecycle.Event.ON_PAUSE -> {
                        if (!GlobalPlayerState.isInPipMode.value) {
                            playerPool.setScreenVisible(false)
                            playerPool.pauseAll()
                        }
                    }
                    else -> Unit
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(Unit) {
        val playerPool = ShortsPlayerPool.getInstance()
        val hostToken = playerPool.acquireHost()
        playerPool.setScreenVisible(true)
        viewModel.onScreenVisible()
        onDispose {
            viewModel.onScreenHidden()
            playerPool.setScreenVisible(false)
            if (!GlobalPlayerState.isInPipMode.value) {
                playerPool.pauseAll()
            }
            if (source != ShortsQueueSource.Feed) playerPool.releaseIfHost(hostToken)
        }
    }

    val sheetInsets = rememberShortsSheetInsetState()
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxSize()
                .background(PlayerScrim),
    ) {
        val canShrinkReel = maxHeight > maxWidth
        val sheetExpandedHeight = (maxHeight * SHORTS_SHEET_HEIGHT_FRACTION).takeIf { canShrinkReel }
        val sheetExpandedHeightPx = with(density) { (sheetExpandedHeight ?: 0.dp).toPx() }
        val bottomNavPx = with(density) { bottomNavOverlayPadding.toPx() }
        val settingsSheetHeight = (maxHeight * 0.56f).takeIf { canShrinkReel }
        val settingsSheetHeightPx = with(density) { (settingsSheetHeight ?: 0.dp).toPx() }
        SideEffect {
            sheetInsets.containerHeightPx = constraints.maxHeight.toFloat()
            sheetInsets.shrinkEnabled = canShrinkReel
        }
        val screenSheetOpen = showCommentsSheet || showDescriptionSheet || settingsSheet.isOpen || settingsSheet.downloadVideo != null

        when {
            uiState.isLoading && uiState.shorts.isEmpty() -> {
                FlowLoadingIndicator()
            }

            uiState.error != null && uiState.shorts.isEmpty() -> {
                FlowErrorState(
                    error = uiState.error ?: stringResource(R.string.error_short_load),
                    onRetry = { viewModel.retry(source) },
                    modifier = Modifier.align(Alignment.Center),
                )
            }

            uiState.shorts.isNotEmpty() -> {
                val pagerState = rememberPagerState(initialPage = uiState.currentIndex, pageCount = { uiState.shorts.size })
                ShortsPipActionEffect(pagerState = pagerState, isInPip = isInPip)

                LaunchedEffect(pagerState.currentPage) { viewModel.updateCurrentIndex(pagerState.currentPage) }
                LaunchedEffect(pagerState) { viewModel.restoredPage.collect { pagerState.scrollToPage(it) } }
                LaunchedEffect(pagerState.settledPage) {
                    if (settingsSheet.isOpen && settingsSheet.targetIndex != pagerState.settledPage) settingsSheet.close()
                }

                val playPage by rememberShortsPlayPage(pagerState)
                ShortsPagerPlaybackEffects(
                    playPage = playPage,
                    shorts = uiState.shorts,
                    targetHeight = shortsTargetHeight,
                    isWifi = isWifi,
                    playerPreferences = playerPreferences,
                    viewModel = viewModel,
                )

                LaunchedEffect(pendingDismissRequest) {
                    val (dismissId, isBlock) = pendingDismissRequest ?: return@LaunchedEffect
                    pendingDismissRequest = null
                    val shortObj = uiState.shorts.firstOrNull { it.id == dismissId } ?: return@LaunchedEffect
                    val idx = uiState.shorts.indexOfFirst { it.id == dismissId }.takeIf { it >= 0 } ?: pagerState.currentPage
                    val keep = if (isBlock) uiState.shorts.drop(idx + 1).firstOrNull { it.channelId != shortObj.channelId } else uiState.shorts.getOrNull(idx + 1)
                    if (keep != null) pendingDismissedPair = dismissId to keep.id
                    val target = keep?.let { k -> uiState.shorts.indexOfFirst { it.id == k.id } } ?: -1
                    if (target >= 0 && target != pagerState.currentPage && target < pagerState.pageCount) {
                        pagerState.animateScrollToPage(target, animationSpec = tween(320, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)))
                    }
                    if (isBlock) viewModel.blockChannel(shortObj) else viewModel.notInterested(shortObj)
                }
                LaunchedEffect(uiState.shorts) {
                    val (dismissedId, keepId) = pendingDismissedPair ?: return@LaunchedEffect
                    if (uiState.shorts.none { it.id == dismissedId }) {
                        val idx = uiState.shorts.indexOfFirst { it.id == keepId }
                        if (idx >= 0 && pagerState.currentPage != idx) pagerState.scrollToPage(idx)
                        pendingDismissedPair = null
                    }
                }
                VerticalPager(
                    state = pagerState,
                    modifier =
                        Modifier.fillMaxSize().then(if (isInPip) Modifier else Modifier.statusBarsPadding().padding(bottom = bottomNavOverlayPadding)).graphicsLayer { clip = true }.clipToBounds().shortsKeyboardShortcuts(
                            enabled = !screenSheetOpen && !isInPip,
                            pagerState = pagerState,
                            shortIdAt = { uiState.shorts.getOrNull(it)?.id },
                            playerPreferences = playerPreferences,
                            onHoldChange = { keyHoldActive = it },
                        ),
                    beyondViewportPageCount = 1,
                    flingBehavior = PagerDefaults.flingBehavior(
                        state = pagerState,
                        pagerSnapDistance = PagerSnapDistance.atMost(1),
                        snapPositionalThreshold = 0.25f,
                        snapAnimationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 420f),
                    ),
                    key = { uiState.shorts[it].id },
                ) { page ->
                    val short = uiState.shorts[page]
                    ShortsReelPage(
                        short = short,
                        isActive = page == playPage,
                        isPagerScrolling = { pagerState.isScrollInProgress || abs(pagerState.currentPageOffsetFraction) > 0.03f },
                        attachSurface = abs(page - playPage) <= 1,
                        pageIndex = page,
                        viewModel = viewModel,
                        settings = reelSettings,
                        sheetInsets = sheetInsets,
                        screenSheetOpen = screenSheetOpen,
                        bottomNavOverlayPadding = 0.dp,
                        keyHoldActive = keyHoldActive && page == playPage,
                        actions =
                            ShortsReelActions(
                                onChannelClick = { onChannelClick(short.channelId) },
                                onCommentsClick = {
                                    commentSortFilter = CommentSortFilter.TOP
                                    viewModel.loadComments(short.id)
                                    showCommentsSheet = true
                                },
                                onDescriptionClick = {
                                    viewModel.loadShortDescription(short.id)
                                    showDescriptionSheet = true
                                },
                                onShareClick = { shareVideo(short.id, short.title, true) },
                                onMoreClick = { settingsSheet.open(page, short.id) },
                                onVideoEnded = {
                                    scope.launch {
                                        if (page < pagerState.pageCount - 1) pagerState.animateScrollToPage(page + 1)
                                    }
                                },
                            ),
                    )
                }

                if (uiState.isLoadingMore && !isInPip) {
                    LinearProgressIndicator(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter),
                    )
                }
            }
        }

        if (showCommentsSheet) {
            DisposableEffect(Unit) { onDispose { sheetInsets.release() } }
            FlowCommentsBottomSheet(
                comments = visibleComments,
                isLoading = isLoadingComments,
                selectedFilter = commentSortFilter,
                sortOptions = commentSortOptions,
                sortNote = oldestCommentsNote(commentSortFilter, oldestCommentsCapped, comments.size),
                totalText = commentTotalText,
                showTimed = true,
                onFilterChanged = { filter ->
                    commentSortFilter = filter
                    uiState.shorts.getOrNull(uiState.currentIndex)?.id?.let { videoId ->
                        if (filter == CommentSortFilter.TIMED) {
                            viewModel.selectTimedComments(videoId, timedCommentOrders(commentSortOptions))
                        } else {
                            videoCommentSortFor(commentSortOptions, filter)?.let { sort ->
                                if (filter == CommentSortFilter.OLDEST) {
                                    viewModel.selectOldestComments(videoId, sort)
                                } else {
                                    viewModel.selectCommentSort(videoId, sort)
                                }
                            }
                        }
                    }
                },
                isLoadingMore = isLoadingMoreComments,
                hasMore = hasMoreComments,
                onLoadMore = {
                    uiState.shorts
                        .getOrNull(uiState.currentIndex)
                        ?.id
                        ?.let(viewModel::loadMoreComments)
                },
                onLoadReplies = { viewModel.loadCommentReplies(it) },
                onAuthorClick = { authorChannelRef ->
                    showCommentsSheet = false
                    onChannelClick(authorChannelRef)
                },
                expandedHeight = sheetExpandedHeight,
                onSheetProgressChange = { progress -> sheetInsets.follow(((sheetExpandedHeightPx - bottomNavPx).coerceAtLeast(0f) * progress).coerceAtMost(constraints.maxHeight * 0.50f)) },
                dismissOnOutsideTap = true,
                onDismiss = { showCommentsSheet = false },
                isDisabled = commentsDisabled,
            )
        }

        if (showDescriptionSheet && uiState.shorts.isNotEmpty()) {
            DisposableEffect(Unit) { onDispose { sheetInsets.release() } }
            val safeIndex = uiState.currentIndex.coerceIn(0, uiState.shorts.size - 1)
            val short = uiState.shorts[safeIndex]
            FlowDescriptionBottomSheet(
                video = short.toVideo(),
                descriptionPage = descriptionPages[short.id],
                expandedHeight = sheetExpandedHeight,
                onSheetProgressChange = { progress -> sheetInsets.follow(((sheetExpandedHeightPx - bottomNavPx).coerceAtLeast(0f) * progress).coerceAtMost(constraints.maxHeight * 0.50f)) },
                dismissOnOutsideTap = true,
                onDismiss = { showDescriptionSheet = false },
            )
        }

        val settingsShort = settingsSheet.targetId?.let { id -> uiState.shorts.firstOrNull { it.id == id } }
        if (settingsShort != null) {
            DisposableEffect(Unit) { onDispose { sheetInsets.release() } }
            ShortsSettingsSheet(
                short = settingsShort,
                settings = reelSettings,
                state = settingsSheet,
                playerPool = ShortsPlayerPool.getInstance(),
                viewModel = viewModel,
                playerPreferences = playerPreferences,
                onWantMore = { viewModel.wantMoreLikeThis(settingsShort) },
                onNotInterested = { pendingDismissRequest = settingsShort.id to false },
                onBlockChannel = { pendingDismissRequest = settingsShort.id to true },
                onDownload = { scope.launch { settingsSheet.prepareDownload(settingsShort, viewModel) } },
                onDescription = {
                    viewModel.loadShortDescription(settingsShort.id)
                    showDescriptionSheet = true
                },
                onDismiss = settingsSheet::close,
                expandedHeight = settingsSheetHeight,
                onSheetProgressChange = { progress -> sheetInsets.follow(((settingsSheetHeightPx - bottomNavPx).coerceAtLeast(0f)) * progress) },
                bottomContentPadding = bottomNavOverlayPadding,
            )
        }
        if (settingsSheet.downloadVideo != null) {
            DisposableEffect(Unit) { onDispose { sheetInsets.release() } }
            ShortsDownloadSheet(
                state = settingsSheet,
                slot =
                    MediaSheetSlot(
                        expandedHeight = sheetExpandedHeight ?: defaultSheetExpandedHeight(),
                        bottomPadding = bottomNavOverlayPadding,
                        onProgressChange = { progress -> sheetInsets.follow(sheetExpandedHeightPx * progress) },
                    ),
            )
        }

        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .background(Color.Black)
                    .align(Alignment.TopCenter)
                    .zIndex(25f),
        )

        ShortsTopBar(
            visible = uiState.shorts.isNotEmpty() && !isInPip,
            showBackButton = source != ShortsQueueSource.Feed,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().zIndex(20f),
            onSearch = onSearch,
        )

        if (isInPip) return@BoxWithConstraints
        FlowTopToastHost(
            hostState = snackbarHostState,
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = SnackbarBottomPadding),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                shape = MaterialTheme.shapes.medium,
            )
        }
    }
}

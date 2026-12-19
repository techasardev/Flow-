package io.github.aedev.flow.ui.screens.subscriptions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.aedev.flow.R
import io.github.aedev.flow.data.local.HomeFeedColumns
import io.github.aedev.flow.data.model.Channel
import io.github.aedev.flow.data.model.Video
import io.github.aedev.flow.data.shorts.queue.ShortsQueueSource
import io.github.aedev.flow.ui.components.FEED_MAX_AUTO_COLUMNS
import io.github.aedev.flow.ui.components.FeedCardMinWidth
import io.github.aedev.flow.ui.components.layout.flowBottomContentPadding
import io.github.aedev.flow.ui.components.rememberFeedGridLayout
import io.github.aedev.flow.ui.components.shared.FlowNewItemsButton
import io.github.aedev.flow.ui.components.shared.FlowPullToRefreshBox
import io.github.aedev.flow.ui.components.shared.MediaShortCard
import io.github.aedev.flow.ui.components.shared.MediaShortsShelf
import io.github.aedev.flow.ui.components.shared.card.MediaVideoCard
import io.github.aedev.flow.ui.components.shared.dpadFocusGroup
import io.github.aedev.flow.ui.components.shared.rememberFeedGridPlan
import kotlinx.coroutines.launch

private val ShelfSpacing = 8.dp
private val ErrorCardPadding = 4.dp
private val FeedTopPadding = 4.dp
private const val ONE_DAY_MS = 24L * 60L * 60L * 1000L

private fun Video.isUploadedToday(nowMs: Long): Boolean {
    if (timestamp > 0L) return nowMs - timestamp in 0L..ONE_DAY_MS
    val d = uploadDate.lowercase()
    return d.contains("minute") || d.contains("hour") || d.contains("second") || d.contains("just now") || d.contains("today")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SubscriptionsFeedContent(
    state: SubscriptionsUiState,
    videos: List<Video>,
    topChannels: List<Channel>,
    gridState: LazyGridState,
    columnPreference: HomeFeedColumns,
    onRefresh: () -> Unit,
    onVideoClick: (Video) -> Unit,
    onShortClick: (ShortsQueueSource) -> Unit,
    onChannelClick: (Channel) -> Unit,
    onViewAllClick: () -> Unit,
    onMusicSubscriptionsClick: () -> Unit,
    onGroupSelected: (String?) -> Unit,
    onManageGroups: () -> Unit,
    onRetryFailedChannels: () -> Unit,
    onDismissFailedChannels: () -> Unit,
    modifier: Modifier = Modifier,
    maxAutoColumns: Int = FEED_MAX_AUTO_COLUMNS,
    minCellWidth: Dp = FeedCardMinWidth,
    showShorts: Boolean = true,
    onPostsClick: (() -> Unit)? = null,
    pinnedCount: Int = 0,
    onTogglePin: ((Channel) -> Unit)? = null,
    topPadding: Dp = 0.dp,
    onShowNewVideos: (() -> Unit)? = null,
    selectedFilter: SubscriptionQuickFilter = SubscriptionQuickFilter.ALL,
    onFilterSelected: (SubscriptionQuickFilter) -> Unit = {},
) {
    val pullRefreshState = rememberPullToRefreshState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.isLoading) {
        if (!state.isLoading) {
            pullRefreshState.animateToHidden()
        }
    }

    val displayedVideos =
        remember(videos, selectedFilter) {
            when (selectedFilter) {
                SubscriptionQuickFilter.ALL, SubscriptionQuickFilter.VIDEOS -> videos
                SubscriptionQuickFilter.TODAY -> {
                    val now = System.currentTimeMillis()
                    videos.filter { it.isUploadedToday(now) }
                }
                SubscriptionQuickFilter.SHORTS -> emptyList()
            }
        }

    val displayedShorts =
        remember(state.shorts, selectedFilter) {
            when (selectedFilter) {
                SubscriptionQuickFilter.TODAY -> {
                    val now = System.currentTimeMillis()
                    state.shorts.filter { it.isUploadedToday(now) }
                }
                else -> state.shorts
            }
        }

    FlowPullToRefreshBox(
        isRefreshing = state.isLoading,
        onRefresh = onRefresh,
        state = pullRefreshState,
        indicatorTopPadding = topPadding,
        modifier = modifier.fillMaxSize(),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val feedLayout = rememberFeedGridLayout(maxWidth, columnPreference, maxAutoColumns, minCellWidth)
            val listMode = !state.isFullWidthView
            val plan =
                rememberFeedGridPlan(
                    layout = feedLayout,
                    listMode = listMode,
                    itemCount = displayedVideos.size,
                    spansOwnRow = { false },
                    includeLastRun = true,
                    itemsKey = displayedVideos,
                )
            LazyVerticalGrid(
                columns = plan.cells,
                state = gridState,
                modifier = Modifier.fillMaxSize().dpadFocusGroup(),
                contentPadding = plan.contentPadding(top = topPadding + FeedTopPadding, bottom = flowBottomContentPadding()),
                verticalArrangement = Arrangement.spacedBy(plan.rowSpacing),
            ) {
                item(key = "subscriptions_header", contentType = "subscriptions_header", span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        SubscriptionsFeedHeader(
                            state = state,
                            topChannels = topChannels,
                            onChannelClick = onChannelClick,
                            onViewAllClick = onViewAllClick,
                            onMusicSubscriptionsClick = onMusicSubscriptionsClick,
                            onGroupSelected = onGroupSelected,
                            onManageGroups = onManageGroups,
                            onPostsClick = onPostsClick,
                            pinnedCount = pinnedCount,
                            onTogglePin = onTogglePin,
                            selectedFilter = selectedFilter,
                            onFilterSelected = onFilterSelected,
                        )

                        SubscriptionFeedErrorCard(
                            failedChannelNames = state.failedChannelNames,
                            failedChannelIds = state.failedChannelIds,
                            failedChannelReasons = state.failedChannelReasons,
                            onRetry = onRetryFailedChannels,
                            onDismiss = onDismissFailedChannels,
                            modifier =
                                Modifier.padding(
                                    horizontal = GroupRowHorizontalPadding,
                                    vertical = ErrorCardPadding,
                                ),
                        )

                        SubscriptionsRefreshStatus(
                            stage = state.refreshStage,
                            processedChannels = state.refreshProcessedChannels,
                            totalChannels = state.refreshTotalChannels,
                            lastRefreshText = state.lastRefreshText,
                            lastRefreshVideoCount = state.lastRefreshVideoCount,
                            showLastRefreshVideoCount = state.showLastRefreshVideoCount,
                        )
                    }
                }

                if (selectedFilter == SubscriptionQuickFilter.SHORTS) {
                    if (displayedShorts.isEmpty() && !state.isLoading) {
                        item(key = "shorts_filter_empty", span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp, horizontal = 24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "No Shorts from your subscriptions yet",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(
                            items = displayedShorts.chunked(3),
                            key = { row -> "sub_shorts_row_${row.first().id}" },
                            span = { GridItemSpan(maxLineSpan) },
                        ) { rowShorts ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rowShorts.forEach { short ->
                                    MediaShortCard(
                                        video = short,
                                        onClick = { onShortClick(ShortsQueueSource.Subscriptions(short.id)) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                repeat(3 - rowShorts.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
if (showShorts && selectedFilter != SubscriptionQuickFilter.VIDEOS && state.isShortsShelfEnabled && displayedShorts.isNotEmpty()) {
                        item(key = "subscriptions_shorts", contentType = "subscriptions_shorts", span = { GridItemSpan(maxLineSpan) }) {
                            Column {
                                MediaShortsShelf(
                                    shorts = displayedShorts,
                                    onShortClick = { _, tapped ->
                                        onShortClick(ShortsQueueSource.Subscriptions(tapped.id))
                                    },
                                )
                                Spacer(modifier = Modifier.height(ShelfSpacing))
                                HorizontalDivider()
                            }
                        }
                    }

                    if (displayedVideos.isEmpty() && displayedShorts.isEmpty() && !state.isLoading) {
                        item(key = "subs_filter_empty", span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp, horizontal = 24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text =
                                        if (selectedFilter == SubscriptionQuickFilter.TODAY) {
                                            "No new uploads today"
                                        } else {
                                            "No videos yet — pull down to refresh"
                                        },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    itemsIndexed(
                        items = displayedVideos,
                        key = { _, video -> video.id },
                        contentType = { index, _ -> if (plan.isListCard(index)) "video_row" else "video_stacked" },
                        span = { index, _ -> plan.span(index, spansOwnRow = false, maxLineSpan = maxLineSpan) },
                    ) { index, video ->
                        MediaVideoCard(
                            video = video,
                            spec = plan.videoCard(index),
                            onClick = { onVideoClick(video) },
                        )
                    }
                }
            }
            if (onShowNewVideos != null) {
                FlowNewItemsButton(
                    visible = state.hasHeldVideos,
                    label = stringResource(R.string.home_new_videos),
                    onClick = {
                        onShowNewVideos()
                        scope.launch { gridState.scrollToItem(0) }
                    },
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = topPadding),
                )
            }
        }
    }
}

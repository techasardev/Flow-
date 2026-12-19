package io.github.aedev.flow.ui.screens.subscriptions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.aedev.flow.data.model.Channel

internal val GroupRowHorizontalPadding = 12.dp
private val HeaderTopPadding = 6.dp
private val HeaderBottomPadding = 8.dp

enum class SubscriptionQuickFilter(val label: String) {
    ALL("All"),
    TODAY("Today"),
    VIDEOS("Videos"),
    SHORTS("Shorts"),
}

@Composable
internal fun SubscriptionsFeedHeader(
    state: SubscriptionsUiState,
    topChannels: List<Channel>,
    onChannelClick: (Channel) -> Unit,
    onViewAllClick: () -> Unit,
    onMusicSubscriptionsClick: () -> Unit,
    onGroupSelected: (String?) -> Unit,
    onManageGroups: () -> Unit,
    modifier: Modifier = Modifier,
    postsSelected: Boolean = false,
    onPostsClick: (() -> Unit)? = null,
    pinnedCount: Int = 0,
    onTogglePin: ((Channel) -> Unit)? = null,
    selectedFilter: SubscriptionQuickFilter = SubscriptionQuickFilter.ALL,
    onFilterSelected: (SubscriptionQuickFilter) -> Unit = {},
) {
    Column(modifier = modifier) {
        SubscriptionsQuickAccessRow(
            channels = topChannels,
            onChannelClick = onChannelClick,
            onViewAllClick = onViewAllClick,
            onMusicClick = onMusicSubscriptionsClick,
            pinnedCount = pinnedCount,
            onTogglePin = onTogglePin,
            newUploadChannelIds = state.newUploadChannelIds,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = HeaderTopPadding, bottom = HeaderBottomPadding),
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            contentPadding = PaddingValues(horizontal = GroupRowHorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SubscriptionQuickFilter.entries.forEach { filter ->
                item(key = "sub_filter_${filter.name}") {
                    val selected = !postsSelected && selectedFilter == filter
                    YouTubeSubFilterChip(
                        label = filter.label,
                        selected = selected,
                        onClick = { onFilterSelected(filter) },
                    )
                }
            }
            if (onPostsClick != null) {
                item(key = "sub_filter_posts") {
                    YouTubeSubFilterChip(
                        label = "Posts",
                        selected = postsSelected,
                        onClick = onPostsClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun YouTubeSubFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val containerColor =
        if (selected) {
            MaterialTheme.colorScheme.onBackground
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
        }
    val contentColor =
        if (selected) {
            MaterialTheme.colorScheme.background
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        contentColor = contentColor,
        modifier = Modifier.height(32.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

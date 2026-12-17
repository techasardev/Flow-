package io.github.aedev.flow.ui.screens.subscriptions

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.aedev.flow.data.model.Channel

internal val GroupRowHorizontalPadding = 12.dp
private val HeaderTopPadding = 6.dp
private val HeaderBottomPadding = 8.dp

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
    }
}

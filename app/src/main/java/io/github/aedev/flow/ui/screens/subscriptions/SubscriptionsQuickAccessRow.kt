package io.github.aedev.flow.ui.screens.subscriptions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.aedev.flow.data.model.Channel
import io.github.aedev.flow.ui.components.shared.dpadFocusGroup

private val RowHorizontalPadding = 12.dp
private val AvatarSpacing = 12.dp
private val PinDividerHeight = 40.dp
private val PinDividerTopPadding = 8.dp
private val AvatarHeight = 56.dp

@Composable
internal fun SubscriptionsQuickAccessRow(
    channels: List<Channel>,
    onChannelClick: (Channel) -> Unit,
    onViewAllClick: () -> Unit,
    onMusicClick: () -> Unit,
    modifier: Modifier = Modifier,
    pinnedCount: Int = 0,
    onTogglePin: ((Channel) -> Unit)? = null,
    newUploadChannelIds: Set<String> = emptySet(),
) {
    val listState = rememberLazyListState()
    val pinnedIds = channels.take(pinnedCount).map(Channel::id)
    LaunchedEffect(pinnedIds) { listState.animateScrollToItem(0) }

    Column(modifier = modifier) {
        if (channels.any { it.isMusic }) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = RowHorizontalPadding, vertical = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SubscriptionMusicPill(
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    iconSize = 14.dp,
                    textStyle = MaterialTheme.typography.labelMedium,
                    onClick = onMusicClick,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            LazyRow(
                state = listState,
                modifier = Modifier.weight(1f).dpadFocusGroup(),
                contentPadding =
                    PaddingValues(
                        start = RowHorizontalPadding,
                        end = 8.dp,
                    ),
                horizontalArrangement = Arrangement.spacedBy(AvatarSpacing),
            ) {
                items(channels.take(pinnedCount), key = { it.id }) { channel ->
                    ChannelAvatarItem(
                        channel = channel,
                        onClick = { onChannelClick(channel) },
                        isPinned = true,
                        hasNewUploads = channel.id in newUploadChannelIds,
                        onTogglePin = onTogglePin?.let { toggle -> { toggle(channel) } },
                    )
                }
                if (pinnedCount > 0 && channels.size > pinnedCount) {
                    item(key = "pinned_divider") {
                        VerticalDivider(modifier = Modifier.padding(top = PinDividerTopPadding).height(PinDividerHeight))
                    }
                }
                items(channels.drop(pinnedCount), key = { it.id }) { channel ->
                    ChannelAvatarItem(
                        channel = channel,
                        onClick = { onChannelClick(channel) },
                        hasNewUploads = channel.id in newUploadChannelIds,
                        onTogglePin = onTogglePin?.let { toggle -> { toggle(channel) } },
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier =
                    Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .height(AvatarHeight)
                        .clickable(onClick = onViewAllClick)
                        .padding(horizontal = 14.dp),
            ) {
                Text(
                    text = "All",
                    color = Color(0xFF3EA6FF),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

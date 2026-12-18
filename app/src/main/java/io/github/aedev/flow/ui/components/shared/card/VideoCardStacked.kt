package io.github.aedev.flow.ui.components.shared.card

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import io.github.aedev.flow.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Comment
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.aedev.flow.data.model.Video
import io.github.aedev.flow.ui.components.shared.ChannelAvatarStack
import io.github.aedev.flow.ui.components.shared.LocalDpadNavigation
import io.github.aedev.flow.ui.components.shared.videoMetadataLine
import io.github.aedev.flow.ui.theme.cardTitle
import io.github.aedev.flow.ui.theme.cardTitleSmall

@Composable
internal fun VideoCardStacked(
    video: Video,
    onClick: () -> Unit,
    showChannel: Boolean,
    useInternalPadding: Boolean,
    density: VideoCardDensity,
    reason: String?,
    whyShown: String?,
    fullBleed: Boolean,
    modifier: Modifier = Modifier,
) {
    val state = rememberVideoCardState(video)
    val cardPreferences = LocalVideoCardPreferences.current
    val actions = LocalVideoCardActions.current
    val dense = density == VideoCardDensity.Dense

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .clip(RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp))
                .background(Color(0xFF1A1A1D))
                .videoCardClickable(state, onClick),
    ) {
        VideoCardThumbnail(
            state = state,
            isUpcoming = video.isUpcoming,
            shape = RectangleShape,
            modifier = Modifier.fillMaxWidth(),
        )

        if (dense) {
            StackedCardText(
                video = video,
                state = state,
                showChannel = showChannel,
                reason = reason,
                dense = true,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
            )
        } else {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
            ) {
                // Full-width Title (YouTube style)
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.cardTitle,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().padding(end = 6.dp),
                )

                Spacer(Modifier.height(10.dp))

                // Bottom Row: Left = Avatar + Channel/Views, Right = Like, Comment, Save, More
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (showChannel) {
                        ChannelAvatarStack(
                            urls = state.avatarUrls,
                            contentDescription = state.channelName,
                            avatarSize = 36.dp,
                            modifier =
                                Modifier
                                    .clip(CircleShape)
                                    .videoCardChannelClickable(state),
                        )
                        Spacer(Modifier.width(10.dp))
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        if (showChannel && state.channelName.isNotBlank()) {
                            Text(
                                text = state.channelName,
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text =
                                videoMetadataLine(
                                    video = video,
                                    isUpcoming = video.isUpcoming,
                                    channelName = state.channelName,
                                    includeChannel = false,
                                ),
                            fontSize = 12.5.sp,
                            color = if (video.isUpcoming) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.62f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    var liked by remember(video.id) { mutableStateOf(false) }
                    var saved by remember(video.id) { mutableStateOf(false) }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(end = 6.dp),
                    ) {
                        Icon(
                            imageVector = if (liked) ImageVector.vectorResource(R.drawable.ic_yt_like_filled) else ImageVector.vectorResource(R.drawable.ic_yt_like_outline),
                            contentDescription = "Like",
                            tint = if (liked) Color(0xFF3EA6FF) else Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(22.dp).clickable { liked = !liked },
                        )
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_yt_comment_outline),
                            contentDescription = "Comments",
                            tint = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(22.dp).clickable { onClick() },
                        )
                        Icon(
                            imageVector = if (saved) ImageVector.vectorResource(R.drawable.ic_yt_bookmark_filled) else ImageVector.vectorResource(R.drawable.ic_yt_bookmark_outline),
                            contentDescription = "Save",
                            tint = if (saved) Color(0xFF3EA6FF) else Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(22.dp).clickable { saved = !saved },
                        )
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_yt_more_horiz),
                            contentDescription = "More",
                            tint = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(22.dp).clickable { state.sheets.showQuickActions = true },
                        )
                    }
                }

                MembersOnlyLabel(video)
                (rememberAiListLabel(video) ?: reason)?.let { CardReasonLabel(it) }
            }
        }

        if (!dense && !LocalDpadNavigation.current && (cardPreferences.actionsEnabled || cardPreferences.markWatchedEnabled)) {
            VideoCardFeedback(
                state = state,
                showRating = cardPreferences.actionsEnabled,
                showWatched = cardPreferences.markWatchedEnabled,
                actions = actions,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = VideoCardDefaults.Inset)
                        .padding(bottom = VideoCardDefaults.Inset),
            )
        }
    }

    VideoCardSheets(state = state, showChannel = showChannel, whyShown = whyShown)
}

@Composable
private fun StackedCardText(
    video: Video,
    state: VideoCardState,
    showChannel: Boolean,
    reason: String?,
    dense: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (dense) DenseTextSpacing else VideoCardDefaults.StackedTextSpacing),
    ) {
        Text(
            text = state.title,
            style = if (dense) MaterialTheme.typography.cardTitleSmall else MaterialTheme.typography.cardTitle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text =
                videoMetadataLine(
                    video = video,
                    isUpcoming = video.isUpcoming,
                    channelName = state.channelName,
                    includeChannel = showChannel,
                ),
            style = MaterialTheme.typography.bodySmall,
            color = if (video.isUpcoming) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = if (dense) 1 else 2,
            overflow = TextOverflow.Ellipsis,
        )
        MembersOnlyLabel(video)
        (rememberAiListLabel(video) ?: reason)?.let { CardReasonLabel(it) }
    }
}

@Composable
internal fun stackedThumbnailShape(
    dense: Boolean,
    fullBleed: Boolean,
): Shape =
    when {
        fullBleed -> RectangleShape
        dense -> MaterialTheme.shapes.medium
        else -> MaterialTheme.shapes.large
    }

private val DenseTextSpacing = 2.dp

internal fun showsAvatarBesideTitle(
    width: Int,
    avatarWidth: Int,
    actionsWidth: Int,
    gap: Int,
    minTitleWidth: Int,
): Boolean = avatarWidth > 0 && width - actionsWidth - gap - avatarWidth - gap >= minTitleWidth

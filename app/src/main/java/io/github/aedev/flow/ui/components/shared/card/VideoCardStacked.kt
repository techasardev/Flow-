package io.github.aedev.flow.ui.components.shared.card

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.aedev.flow.data.model.Video
import io.github.aedev.flow.ui.components.shared.ChannelAvatarStack
import io.github.aedev.flow.ui.components.shared.LocalDpadNavigation
import io.github.aedev.flow.ui.components.shared.videoMetadataLine
import io.github.aedev.flow.ui.theme.cardTitle
import io.github.aedev.flow.ui.theme.cardTitleSmall

/**
 * The thumbnail across the full width with the details beneath: feeds and grids. A dense card has no
 * room for the feedback buttons either; the long-press menu holds the same three actions.
 */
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
                        .padding(top = DenseDetailsTopPadding, bottom = DenseDetailsBottomPadding),
            )
        } else {
            // The avatar's 48 dp target overhangs its 40 dp image by 4 dp, so the row gives those 4 dp back
            // and the avatar still lines up where it always has.
            CardDetailsRow(
                spacing = if (showChannel) 8.dp else 12.dp,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = if (showChannel) 8.dp else 12.dp, top = 12.dp, bottom = 12.dp),
                avatar = {
                    if (showChannel) {
                        ChannelAvatarStack(
                            urls = state.avatarUrls,
                            contentDescription = state.channelName,
                            avatarSize = VideoCardDefaults.AvatarSize,
                            modifier =
                                Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .videoCardChannelClickable(state),
                        )
                    }
                },
                actions = {
                    var liked by remember(video.id) { mutableStateOf(false) }
                    var saved by remember(video.id) { mutableStateOf(false) }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(end = 4.dp),
                    ) {
                        Icon(
                            imageVector = if (liked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                            contentDescription = "Like",
                            tint = if (liked) Color(0xFF3EA6FF) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp).clickable { liked = !liked },
                        )
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Comments",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp).clickable { onClick() },
                        )
                        Icon(
                            imageVector = if (saved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Save",
                            tint = if (saved) Color(0xFF3EA6FF) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp).clickable { saved = !saved },
                        )
                        VideoCardSideActions(
                            state = state,
                            showWatched = false,
                            onWatched = actions.onWatched,
                            alignTo = 0.dp,
                        )
                    }
                },
            ) {
                StackedCardText(video = video, state = state, showChannel = showChannel, reason = reason, dense = false)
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
            color =
                if (video.isUpcoming) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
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
private val DenseDetailsTopPadding = 6.dp
private val DenseDetailsBottomPadding = 8.dp

/** Whether [width] holds the avatar, the menu and a title of at least [minTitleWidth] side by side. */
internal fun showsAvatarBesideTitle(
    width: Int,
    avatarWidth: Int,
    actionsWidth: Int,
    gap: Int,
    minTitleWidth: Int,
): Boolean = avatarWidth > 0 && width - actionsWidth - gap - avatarWidth - gap >= minTitleWidth

/** Narrower than this, a title beside the avatar wraps to a few letters a line. */
private val MinTitleWidth = 80.dp

/**
 * The details under the thumbnail: avatar, text, then the menu. A card too narrow for a readable
 * title beside the avatar, such as three cards across a phone, leaves the avatar out; the channel
 * name is still in the line under the title.
 */
@Composable
private fun CardDetailsRow(
    spacing: Dp,
    avatar: @Composable () -> Unit,
    actions: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    text: @Composable () -> Unit,
) {
    Layout(
        contents = listOf(avatar, text, actions),
        modifier = modifier,
    ) { (avatarMeasurables, textMeasurables, actionMeasurables), constraints ->
        val width = constraints.maxWidth
        val gap = spacing.roundToPx()
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val actionPlaceables = actionMeasurables.map { it.measure(loose) }
        val actionsWidth = actionPlaceables.maxOfOrNull { it.width } ?: 0
        val avatarPlaceables = avatarMeasurables.map { it.measure(loose) }
        val avatarWidth = avatarPlaceables.maxOfOrNull { it.width } ?: 0
        val showAvatar = showsAvatarBesideTitle(width, avatarWidth, actionsWidth, gap, MinTitleWidth.roundToPx())
        val textX = if (showAvatar) avatarWidth + gap else 0
        val textWidth = (width - actionsWidth - gap - textX).coerceAtLeast(0)
        val textPlaceables = textMeasurables.map { it.measure(loose.copy(minWidth = textWidth, maxWidth = textWidth)) }
        val height =
            maxOf(
                textPlaceables.maxOfOrNull { it.height } ?: 0,
                if (showAvatar) avatarPlaceables.maxOfOrNull { it.height } ?: 0 else 0,
                actionPlaceables.maxOfOrNull { it.height } ?: 0,
            ).coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(width, height) {
            if (showAvatar) avatarPlaceables.forEach { it.placeRelative(0, 0) }
            textPlaceables.forEach { it.placeRelative(textX, 0) }
            actionPlaceables.forEach { it.placeRelative(width - actionsWidth, 0) }
        }
    }
}

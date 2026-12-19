package io.github.aedev.flow.ui.components.shorts

import androidx.compose.foundation.layout.width
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.aedev.flow.R
import io.github.aedev.flow.ui.components.shared.ChannelAvatarImage
import io.github.aedev.flow.ui.theme.PlayerScrimContent
import kotlinx.coroutines.launch

private val LikeRed = Color(0xFFFF2D55)
private val RailSpacing = 14.dp
private val RailButtonSize = 44.dp
private val RailIconSize = 28.dp
private val RailLabelSpacing = 2.dp
private val SoundDiscSize = 36.dp
private val AvatarCornerRadius = 8.dp

/** Right-edge YouTube Shorts action rail: Heart, Comment, Bookmark, Share, rounded-square avatar (••• moved to top bar). */
@Composable
internal fun ShortsActionRail(
    isLiked: Boolean,
    likeLabel: String,
    onLikeClick: () -> Unit,
    commentLabel: String,
    onCommentsClick: () -> Unit,
    isSaved: Boolean,
    saveLabel: String,
    onSaveClick: () -> Unit,
    shareLabel: String,
    onShareClick: () -> Unit,
    moreLabel: String,
    onMoreClick: () -> Unit,
    channelAvatarUrl: String,
    channelName: String,
    isDiscSpinning: Boolean,
    modifier: Modifier = Modifier,
) {
    val likeScale = remember { Animatable(1f) }
    val ringProgress = remember { Animatable(1f) }
    var wasLiked by remember { mutableStateOf(isLiked) }

    LaunchedEffect(isLiked) {
        if (isLiked && !wasLiked) {
            launch {
                likeScale.snapTo(0.68f)
                likeScale.animateTo(
                    targetValue = 1.28f,
                    animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
                )
                likeScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.4f, stiffness = 480f),
                )
            }
            launch {
                ringProgress.snapTo(0f)
                ringProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                )
            }
        } else if (!isLiked) {
            likeScale.snapTo(1f)
            ringProgress.snapTo(1f)
        }
        wasLiked = isLiked
    }
Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(RailSpacing),
        modifier = modifier.width(52.dp),
    ) {
        ShortsRailAction(
            icon = ImageVector.vectorResource(if (isLiked) R.drawable.ic_yt_like_filled else R.drawable.ic_yt_like_outline),
            label = likeLabel,
            reserveLabelHeight = true,
            contentDescription = stringResource(R.string.action_like),
            contentColor = if (isLiked) LikeRed else PlayerScrimContent,
            onClick = onLikeClick,
            haptic = null,
            ringProgress = if (ringProgress.value < 0.99f) ringProgress.value else null,
            iconModifier =
                Modifier.graphicsLayer {
                    scaleX = likeScale.value
                    scaleY = likeScale.value
                },
        )
        ShortsRailAction(
            icon = ImageVector.vectorResource(R.drawable.ic_yt_comment_outline),
            label = commentLabel,
            reserveLabelHeight = true,
            contentDescription = stringResource(R.string.action_comments),
            onClick = onCommentsClick,
        )
        ShortsRailAction(
            icon = ImageVector.vectorResource(if (isSaved) R.drawable.ic_yt_bookmark_filled else R.drawable.ic_yt_bookmark_outline),
            label = saveLabel,
            contentDescription = stringResource(R.string.action_save),
            contentColor = if (isSaved) PlayerScrimContent else PlayerScrimContent,
            onClick = onSaveClick,
            haptic = null,
        )
        ShortsRailAction(
            icon = ImageVector.vectorResource(R.drawable.ic_yt_share_outline),
            label = shareLabel,
            contentDescription = stringResource(R.string.action_share),
            onClick = onShareClick,
        )
        ShortsRailAction(
            icon = ImageVector.vectorResource(R.drawable.ic_yt_more_horiz),
            label = "",
            contentDescription = stringResource(R.string.cd_more_options),
            onClick = onMoreClick,
        )
        ShortsSoundDisc(
            avatarUrl = channelAvatarUrl,
            channelName = channelName,
        )
    }
}

@Composable
private fun ShortsRailAction(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    contentColor: Color = PlayerScrimContent,
    haptic: HapticFeedbackType? = HapticFeedbackType.ContextClick,
    ringProgress: Float? = null,
    iconModifier: Modifier = Modifier,
    reserveLabelHeight: Boolean = false,
) {
    val haptics = LocalHapticFeedback.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier
                    .size(RailButtonSize)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (haptic != null) haptics.performHapticFeedback(haptic)
                            onClick()
                        },
                    ),
        ) {
            if (ringProgress != null) {
                Canvas(modifier = Modifier.size(RailButtonSize)) {
                    val radius = size.minDimension * (0.28f + 0.24f * ringProgress)
                    drawCircle(
                        color = LikeRed.copy(alpha = (1f - ringProgress).coerceIn(0f, 1f) * 0.75f),
                        radius = radius,
                        style = Stroke(width = (3.5f * (1f - ringProgress)).coerceAtLeast(1f)),
                    )
                }
            }
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = iconModifier.size(RailIconSize),
            )
        }
        if (label.isNotBlank() || reserveLabelHeight) {
            Spacer(modifier = Modifier.height(RailLabelSpacing))
            Box(modifier = Modifier.height(16.dp), contentAlignment = Alignment.Center) {
                if (label.isNotBlank()) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(shadow = ShortsOverlayDefaults.TextShadow),
                        color = PlayerScrimContent,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun ShortsSoundDisc(
    avatarUrl: String,
    channelName: String,
) {
    val shape = RoundedCornerShape(AvatarCornerRadius)
    Box(
        modifier =
            Modifier
                .size(SoundDiscSize)
                .clip(shape)
                .border(1.5.dp, Color.White.copy(alpha = 0.9f), shape),
    ) {
        ChannelAvatarImage(
            url = avatarUrl,
            contentDescription = channelName,
            modifier = Modifier.fillMaxSize().clip(shape),
        )
    }
}

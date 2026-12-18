package io.github.aedev.flow.ui.components.shorts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.aedev.flow.R
import io.github.aedev.flow.data.local.ThumbnailQuality
import io.github.aedev.flow.innertube.pages.reel.reelPosterUrl
import io.github.aedev.flow.ui.components.shared.LocalThumbnailQuality
import io.github.aedev.flow.ui.components.shared.VideoThumbnailImage
import io.github.aedev.flow.ui.theme.PlayerScrim
import io.github.aedev.flow.ui.theme.PlayerScrimContent
import io.github.aedev.flow.ui.theme.PlayerScrimImmersiveBackdrop
import io.github.aedev.flow.ui.theme.PlayerScrimPanel
import io.github.aedev.flow.utils.ThumbnailUrlResolver
import kotlinx.coroutines.delay

private const val LIKE_BURST_MS = 800L
private const val PAUSE_INDICATOR_SCALE_IN = 0.6f
private const val PAUSE_INDICATOR_SCALE_OUT = 1.2f
private const val LIKE_BURST_SCALE_IN = 0.3f
private const val LIKE_BURST_SCALE_OUT = 1.4f
private const val ICON_SWAP_SCALE = 0.7f

internal object ShortsOverlayDefaults {
    /** Text resting on video keeps a soft shadow so a bright frame cannot swallow it. */
    val TextShadow = Shadow(color = PlayerScrim, blurRadius = 4f)
    val ControlsBottomOffset = 34.dp
    val SeekBarTouchHeight = 28.dp
    val SpeedBoostTopPadding = 80.dp
    val AutoScrollBadgeTopPadding = 56.dp
    val PauseIndicatorSize = 72.dp
    val PauseIndicatorIconSize = 40.dp
    val LikeBurstSize = 120.dp

    /** Room left between captions and the title and channel rows under them. */
    val CaptionsGap = 8.dp
}

/** The reel's poster, shown until its first frame and never while it is buffering mid-play. */
@Composable
internal fun ShortsReelPoster(
    visible: Boolean,
    videoId: String,
    thumbnailUrl: String,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
        exit = fadeOut(MaterialTheme.motionScheme.defaultEffectsSpec()),
        modifier = modifier,
    ) {
        // The player owns this frame: with thumbnails off it still loads the smallest portrait tier.
        val quality = LocalThumbnailQuality.current
        CompositionLocalProvider(
            LocalThumbnailQuality provides (if (quality == ThumbnailQuality.OFF) ThumbnailQuality.LOW else quality),
        ) {
            VideoThumbnailImage(
                videoId = videoId,
                model = thumbnailUrl.takeIf(ThumbnailUrlResolver::isPortraitReelPoster) ?: reelPosterUrl(videoId),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                portrait = true,
            )
        }
    }
}

@Composable
internal fun ShortsAutoScrollBadge(
    visible: Boolean,
    seconds: Int,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
        exit = fadeOut(MaterialTheme.motionScheme.defaultEffectsSpec()),
        modifier = modifier,
    ) {
        Surface(color = PlayerScrimPanel, shape = CircleShape) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = PlayerScrimContent,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.shorts_auto_scroll_active_template, seconds),
                    color = PlayerScrimContent,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
internal fun ShortsPauseIndicator(
    visible: Boolean,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter =
            scaleIn(MaterialTheme.motionScheme.fastSpatialSpec(), initialScale = PAUSE_INDICATOR_SCALE_IN) +
                fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()),
        exit =
            scaleOut(MaterialTheme.motionScheme.defaultEffectsSpec(), targetScale = PAUSE_INDICATOR_SCALE_OUT) +
                fadeOut(MaterialTheme.motionScheme.defaultEffectsSpec()),
        modifier = modifier,
    ) {
        Box(
            modifier =
                Modifier
                    .size(ShortsOverlayDefaults.PauseIndicatorSize)
                    .background(PlayerScrimImmersiveBackdrop, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            val iconSwapSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
            AnimatedContent(
                targetState = isPlaying,
                transitionSpec = {
                    (scaleIn(iconSwapSpec, initialScale = ICON_SWAP_SCALE) + fadeIn(iconSwapSpec)) togetherWith
                        (scaleOut(iconSwapSpec, targetScale = ICON_SWAP_SCALE) + fadeOut(iconSwapSpec))
                },
                label = "shorts_play_pause",
            ) { playing ->
                Icon(
                    imageVector = if (playing) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = stringResource(if (playing) R.string.cd_play else R.string.cd_pause),
                    tint = PlayerScrimContent,
                    modifier = Modifier.size(ShortsOverlayDefaults.PauseIndicatorIconSize),
                )
            }
        }
    }
}

@Composable
internal fun ShortsLikeBurst(
    visible: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return
    val scale = remember { Animatable(0.3f) }
    val alpha = remember { Animatable(0f) }
    val tilt = remember { Animatable(-14f) }
    val burst = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        alpha.snapTo(1f)
        launch {
            scale.animateTo(1.18f, tween(160, easing = FastOutSlowInEasing))
            scale.animateTo(0.96f, spring(dampingRatio = 0.45f, stiffness = 480f))
            delay(260L)
            scale.animateTo(1.32f, tween(210, easing = FastOutSlowInEasing))
        }
        launch { tilt.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = 360f)) }
        launch { burst.animateTo(1f, tween(520, easing = FastOutSlowInEasing)) }
        delay(440L)
        alpha.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
        onFinished()
    }
    val red = Color(0xFFFF2D55)
    Box(contentAlignment = Alignment.Center, modifier = modifier.size(ShortsOverlayDefaults.LikeBurstSize * 1.9f)) {
        Canvas(Modifier.size(ShortsOverlayDefaults.LikeBurstSize * 1.9f)) {
            val p = burst.value
            val c = Offset(size.width / 2f, size.height / 2f)
            val base = size.minDimension * 0.28f
            drawCircle(red.copy(alpha = ((1f - p) * 0.7f).coerceIn(0f, 1f)), base + size.minDimension * 0.20f * p, c, style = Stroke((6f * (1f - p * 0.7f)).coerceAtLeast(1.5f)))
            val dotA = ((1f - p) * 0.95f).coerceIn(0f, 1f)
            val dotR = (7f * (1f - p * 0.6f)).coerceAtLeast(1.5f)
            for (i in 0 until 8) {
                val a = (2.0 * PI * i) / 8.0
                val d = base * 0.95f + size.minDimension * 0.22f * p
                drawCircle(if (i % 2 == 0) red.copy(alpha = dotA) else Color.White.copy(alpha = dotA), dotR, Offset(c.x + (d * cos(a)).toFloat(), c.y + (d * sin(a)).toFloat()))
            }
        }
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_yt_like_filled),
            contentDescription = stringResource(R.string.cd_liked),
            tint = red,
            modifier = Modifier.size(ShortsOverlayDefaults.LikeBurstSize).graphicsLayer {
                scaleX = scale.value; scaleY = scale.value; rotationZ = tilt.value; this.alpha = alpha.value
            },
        )
    }
}

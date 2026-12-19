package io.github.aedev.flow.ui.components.layout.topbar

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.BottomAppBarState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.aedev.flow.ui.LocalStatusBarHero
import io.github.aedev.flow.ui.components.layout.navigation.flowUsesNavigationRail
import io.github.aedev.flow.ui.theme.topBarBlurTint
import io.github.aedev.flow.ui.utils.LocalBarBlur
import io.github.aedev.flow.ui.utils.backdropBlur
import io.github.aedev.flow.ui.utils.backdropSource
import io.github.aedev.flow.ui.utils.rememberBackdrop
import io.github.aedev.flow.ui.utils.rememberTouchExplorationEnabled
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Stable
class FlowScrollAwayState internal constructor(
    internal val barState: BottomAppBarState,
) {
    val headerOffsetPx: Float
        get() = barState.heightOffset

    suspend fun show(animationSpec: AnimationSpec<Float>) {
        if (barState.heightOffset == 0f) return
        animate(barState.heightOffset, 0f, animationSpec = animationSpec) { value, _ -> barState.heightOffset = value }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberFlowScrollAwayState(): FlowScrollAwayState {
    val barState = rememberBottomAppBarState()
    return remember(barState) { FlowScrollAwayState(barState) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlowScrollAwayLayout(
    header: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    state: FlowScrollAwayState = rememberFlowScrollAwayState(),
    hideOnScroll: Boolean = true,
    showHeader: Boolean = true,
    content: @Composable (topPadding: Dp) -> Unit,
) {
    val density = LocalDensity.current
    val statusBarTopPx = WindowInsets.statusBars.getTop(density)
    val statusBarTop = with(density) { statusBarTopPx.toDp() }
    val pinned = !showHeader || !hideOnScroll || rememberTouchExplorationEnabled() || flowUsesNavigationRail()
    val canScroll = rememberUpdatedState(!pinned)
    val motion = MaterialTheme.motionScheme
    val behavior =
        BottomAppBarDefaults.exitAlwaysScrollBehavior(
            state = state.barState,
            canScroll = { canScroll.value },
            snapAnimationSpec = motion.fastSpatialSpec(),
            flingAnimationSpec = rememberSplineBasedDecay(),
        )
    LaunchedEffect(pinned) { if (pinned) state.barState.heightOffset = 0f }

    val statusBarHero = LocalStatusBarHero.current
    val claim = remember { Any() }
    DisposableEffect(statusBarHero) {
        statusBarHero?.claim(claim, themedIcons = true)
        onDispose { statusBarHero?.release(claim) }
    }

    var headerHeightPx by rememberSaveable { mutableIntStateOf(0) }
    val headerHeight =
        if (!showHeader) {
            0.dp
        } else if (headerHeightPx > 0) {
            with(density) { headerHeightPx.toDp() }
        } else {
            statusBarTop + TopAppBarDefaults.TopAppBarExpandedHeight
        }
    val ground = MaterialTheme.colorScheme.background
    val blur = LocalBarBlur.current
    val backdrop = rememberBackdrop()
    val blurTint = MaterialTheme.colorScheme.topBarBlurTint

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .nestedScroll(behavior.nestedScrollConnection)
                .drawWithContent {
                    drawContent()
                    if (statusBarTopPx > 0) {
                        drawRect(
                            color = ground,
                            topLeft = Offset.Zero,
                            size = Size(size.width, statusBarTopPx.toFloat()),
                        )
                    }
                },
    ) {
        Box(if (blur) Modifier.fillMaxSize().backdropSource(backdrop) else Modifier.fillMaxSize()) {
            content(headerHeight)
        }
        if (showHeader) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .onSizeChanged { size ->
                            headerHeightPx = size.height
                            val limit = -size.height.toFloat()
                            state.barState.heightOffsetLimit = limit
                            state.barState.heightOffset = state.barState.heightOffset.coerceIn(limit, 0f)
                        }.offset { IntOffset(0, state.barState.heightOffset.roundToInt()) }
                        .then(
                            if (blur) {
                                Modifier.backdropBlur(backdrop, tint = blurTint, fallback = ground, shape = RectangleShape)
                            } else {
                                Modifier.background(ground)
                            },
                        ),
            ) {
                Spacer(Modifier.height(statusBarTop))
                CompositionLocalProvider(LocalTopBarOverBackdrop provides blur) {
                    header()
                }
            }
        }
    }
}

internal val LocalTopBarOverBackdrop = staticCompositionLocalOf { false }

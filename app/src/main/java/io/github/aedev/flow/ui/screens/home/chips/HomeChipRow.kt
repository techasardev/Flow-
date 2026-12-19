package io.github.aedev.flow.ui.screens.home.chips

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val ChipRowHeight = 44.dp
private val PillHeight = 32.dp

internal val FUSION_TOP_TABS = listOf(
    HomeChip.All.key to "Home",
    HomeChip.RecentlyUploaded.key to "Subs",
    HomeChip.Live.key to "Cartoons",
    HomeChip.Watched.key to "Islamic",
    HomeChip.NewToYou.key to "More",
)

@Composable
internal fun HomeChipRow(
    state: HomeChipsState,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    pagerPosition: (() -> Float)? = null,
) {
    val bounds = remember { mutableStateMapOf<String, Pair<Float, Float>>() }
    var isDragging by remember { mutableStateOf(false) }
    var dragCenterX by remember { mutableFloatStateOf(0f) }

    val currentSelected by rememberUpdatedState(state.selected)
    val currentOnSelect by rememberUpdatedState(onSelect)

    val activeKey by remember(pagerPosition, state.selected) {
        derivedStateOf {
            val pos = pagerPosition?.invoke()
            if (!isDragging && pos != null) {
                FUSION_TOP_TABS[pos.roundToInt().coerceIn(0, FUSION_TOP_TABS.lastIndex)].first
            } else {
                state.selected
            }
        }
    }

    val activeBounds = bounds[activeKey]
    val minX = bounds.values.minOfOrNull { it.first } ?: 0f
    val maxRight = bounds.values.maxOfOrNull { it.first + it.second } ?: 0f
    val activeW = activeBounds?.second ?: 0f
    val targetX =
        if (isDragging && activeW > 0f) {
            (dragCenterX - activeW / 2f).coerceIn(minX, (maxRight - activeW).coerceAtLeast(minX))
        } else {
            activeBounds?.first ?: 0f
        }
    val animatedX by animateFloatAsState(
        targetValue = targetX,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = if (isDragging) 1200f else 420f),
        label = "glassPillX",
    )
    val animatedW by animateFloatAsState(
        targetValue = activeW,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
        label = "glassPillW",
    )

    val pillFillBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFF0033).copy(alpha = 0.24f),
                Color.White.copy(alpha = 0.12f),
                Color.White.copy(alpha = 0.07f),
            ),
        )
    }
    val pillBorderBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFF3355).copy(alpha = 0.65f),
                Color.White.copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.08f),
            ),
        )
    }

    Column(modifier = modifier.fillMaxWidth().background(Color.Black)) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(ChipRowHeight)
                    .padding(horizontal = 8.dp)
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                isDragging = true
                                dragCenterX = offset.x
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                dragCenterX = change.position.x
                                val hit =
                                    bounds.entries.firstOrNull { (_, pair) ->
                                        dragCenterX >= pair.first && dragCenterX <= pair.first + pair.second
                                    }?.key
                                if (hit != null && hit != currentSelected) currentOnSelect(hit)
                            },
                            onDragEnd = { isDragging = false },
                            onDragCancel = { isDragging = false },
                        )
                    },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier =
                    Modifier
                        .layout { measurable, _ ->
                            val rawPos = pagerPosition?.invoke()
                            val (px, pw) =
                                if (!isDragging && rawPos != null) {
                                    val clamped = rawPos.coerceIn(0f, FUSION_TOP_TABS.lastIndex.toFloat())
                                    val leftIdx = clamped.toInt().coerceIn(0, FUSION_TOP_TABS.lastIndex)
                                    val rightIdx = (leftIdx + 1).coerceAtMost(FUSION_TOP_TABS.lastIndex)
                                    val frac = (clamped - leftIdx).coerceIn(0f, 1f)
                                    val lb = bounds[FUSION_TOP_TABS[leftIdx].first]
                                    val rb = bounds[FUSION_TOP_TABS[rightIdx].first] ?: lb
                                    if (lb != null && rb != null) {
                                        (lb.first + (rb.first - lb.first) * frac) to (lb.second + (rb.second - lb.second) * frac)
                                    } else {
                                        animatedX to animatedW
                                    }
                                } else {
                                    animatedX to animatedW
                                }
                            val wPx = pw.roundToInt().coerceAtLeast(0)
                            val hPx = PillHeight.roundToPx()
                            if (wPx <= 0) {
                                layout(0, hPx) {}
                            } else {
                                val placeable = measurable.measure(Constraints.fixed(wPx, hPx))
                                layout(wPx, hPx) { placeable.placeRelative(px.roundToInt(), 0) }
                            }
                        }
                        .clip(CircleShape)
                        .background(pillFillBrush, CircleShape)
                        .border(0.9.dp, pillBorderBrush, CircleShape),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FUSION_TOP_TABS.forEach { (key, label) ->
                    val selected = activeKey == key
                    val interactionSource = remember { MutableInteractionSource() }
                    val textColor by animateColorAsState(
                        targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.68f),
                        animationSpec = tween(150),
                        label = "tabTextColor",
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier =
                            Modifier
                                .height(PillHeight)
                                .onGloballyPositioned { coords ->
                                    bounds[key] = coords.positionInParent().x to coords.size.width.toFloat()
                                }
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = { onSelect(key) },
                                )
                                .padding(horizontal = 12.dp),
                    ) {
                        Text(
                            text = label,
                            fontSize = 13.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = textColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = Color.White.copy(alpha = 0.10f))
    }
}

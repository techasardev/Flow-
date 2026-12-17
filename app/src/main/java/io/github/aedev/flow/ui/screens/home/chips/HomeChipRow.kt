package io.github.aedev.flow.ui.screens.home.chips

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val ChipRowHeight = 42.dp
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
) {
    val density = LocalDensity.current
    val bounds = remember { mutableStateMapOf<String, Pair<Float, Float>>() }
    var isDragging by remember { mutableStateOf(false) }
    var dragCenterX by remember { mutableFloatStateOf(0f) }

    val activeBounds = bounds[state.selected]
    val minX = bounds.values.minOfOrNull { it.first } ?: 0f
    val maxRight = bounds.values.maxOfOrNull { it.first + it.second } ?: 0f
    val activeW = activeBounds?.second ?: 0f

    val targetX =
        if (isDragging && activeW > 0f) {
            (dragCenterX - activeW / 2f).coerceIn(minX, (maxRight - activeW).coerceAtLeast(minX))
        } else {
            activeBounds?.first ?: 0f
        }

    val pillX by animateFloatAsState(
        targetValue = targetX,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = if (isDragging) 900f else 420f),
        label = "glassPillX",
    )
    val pillW by animateFloatAsState(
        targetValue = activeW,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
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
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp)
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
                                if (hit != null && hit != state.selected) {
                                    onSelect(hit)
                                }
                            },
                            onDragEnd = { isDragging = false },
                            onDragCancel = { isDragging = false },
                        )
                    },
            contentAlignment = Alignment.CenterStart,
        ) {
            if (pillW > 0f) {
                Box(
                    modifier =
                        Modifier
                            .offset { IntOffset(pillX.roundToInt(), 0) }
                            .width(with(density) { pillW.toDp() })
                            .height(PillHeight)
                            .clip(CircleShape)
                            .background(pillFillBrush, CircleShape)
                            .border(0.9.dp, pillBorderBrush, CircleShape),
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FUSION_TOP_TABS.forEach { (key, label) ->
                    val selected = state.selected == key
                    val interactionSource = remember { MutableInteractionSource() }
                    val textColor by animateColorAsState(
                        targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.66f),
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
                                .padding(horizontal = 14.dp),
                    ) {
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = textColor,
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = Color.White.copy(alpha = 0.10f))
    }
}

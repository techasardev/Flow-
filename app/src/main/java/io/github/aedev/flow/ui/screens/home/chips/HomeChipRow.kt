package io.github.aedev.flow.ui.screens.home.chips

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    val activeBounds = bounds[state.selected]
    val pillX by animateFloatAsState(
        targetValue = activeBounds?.first ?: 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "glassPillX",
    )
    val pillW by animateFloatAsState(
        targetValue = activeBounds?.second ?: 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "glassPillW",
    )

    Column(modifier = modifier.fillMaxWidth().background(Color.Black)) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(ChipRowHeight)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (pillW > 0f) {
                Box(
                    modifier =
                        Modifier
                            .offset { IntOffset(pillX.roundToInt(), 0) }
                            .width(with(density) { pillW.toDp() })
                            .height(PillHeight)
                            .background(Color.White.copy(alpha = 0.14f), CircleShape)
                            .border(0.8.dp, Color.White.copy(alpha = 0.22f), CircleShape),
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
                        targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.68f),
                        animationSpec = tween(180, easing = FastOutSlowInEasing),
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

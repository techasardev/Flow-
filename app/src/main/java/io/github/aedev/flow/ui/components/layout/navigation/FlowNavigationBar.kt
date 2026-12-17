package io.github.aedev.flow.ui.components.layout.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.aedev.flow.data.local.NavBarLabels

internal const val MAX_BAR_TABS = 5

private val LOCKED_TABS =
    listOf(
        FlowTab.Home,
        FlowTab.Shorts,
        FlowTab.Downloads,
        FlowTab.Library,
    )

@Composable
internal fun FlowNavigationBar(
    tabs: List<FlowTab>,
    selectedTab: FlowTab?,
    onTabSelected: (FlowTab) -> Unit,
    modifier: Modifier = Modifier,
    labels: NavBarLabels = NavBarLabels.NEVER,
    scrub: Boolean = false,
    bouncy: Boolean = false,
    blur: BarBackdrop? = null,
) {
    val activeIdx = LOCKED_TABS.indexOf(selectedTab).coerceAtLeast(0)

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

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(Color.Black)
                .drawBehind {
                    drawLine(
                        color = Color.White.copy(alpha = 0.14f),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 0.75.dp.toPx(),
                    )
                }
                .navigationBarsPadding(),
    ) {
        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            val tabW = maxWidth / LOCKED_TABS.size
            val pillW = 64.dp
            val pillOffset by animateDpAsState(
                targetValue = tabW * activeIdx + (tabW - pillW) / 2f,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
                label = "navGlassPillOffset",
            )

            Box(
                modifier =
                    Modifier
                        .offset(x = pillOffset)
                        .width(pillW)
                        .height(38.dp)
                        .clip(CircleShape)
                        .background(pillFillBrush, CircleShape)
                        .border(0.9.dp, pillBorderBrush, CircleShape),
            )

            Row(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LOCKED_TABS.forEach { tab ->
                    val selected = tab == selectedTab
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) Color.White else Color(0xFFB0B0B0),
                        animationSpec = tween(durationMillis = 150),
                        label = "ytNavColor",
                    )
                    val interactionSource = remember { MutableInteractionSource() }
                    val showLabel = labels.shows(selected)

                    Column(
                        modifier =
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = { onTabSelected(tab) },
                                ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = tab.icon(selected),
                            contentDescription = stringResource(tab.labelRes),
                            tint = contentColor,
                            modifier = Modifier.size(23.dp),
                        )
                        if (showLabel) {
                            Spacer(modifier = Modifier.height(1.dp))
                            Text(
                                text = stringResource(tab.labelRes),
                                color = contentColor,
                                fontSize = 10.sp,
                                lineHeight = 11.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

internal fun NavBarLabels.shows(selected: Boolean): Boolean =
    when (this) {
        NavBarLabels.ALWAYS -> true
        NavBarLabels.SELECTED -> selected
        NavBarLabels.NEVER -> false
    }

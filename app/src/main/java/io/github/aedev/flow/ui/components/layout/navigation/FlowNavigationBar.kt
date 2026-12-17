package io.github.aedev.flow.ui.components.layout.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Slideshow
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
    val animatedPos by animateFloatAsState(
        targetValue = activeIdx.toFloat(),
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "ytNavRedLine",
    )

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(Color.Black)
                .drawBehind {
                    val borderH = 0.75.dp.toPx()
                    drawLine(
                        color = Color.White.copy(alpha = 0.16f),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = borderH,
                    )
                    val tabW = size.width / LOCKED_TABS.size.toFloat()
                    val redW = tabW * 0.42f
                    val startX = animatedPos * tabW + (tabW - redW) / 2f
                    drawLine(
                        color = Color(0xFFFF0033),
                        start = Offset(startX, borderH),
                        end = Offset(startX + redW, borderH),
                        strokeWidth = 2.dp.toPx(),
                    )
                }
                .navigationBarsPadding(),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LOCKED_TABS.forEach { tab ->
                val selected = tab == selectedTab
                val contentColor by animateColorAsState(
                    targetValue = if (selected) Color.White else Color(0xFFB0B0B0),
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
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
                        imageVector = tab.ytIcon(selected),
                        contentDescription = stringResource(tab.labelRes),
                        tint = contentColor,
                        modifier = Modifier.size(24.dp),
                    )
                    if (showLabel) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(tab.labelRes),
                            color = contentColor,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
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

private fun FlowTab.ytIcon(selected: Boolean): ImageVector =
    when (this) {
        FlowTab.Home -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        FlowTab.Shorts -> if (selected) Icons.Filled.Slideshow else Icons.Outlined.Slideshow
        FlowTab.Downloads -> if (selected) Icons.Filled.Download else Icons.Outlined.Download
        FlowTab.Library -> if (selected) Icons.Filled.VideoLibrary else Icons.Outlined.VideoLibrary
        else -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    }

internal fun NavBarLabels.shows(selected: Boolean): Boolean =
    when (this) {
        NavBarLabels.ALWAYS -> true
        NavBarLabels.SELECTED -> selected
        NavBarLabels.NEVER -> false
    }

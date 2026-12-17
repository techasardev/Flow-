package io.github.aedev.flow.ui.components.layout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay

@Composable
fun FlowTopToastHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    snackbar: @Composable (SnackbarData) -> Unit = {},
) {
    val current = hostState.currentSnackbarData
    var displayed by remember { mutableStateOf<SnackbarData?>(null) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(current) {
        if (current != null) {
            displayed = current
            visible = false
            delay(16)
            visible = true
        } else {
            visible = false
            delay(260)
            if (hostState.currentSnackbarData == null) {
                displayed = null
            }
        }
    }

    val data = displayed ?: return

    val fillBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xF21B1B1F),
                Color(0xEB0E0E11),
            ),
        )
    }
    val borderBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.28f),
                Color.White.copy(alpha = 0.08f),
            ),
        )
    }

    Popup(
        alignment = Alignment.TopCenter,
        properties = PopupProperties(focusable = false, clippingEnabled = false),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            AnimatedVisibility(
                visible = visible,
                enter =
                    slideInVertically(
                        initialOffsetY = { -it * 2 },
                        animationSpec = spring(dampingRatio = 0.80f, stiffness = 380f),
                    ) + fadeIn(animationSpec = tween(180)),
                exit =
                    slideOutVertically(
                        targetOffsetY = { -it * 2 },
                        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                    ) + fadeOut(animationSpec = tween(180)),
            ) {
                Row(
                    modifier =
                        Modifier
                            .widthIn(min = 160.dp, max = 380.dp)
                            .shadow(elevation = 14.dp, shape = CircleShape, clip = false)
                            .clip(CircleShape)
                            .background(fillBrush, CircleShape)
                            .border(0.85.dp, borderBrush, CircleShape)
                            .clickable { data.dismiss() }
                            .padding(start = 14.dp, end = if (data.visuals.actionLabel != null) 8.dp else 16.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(7.dp)
                                .background(Color(0xFFFF0033), CircleShape),
                    )
                    Text(
                        text = data.visuals.message,
                        color = Color.White,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    val action = data.visuals.actionLabel
                    if (action != null) {
                        Spacer(modifier = Modifier.width(2.dp))
                        Box(
                            modifier =
                                Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFFFF0033).copy(alpha = 0.22f), CircleShape)
                                    .border(0.7.dp, Color(0xFFFF3355).copy(alpha = 0.55f), CircleShape)
                                    .clickable { data.performAction() }
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = action,
                                color = Color(0xFFFF4D6A),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

package io.github.aedev.flow.ui.components.layout

import androidx.compose.material3.SnackbarDuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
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
            val hasAction = current.visuals.actionLabel != null
            val timeoutMs =
                when (current.visuals.duration) {
                    SnackbarDuration.Short -> if (hasAction) 3500L else 2200L
                    SnackbarDuration.Long -> 4500L
                    SnackbarDuration.Indefinite -> if (hasAction) null else 4500L
                }
            if (timeoutMs != null) {
                delay(timeoutMs)
                current.dismiss()
            }
        } else {
            visible = false
            delay(260)
            if (hostState.currentSnackbarData == null) {
                displayed = null
            }
        }
    }

    val data = displayed ?: return

    Popup(
        alignment = Alignment.TopCenter,
        properties = PopupProperties(focusable = false, clippingEnabled = false),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            AnimatedVisibility(
                visible = visible,
                enter =
                    slideInVertically(
                        initialOffsetY = { -it * 2 },
                        animationSpec = spring(dampingRatio = 0.80f, stiffness = 380f),
                    ) + fadeIn(animationSpec = tween(160)),
                exit =
                    slideOutVertically(
                        targetOffsetY = { -it * 2 },
                        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                    ) + fadeOut(animationSpec = tween(160)),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp)
                            .shadow(elevation = 10.dp, shape = RoundedCornerShape(12.dp), clip = false)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1F1F1F))
                            .clickable { data.dismiss() }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = data.visuals.message,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    val action = data.visuals.actionLabel
                    if (action != null) {
                        Text(
                            text = action,
                            color = Color(0xFF3EA6FF),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            modifier =
                                Modifier
                                    .clickable { data.performAction() }
                                    .padding(start = 16.dp),
                        )
                    }
                }
            }
        }
    }
}

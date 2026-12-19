package io.github.aedev.flow.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.graphics.TransformOrigin
import androidx.navigation.NavBackStackEntry
import io.github.aedev.flow.ui.components.layout.navigation.FlowTab
import io.github.aedev.flow.ui.theme.NavigationMotion

internal enum class NavTransitionKind { NONE, TAB, PAGE, SHORTS_MODAL }

private val INSTANT_ROUTES = setOf(
    MUSIC_PLAYER_ROUTE_PATTERN, LINKED_PLAYLIST_ROUTE_PATTERN, LINKED_VIDEOS_ROUTE_PATTERN,
    PLAYER_ROUTE_PATTERN, ON_REPEAT_SHUFFLE_ROUTE, WIDGET_PLAYLIST_ROUTE,
)

private fun NavBackStackEntry.isModalShorts(): Boolean =
    destination.route?.startsWith("shorts") == true && flowTab() != FlowTab.Shorts

internal fun navTransitionKind(
    fromRoute: String?, fromTab: FlowTab?, toRoute: String?, toTab: FlowTab?, searchIsTab: Boolean,
): NavTransitionKind {
    if (fromRoute in INSTANT_ROUTES || toRoute in INSTANT_ROUTES) return NavTransitionKind.NONE
    val searchInvolved = fromTab == FlowTab.Search || toTab == FlowTab.Search
    val twoTabs = fromTab != null && toTab != null && fromTab != toTab
    return if (twoTabs && (!searchInvolved || searchIsTab)) NavTransitionKind.TAB else NavTransitionKind.PAGE
}

internal class FlowNavTransitions(
    private val searchIsTab: () -> Boolean,
    private val reducedMotion: () -> Boolean = { false },
) {
    private val ease = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    private val modalSpring = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 420f)
    private var tabTapTargetId: String? = null

    fun markTabTap(entryId: String?) { tabTapTargetId = entryId }

    private fun AnimatedContentTransitionScope<NavBackStackEntry>.kind(isPop: Boolean): NavTransitionKind {
        if ((!isPop && targetState.isModalShorts() && !initialState.isModalShorts()) ||
            (isPop && initialState.isModalShorts() && !targetState.isModalShorts())
        ) return NavTransitionKind.SHORTS_MODAL
        val tapTarget = tabTapTargetId
        if (tapTarget != targetState.id) tabTapTargetId = null
        val kind = navTransitionKind(initialState.destination.route, initialState.flowTab(), targetState.destination.route, targetState.flowTab(), searchIsTab())
        val tabSwitch = kind == NavTransitionKind.TAB || (kind == NavTransitionKind.PAGE && tapTarget == targetState.id)
        return when {
            tabSwitch && reducedMotion() -> NavTransitionKind.NONE
            tabSwitch -> NavTransitionKind.TAB
            else -> kind
        }
    }

    val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        when (kind(false)) {
            NavTransitionKind.NONE -> EnterTransition.None
            NavTransitionKind.TAB -> fadeIn(tween(160, delayMillis = 75, easing = ease))
            NavTransitionKind.SHORTS_MODAL -> scaleIn(modalSpring, 0.86f, TransformOrigin.Center) + fadeIn(tween(180, easing = ease))
            NavTransitionKind.PAGE -> slideInHorizontally(NavigationMotion.PageSlide) { it }
        }
    }

    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        when (kind(false)) {
            NavTransitionKind.NONE -> ExitTransition.None
            NavTransitionKind.TAB -> fadeOut(tween(75, easing = FastOutLinearInEasing))
            NavTransitionKind.SHORTS_MODAL -> scaleOut(modalSpring, 0.95f, TransformOrigin.Center)
            NavTransitionKind.PAGE -> slideOutHorizontally(NavigationMotion.PageSlide) { -(it * 0.25f).toInt() } + fadeOut(tween(240, easing = ease), targetAlpha = 0.72f)
        }
    }

    val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        when (kind(true)) {
            NavTransitionKind.NONE -> EnterTransition.None
            NavTransitionKind.TAB -> fadeIn(tween(160, delayMillis = 75, easing = ease))
            NavTransitionKind.SHORTS_MODAL -> scaleIn(modalSpring, 0.95f, TransformOrigin.Center)
            NavTransitionKind.PAGE -> slideInHorizontally(NavigationMotion.PageSlide) { -(it * 0.25f).toInt() } + fadeIn(tween(240, easing = ease), initialAlpha = 0.72f)
        }
    }

    val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        when (kind(true)) {
            NavTransitionKind.NONE -> ExitTransition.None
            NavTransitionKind.TAB -> fadeOut(tween(75, easing = FastOutLinearInEasing))
            NavTransitionKind.SHORTS_MODAL -> scaleOut(modalSpring, 0.86f, TransformOrigin.Center) + fadeOut(tween(180, easing = ease))
            NavTransitionKind.PAGE -> slideOutHorizontally(NavigationMotion.PageSlide) { it }
        }
    }

    val predictivePopEnter: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> EnterTransition = {
        when (kind(true)) {
            NavTransitionKind.NONE -> EnterTransition.None
            NavTransitionKind.TAB -> fadeIn(predSpec())
            NavTransitionKind.SHORTS_MODAL -> scaleIn(predSpec(), 0.95f, TransformOrigin.Center)
            NavTransitionKind.PAGE -> slideInHorizontally(predSpec()) { -(it * 0.25f).toInt() } + fadeIn(predSpec(), initialAlpha = 0.72f)
        }
    }

    val predictivePopExit: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> ExitTransition = {
        when (kind(true)) {
            NavTransitionKind.NONE -> ExitTransition.None
            NavTransitionKind.TAB -> fadeOut(predSpec())
            NavTransitionKind.SHORTS_MODAL -> scaleOut(predSpec(), 0.86f, TransformOrigin.Center) + fadeOut(predSpec())
            NavTransitionKind.PAGE -> slideOutHorizontally(predSpec()) { it }
        }
    }

    private fun <T> predSpec() = tween<T>(240, easing = LinearEasing)
}

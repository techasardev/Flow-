package io.github.aedev.flow.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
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

internal enum class NavTransitionKind { NONE, TAB, PAGE, SHORTS_MODAL }

private val INSTANT_ROUTES =
    setOf(
        MUSIC_PLAYER_ROUTE_PATTERN,
        LINKED_PLAYLIST_ROUTE_PATTERN,
        LINKED_VIDEOS_ROUTE_PATTERN,
        PLAYER_ROUTE_PATTERN,
        ON_REPEAT_SHUFFLE_ROUTE,
        WIDGET_PLAYLIST_ROUTE,
    )

private fun NavBackStackEntry.isModalShorts(): Boolean =
    destination.route?.startsWith("shorts") == true && flowTab() != FlowTab.Shorts

internal fun navTransitionKind(
    fromRoute: String?,
    fromTab: FlowTab?,
    toRoute: String?,
    toTab: FlowTab?,
    searchIsTab: Boolean,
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
            NavTransitionKind.TAB -> fadeIn(tween(150, delayMillis = 30, easing = ease))
            NavTransitionKind.SHORTS_MODAL -> scaleIn(tween(260, easing = ease), 0.65f, TransformOrigin.Center) + fadeIn(tween(200, easing = ease))
            NavTransitionKind.PAGE -> slideInHorizontally(tween(240, easing = ease)) { (it * 0.22f).toInt() } + fadeIn(tween(200, easing = ease))
        }
    }

    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        when (kind(false)) {
            NavTransitionKind.NONE -> ExitTransition.None
            NavTransitionKind.TAB -> fadeOut(tween(110, easing = ease))
            NavTransitionKind.SHORTS_MODAL -> scaleOut(tween(260, easing = ease), 0.96f, TransformOrigin.Center) + fadeOut(tween(260, easing = ease), targetAlpha = 0.85f)
            NavTransitionKind.PAGE -> slideOutHorizontally(tween(240, easing = ease)) { -(it * 0.10f).toInt() } + fadeOut(tween(180, easing = ease))
        }
    }

    val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        when (kind(true)) {
            NavTransitionKind.NONE -> EnterTransition.None
            NavTransitionKind.TAB -> fadeIn(tween(150, delayMillis = 30, easing = ease))
            NavTransitionKind.SHORTS_MODAL -> scaleIn(tween(260, easing = ease), 0.96f, TransformOrigin.Center) + fadeIn(tween(260, easing = ease), initialAlpha = 0.85f)
            NavTransitionKind.PAGE -> slideInHorizontally(tween(240, easing = ease)) { -(it * 0.10f).toInt() } + fadeIn(tween(200, easing = ease))
        }
    }

    val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        when (kind(true)) {
            NavTransitionKind.NONE -> ExitTransition.None
            NavTransitionKind.TAB -> fadeOut(tween(110, easing = ease))
            NavTransitionKind.SHORTS_MODAL -> scaleOut(tween(260, easing = ease), 0.65f, TransformOrigin.Center) + fadeOut(tween(200, easing = ease))
            NavTransitionKind.PAGE -> slideOutHorizontally(tween(240, easing = ease)) { (it * 0.22f).toInt() } + fadeOut(tween(180, easing = ease))
        }
    }

    val predictivePopEnter: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> EnterTransition = {
        when (kind(true)) {
            NavTransitionKind.NONE -> EnterTransition.None
            NavTransitionKind.TAB -> fadeIn(predSpec())
            NavTransitionKind.SHORTS_MODAL -> scaleIn(predSpec(), 0.96f, TransformOrigin.Center) + fadeIn(predSpec(), initialAlpha = 0.85f)
            NavTransitionKind.PAGE -> slideInHorizontally(predSpec()) { -(it * 0.10f).toInt() } + fadeIn(predSpec())
        }
    }

    val predictivePopExit: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> ExitTransition = {
        when (kind(true)) {
            NavTransitionKind.NONE -> ExitTransition.None
            NavTransitionKind.TAB -> fadeOut(predSpec())
            NavTransitionKind.SHORTS_MODAL -> scaleOut(predSpec(), 0.65f, TransformOrigin.Center) + fadeOut(predSpec())
            NavTransitionKind.PAGE -> slideOutHorizontally(predSpec()) { (it * 0.22f).toInt() } + fadeOut(predSpec())
        }
    }

    private fun <T> predSpec() = tween<T>(240, easing = LinearEasing)
}

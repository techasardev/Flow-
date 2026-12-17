package io.github.aedev.flow.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavBackStackEntry
import io.github.aedev.flow.ui.components.layout.navigation.FlowTab

/** How the screen changes between two back stack entries. */
internal enum class NavTransitionKind {
    NONE,
    TAB,
    PAGE,
}

private val INSTANT_ROUTES =
    setOf(
        MUSIC_PLAYER_ROUTE_PATTERN,
        LINKED_PLAYLIST_ROUTE_PATTERN,
        LINKED_VIDEOS_ROUTE_PATTERN,
        PLAYER_ROUTE_PATTERN,
        ON_REPEAT_SHUFFLE_ROUTE,
        WIDGET_PLAYLIST_ROUTE,
    )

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

/**
 * 120Hz/144Hz smooth spring + subtle depth scale-fade transitions across tabs and pages.
 */
internal class FlowNavTransitions(
    private val searchIsTab: () -> Boolean,
    private val reducedMotion: () -> Boolean = { false },
) {
    private fun pageSpring() = spring<IntOffset>(dampingRatio = 0.88f, stiffness = 420f)
    private fun fadeEnterSpec() = tween<Float>(210, easing = FastOutSlowInEasing)
    private fun fadeExitSpec() = tween<Float>(160, easing = FastOutSlowInEasing)
    private fun scaleSpec() = tween<Float>(240, easing = FastOutSlowInEasing)

    private var tabTapTargetId: String? = null

    fun markTabTap(entryId: String?) {
        tabTapTargetId = entryId
    }

    private fun AnimatedContentTransitionScope<NavBackStackEntry>.kind(): NavTransitionKind {
        val tapTarget = tabTapTargetId
        if (tapTarget != targetState.id) tabTapTargetId = null
        val kind =
            navTransitionKind(
                fromRoute = initialState.destination.route,
                fromTab = initialState.flowTab(),
                toRoute = targetState.destination.route,
                toTab = targetState.flowTab(),
                searchIsTab = searchIsTab(),
            )
        val tabSwitch = kind == NavTransitionKind.TAB || (kind == NavTransitionKind.PAGE && tapTarget == targetState.id)
        return when {
            tabSwitch && reducedMotion() -> NavTransitionKind.NONE
            tabSwitch -> NavTransitionKind.TAB
            else -> kind
        }
    }

    val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        when (kind()) {
            NavTransitionKind.NONE -> EnterTransition.None
            NavTransitionKind.TAB ->
                fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                    scaleIn(tween(200, easing = FastOutSlowInEasing), initialScale = 0.975f)
            NavTransitionKind.PAGE ->
                slideIntoContainer(SlideDirection.Start, pageSpring()) { it / 5 } +
                    fadeIn(fadeEnterSpec()) +
                    scaleIn(scaleSpec(), initialScale = 0.96f)
        }
    }

    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        when (kind()) {
            NavTransitionKind.NONE -> ExitTransition.None
            NavTransitionKind.TAB ->
                fadeOut(tween(150, easing = FastOutSlowInEasing)) +
                    scaleOut(tween(180, easing = FastOutSlowInEasing), targetScale = 0.985f)
            NavTransitionKind.PAGE ->
                slideOutOfContainer(SlideDirection.Start, pageSpring()) { it / 12 } +
                    fadeOut(fadeExitSpec()) +
                    scaleOut(scaleSpec(), targetScale = 0.96f)
        }
    }

    val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        when (kind()) {
            NavTransitionKind.NONE -> EnterTransition.None
            NavTransitionKind.TAB ->
                fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                    scaleIn(tween(200, easing = FastOutSlowInEasing), initialScale = 0.975f)
            NavTransitionKind.PAGE ->
                slideIntoContainer(SlideDirection.End, pageSpring()) { it / 12 } +
                    fadeIn(fadeEnterSpec()) +
                    scaleIn(scaleSpec(), initialScale = 0.96f)
        }
    }

    val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        when (kind()) {
            NavTransitionKind.NONE -> ExitTransition.None
            NavTransitionKind.TAB ->
                fadeOut(tween(150, easing = FastOutSlowInEasing)) +
                    scaleOut(tween(180, easing = FastOutSlowInEasing), targetScale = 0.985f)
            NavTransitionKind.PAGE ->
                slideOutOfContainer(SlideDirection.End, pageSpring()) { it / 5 } +
                    fadeOut(fadeExitSpec()) +
                    scaleOut(scaleSpec(), targetScale = 0.96f)
        }
    }

    val predictivePopEnter: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> EnterTransition = {
        when (kind()) {
            NavTransitionKind.NONE -> EnterTransition.None
            NavTransitionKind.TAB -> fadeIn(tween(PREDICTIVE_BACK_DURATION_MS, easing = LinearEasing))
            NavTransitionKind.PAGE ->
                slideIntoContainer(SlideDirection.End, predictiveBackSpec()) { it / 10 } +
                    fadeIn(predictiveBackSpec()) +
                    scaleIn(predictiveBackSpec(), initialScale = 0.96f)
        }
    }

    val predictivePopExit: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> ExitTransition = {
        when (kind()) {
            NavTransitionKind.NONE -> ExitTransition.None
            NavTransitionKind.TAB -> fadeOut(tween(PREDICTIVE_BACK_DURATION_MS, easing = LinearEasing))
            NavTransitionKind.PAGE ->
                slideOutOfContainer(SlideDirection.End, predictiveBackSpec()) { it / 4 } +
                    fadeOut(predictiveBackSpec()) +
                    scaleOut(predictiveBackSpec(), targetScale = 0.96f)
        }
    }

    private fun <T> predictiveBackSpec() = tween<T>(PREDICTIVE_BACK_DURATION_MS, easing = LinearEasing)
}

private const val PREDICTIVE_BACK_DURATION_MS = 300

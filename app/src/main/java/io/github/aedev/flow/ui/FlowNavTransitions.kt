package io.github.aedev.flow.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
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

internal enum class NavTransitionKind {
    NONE,
    TAB,
    PAGE,
    SHORTS_MODAL,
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
    private val smoothEase = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    private var tabTapTargetId: String? = null

    fun markTabTap(entryId: String?) {
        tabTapTargetId = entryId
    }

    private fun AnimatedContentTransitionScope<NavBackStackEntry>.kind(isPop: Boolean): NavTransitionKind {
        val openingModalShorts = !isPop && targetState.isModalShorts() && !initialState.isModalShorts()
        val closingModalShorts = isPop && initialState.isModalShorts() && !targetState.isModalShorts()
        if (openingModalShorts || closingModalShorts) return NavTransitionKind.SHORTS_MODAL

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
        when (kind(isPop = false)) {
            NavTransitionKind.NONE -> EnterTransition.None
            NavTransitionKind.TAB -> fadeIn(tween(130, delayMillis = 50, easing = smoothEase))
            NavTransitionKind.SHORTS_MODAL ->
                scaleIn(tween(240, easing = smoothEase), initialScale = 0.72f, transformOrigin = TransformOrigin.Center) +
                    fadeIn(tween(180, easing = smoothEase))
            NavTransitionKind.PAGE ->
                slideInHorizontally(tween(220, easing = smoothEase)) { (it * 0.14f).toInt() } +
                    fadeIn(tween(190, easing = smoothEase))
        }
    }

    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        when (kind(isPop = false)) {
            NavTransitionKind.NONE -> ExitTransition.None
            NavTransitionKind.TAB -> fadeOut(tween(50, easing = FastOutLinearInEasing))
            NavTransitionKind.SHORTS_MODAL ->
                scaleOut(tween(240, easing = smoothEase), targetScale = 0.96f, transformOrigin = TransformOrigin.Center) +
                    fadeOut(tween(180, easing = smoothEase))
            NavTransitionKind.PAGE ->
                slideOutHorizontally(tween(220, easing = smoothEase)) { -(it * 0.08f).toInt() } +
                    fadeOut(tween(140, easing = smoothEase))
        }
    }

    val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        when (kind(isPop = true)) {
            NavTransitionKind.NONE -> EnterTransition.None
            NavTransitionKind.TAB -> fadeIn(tween(130, delayMillis = 50, easing = smoothEase))
            NavTransitionKind.SHORTS_MODAL ->
                scaleIn(tween(240, easing = smoothEase), initialScale = 0.96f, transformOrigin = TransformOrigin.Center) +
                    fadeIn(tween(180, easing = smoothEase))
            NavTransitionKind.PAGE ->
                slideInHorizontally(tween(220, easing = smoothEase)) { -(it * 0.08f).toInt() } +
                    fadeIn(tween(190, easing = smoothEase))
        }
    }

    val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        when (kind(isPop = true)) {
            NavTransitionKind.NONE -> ExitTransition.None
            NavTransitionKind.TAB -> fadeOut(tween(50, easing = FastOutLinearInEasing))
            NavTransitionKind.SHORTS_MODAL ->
                scaleOut(tween(240, easing = smoothEase), targetScale = 0.72f, transformOrigin = TransformOrigin.Center) +
                    fadeOut(tween(180, easing = smoothEase))
            NavTransitionKind.PAGE ->
                slideOutHorizontally(tween(220, easing = smoothEase)) { (it * 0.14f).toInt() } +
                    fadeOut(tween(140, easing = smoothEase))
        }
    }

    val predictivePopEnter: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> EnterTransition = {
        when (kind(isPop = true)) {
            NavTransitionKind.NONE -> EnterTransition.None
            NavTransitionKind.TAB -> fadeIn(predictiveBackSpec())
            NavTransitionKind.SHORTS_MODAL ->
                scaleIn(predictiveBackSpec(), initialScale = 0.96f, transformOrigin = TransformOrigin.Center) +
                    fadeIn(predictiveBackSpec())
            NavTransitionKind.PAGE ->
                slideInHorizontally(predictiveBackSpec()) { -(it * 0.08f).toInt() } +
                    fadeIn(predictiveBackSpec())
        }
    }

    val predictivePopExit: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> ExitTransition = {
        when (kind(isPop = true)) {
            NavTransitionKind.NONE -> ExitTransition.None
            NavTransitionKind.TAB -> fadeOut(predictiveBackSpec())
            NavTransitionKind.SHORTS_MODAL ->
                scaleOut(predictiveBackSpec(), targetScale = 0.72f, transformOrigin = TransformOrigin.Center) +
                    fadeOut(predictiveBackSpec())
            NavTransitionKind.PAGE ->
                slideOutHorizontally(predictiveBackSpec()) { (it * 0.14f).toInt() } +
                    fadeOut(predictiveBackSpec())
        }
    }

    private fun <T> predictiveBackSpec() = tween<T>(PREDICTIVE_BACK_DURATION_MS, easing = LinearEasing)
}

private const val PREDICTIVE_BACK_DURATION_MS = 240

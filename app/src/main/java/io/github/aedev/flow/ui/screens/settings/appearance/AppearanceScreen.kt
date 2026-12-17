package io.github.aedev.flow.ui.screens.settings.appearance

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AppShortcut
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.EdgesensorHigh
import androidx.compose.material.icons.outlined.FiberNew
import androidx.compose.material.icons.outlined.Gradient
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.TextRotationNone
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.aedev.flow.R
import io.github.aedev.flow.data.local.AppFontSelection
import io.github.aedev.flow.data.local.HomeFeedColumns
import io.github.aedev.flow.data.local.HomeViewMode
import io.github.aedev.flow.data.local.LoadingAnimation
import io.github.aedev.flow.data.local.ThumbnailSize
import io.github.aedev.flow.data.local.VideoCardStyle
import io.github.aedev.flow.platform.AppUiMode
import io.github.aedev.flow.ui.components.settings.SettingsDestination
import io.github.aedev.flow.ui.components.settings.SettingsPage
import io.github.aedev.flow.ui.components.settings.SettingsTarget
import io.github.aedev.flow.ui.components.settings.choice
import io.github.aedev.flow.ui.components.settings.nav
import io.github.aedev.flow.ui.components.settings.switch
import io.github.aedev.flow.ui.components.settings.toggleGroup
import io.github.aedev.flow.ui.components.shared.FlowChoice
import io.github.aedev.flow.ui.components.shared.FlowChoiceDialog
import io.github.aedev.flow.ui.components.shared.FlowToggleOption
import io.github.aedev.flow.ui.screens.settings.index.AppearanceIndex
import io.github.aedev.flow.ui.screens.settings.index.DestinationIndex
import io.github.aedev.flow.ui.screens.settings.index.NewSettingsPolicy
import io.github.aedev.flow.ui.theme.AppFont
import io.github.aedev.flow.ui.theme.GridItemSize
import io.github.aedev.flow.ui.theme.ThemeCatalog
import io.github.aedev.flow.ui.theme.ThemeMode
import io.github.aedev.flow.ui.utils.backdropBlurSupported
import kotlinx.coroutines.launch

/** Everything about how Flow looks: theme, icon, layout, and the sub-pages for finer control. */
@Composable
internal fun AppearanceScreen(
    onBack: (() -> Unit)?,
    highlight: String?,
    onNavigate: (SettingsTarget) -> Unit,
    viewModel: AppearanceViewModel = hiltViewModel(),
) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val haptics by viewModel.haptics.collectAsStateWithLifecycle()
    val themeVariant by viewModel.themeVariant.collectAsStateWithLifecycle()
    val customThemeName by viewModel.customThemeName.collectAsStateWithLifecycle()
    val interfaceMode by viewModel.interfaceMode.collectAsStateWithLifecycle()
    val font by viewModel.font.collectAsStateWithLifecycle()
    val homeViewMode by viewModel.homeViewMode.collectAsStateWithLifecycle()
    val homeColumns by viewModel.homeColumns.collectAsStateWithLifecycle()
    val gridItemSize by viewModel.gridItemSize.collectAsStateWithLifecycle()
    val libraryPreviews by viewModel.libraryPreviews.collectAsStateWithLifecycle()
    val separatePlaylists by viewModel.separatePlaylists.collectAsStateWithLifecycle()
    val playlistCards by viewModel.playlistCards.collectAsStateWithLifecycle()
    val appLogo by viewModel.appLogo.collectAsStateWithLifecycle()
    val topBarProfile by viewModel.topBarProfile.collectAsStateWithLifecycle()
    val topBarHideOnScroll by viewModel.topBarHideOnScroll.collectAsStateWithLifecycle()
    val videoCardStyle by viewModel.videoCardStyle.collectAsStateWithLifecycle()
    val thumbnailSize by viewModel.thumbnailSize.collectAsStateWithLifecycle()
    val groupBadges by viewModel.groupBadges.collectAsStateWithLifecycle()
    val cardLikeButtons by viewModel.cardLikeButtons.collectAsStateWithLifecycle()
    val cardMarkWatched by viewModel.cardMarkWatched.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showIconDialog by rememberSaveable { mutableStateOf(false) }
    var showInterfaceDialog by rememberSaveable { mutableStateOf(false) }
    var showNewSettingsDialog by rememberSaveable { mutableStateOf(false) }
    var showLoadingAnimationDialog by rememberSaveable { mutableStateOf(false) }
    val highlightNewSettings by viewModel.newSettingsHighlight.collectAsStateWithLifecycle()

    val themeSummary =
        if (themeMode == ThemeMode.SYSTEM) {
            stringResource(R.string.theme_name_system_default)
        } else {
            stringResource(
                R.string.settings_value_pair,
                customThemeName.takeIf { themeMode == ThemeMode.CUSTOM } ?: stringResource(ThemeCatalog.nameRes(themeMode)),
                stringResource(themeVariantLabel(themeVariant)),
            )
        }
    val fontSummary = fontLabel(font)
    val interfaceSummary = stringResource(interfaceModeLabel(interfaceMode))
    val viewModeOptions =
        listOf(
            FlowToggleOption(HomeViewMode.GRID, stringResource(R.string.content_settings_layout_grid), Icons.Outlined.GridView),
            FlowToggleOption(
                HomeViewMode.LIST,
                stringResource(R.string.content_settings_layout_list),
                Icons.AutoMirrored.Outlined.ViewList,
            ),
        )
    val columnOptions =
        HomeFeedColumns.entries.map { columns ->
            FlowToggleOption(
                columns,
                columns.fixedCount?.toString() ?: stringResource(R.string.content_settings_home_columns_auto),
            )
        }
    val cardStyleOptions =
        listOf(
            FlowToggleOption(VideoCardStyle.ROUNDED, stringResource(R.string.settings_video_card_style_rounded)),
            FlowToggleOption(VideoCardStyle.FULL_WIDTH, stringResource(R.string.settings_video_card_style_full_width)),
        )
    val thumbnailSizeOptions =
        listOf(
            FlowToggleOption(ThumbnailSize.DEFAULT, stringResource(R.string.settings_thumbnail_size_default)),
            FlowToggleOption(ThumbnailSize.SMALL, stringResource(R.string.settings_thumbnail_size_small)),
        )
    val artworkOptions =
        listOf(
            FlowToggleOption(GridItemSize.BIG, stringResource(R.string.content_settings_grid_big_title)),
            FlowToggleOption(GridItemSize.SMALL, stringResource(R.string.content_settings_grid_small_title)),
        )

    SettingsPage(
        title = stringResource(R.string.appearance_title),
        onBack = onBack,
        highlight = highlight,
        snackbarHostState = snackbarHostState,
    ) {
        group(key = "appearance.style", header = R.string.settings_section_style) {
            nav(
                DestinationIndex.entry(SettingsDestination.THEME),
                value = themeSummary,
                icon = Icons.Outlined.Palette,
                onClick = { onNavigate(SettingsTarget(SettingsDestination.THEME)) },
            )
            

            switch(AppearanceIndex.haptics, haptics, viewModel::setHaptics, icon = Icons.Outlined.Vibration)

        }
        group(key = "appearance.layout", header = R.string.settings_section_layout) {
            toggleGroup(AppearanceIndex.homeViewMode, viewModeOptions, homeViewMode, viewModel::setHomeViewMode)
            if (homeViewMode == HomeViewMode.GRID) {
                toggleGroup(AppearanceIndex.homeColumns, columnOptions, homeColumns, viewModel::setHomeColumns)
            }
            switch(AppearanceIndex.libraryPreviews, libraryPreviews, viewModel::setLibraryPreviews)
            switch(AppearanceIndex.separatePlaylists, separatePlaylists, viewModel::setSeparatePlaylists)
            switch(AppearanceIndex.playlistCards, playlistCards, viewModel::setPlaylistCards)
            switch(AppearanceIndex.appLogo, appLogo, viewModel::setAppLogo)
            switch(AppearanceIndex.topBarProfile, topBarProfile, viewModel::setTopBarProfile)
            switch(
                AppearanceIndex.settingsInProfileMenu,
                viewModel.settingsInProfileMenu,
                viewModel::setSettingsInProfileMenu,
                enabled = topBarProfile,
            )
            switch(AppearanceIndex.topBarNotifications, viewModel.topBarNotifications, viewModel::setTopBarNotifications)
            switch(AppearanceIndex.topBarHideOnScroll, topBarHideOnScroll, viewModel::setTopBarHideOnScroll)
            toggleGroup(AppearanceIndex.videoCardStyle, cardStyleOptions, videoCardStyle, viewModel::setVideoCardStyle)
            switch(AppearanceIndex.groupBadges, groupBadges, viewModel::setGroupBadges)
        }
        group(key = "appearance.cards", header = R.string.settings_section_video_cards) {
            switch(AppearanceIndex.cardLikeButtons, cardLikeButtons, viewModel::setCardLikeButtons)
            switch(AppearanceIndex.cardWatchProgress, viewModel.cardWatchProgress, viewModel::setCardWatchProgress)
            switch(AppearanceIndex.cardMarkWatched, cardMarkWatched, viewModel::setCardMarkWatched)
            toggleGroup(AppearanceIndex.thumbnailSize, thumbnailSizeOptions, thumbnailSize, viewModel::setThumbnailSize)
        }
        group(key = "appearance.more", header = R.string.settings_section_more) {
            listOf(
                SettingsDestination.NAVIGATION_BAR,
                SettingsDestination.DATE_TIME,
                SettingsDestination.PLAYER_APPEARANCE,
            ).forEach { destination ->
                nav(DestinationIndex.entry(destination), onClick = { onNavigate(SettingsTarget(destination)) })
            }
        }
    }





}

@Composable
private fun newSettingsWindowLabel(hours: Int): String =
    if (hours % HOURS_PER_DAY == 0) {
        val days = hours / HOURS_PER_DAY
        pluralStringResource(R.plurals.settings_highlight_new_days, days, days)
    } else {
        pluralStringResource(R.plurals.settings_highlight_new_hours, hours, hours)
    }

private const val HOURS_PER_DAY = 24

private fun loadingAnimationLabel(animation: LoadingAnimation): Int =
    when (animation) {
        LoadingAnimation.PULSE -> R.string.loading_animation_pulse
        LoadingAnimation.SUBTLE_PULSE -> R.string.loading_animation_subtle_pulse
        LoadingAnimation.SHIMMER -> R.string.loading_animation_shimmer
    }

private fun interfaceModeLabel(mode: AppUiMode): Int =
    when (mode) {
        AppUiMode.AUTOMATIC -> R.string.interface_mode_automatic
        AppUiMode.MOBILE -> R.string.interface_mode_mobile
        AppUiMode.TV -> R.string.interface_mode_tv
    }

private fun interfaceModeSummary(mode: AppUiMode): Int =
    when (mode) {
        AppUiMode.AUTOMATIC -> R.string.interface_mode_automatic_summary
        AppUiMode.MOBILE -> R.string.interface_mode_mobile_summary
        AppUiMode.TV -> R.string.interface_mode_tv_summary
    }

@Composable
private fun fontLabel(font: AppFontSelection): String =
    when (font.font) {
        AppFont.SYSTEM -> stringResource(R.string.font_system_default)
        AppFont.CONDENSED -> stringResource(R.string.font_condensed)
        AppFont.SERIF -> stringResource(R.string.font_serif)
        AppFont.CUSTOM -> font.customName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.font_custom)
    }

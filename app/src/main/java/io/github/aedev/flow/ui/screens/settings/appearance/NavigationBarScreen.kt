package io.github.aedev.flow.ui.screens.settings.appearance

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WebAsset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.aedev.flow.R
import io.github.aedev.flow.data.local.NavBarLabels
import io.github.aedev.flow.ui.components.settings.SettingsPage
import io.github.aedev.flow.ui.components.settings.switch
import io.github.aedev.flow.ui.components.settings.toggleGroup
import io.github.aedev.flow.ui.components.shared.FlowToggleOption
import io.github.aedev.flow.ui.screens.settings.index.NavigationBarIndex

@Composable
internal fun NavigationBarScreen(
    onBack: (() -> Unit)?,
    highlight: String?,
    viewModel: AppearanceViewModel = hiltViewModel(),
) {
    val labels by viewModel.navLabels.collectAsStateWithLifecycle()
    val innerPagesShowBar by viewModel.innerPagesShowNavBar.collectAsStateWithLifecycle()

    val labelOptions =
        listOf(
            FlowToggleOption(NavBarLabels.ALWAYS, stringResource(R.string.settings_nav_labels_always)),
            FlowToggleOption(NavBarLabels.SELECTED, stringResource(R.string.settings_nav_labels_selected)),
            FlowToggleOption(NavBarLabels.NEVER, stringResource(R.string.settings_nav_labels_never)),
        )

    SettingsPage(
        title = stringResource(R.string.settings_navigation_bar_title),
        onBack = onBack,
        highlight = highlight,
    ) {
        group(key = "navigation_bar.style", header = R.string.settings_section_style) {
            toggleGroup(NavigationBarIndex.labels, labelOptions, labels, viewModel::setNavLabels)
            switch(
                NavigationBarIndex.showOnOtherPages,
                innerPagesShowBar,
                viewModel::setInnerPagesShowNavBar,
                icon = Icons.Outlined.WebAsset,
            )
        }
    }
}

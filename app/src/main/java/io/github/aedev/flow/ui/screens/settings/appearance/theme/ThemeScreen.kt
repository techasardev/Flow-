package io.github.aedev.flow.ui.screens.settings.appearance.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.aedev.flow.R
import io.github.aedev.flow.ui.components.settings.SettingsPage
import io.github.aedev.flow.ui.components.settings.SettingsTarget
import io.github.aedev.flow.ui.screens.settings.index.ThemeIndex
import io.github.aedev.flow.ui.theme.ThemeCatalogEntry
import io.github.aedev.flow.ui.theme.ThemeMode
import io.github.aedev.flow.ui.theme.ThemeVariant

@Composable
internal fun ThemeScreen(
    onBack: (() -> Unit)?,
    highlight: String?,
    onNavigate: (SettingsTarget) -> Unit,
    viewModel: ThemeViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val swatches by viewModel.swatches.collectAsStateWithLifecycle()
    val paletteItems =
        paletteCards(
            palettes = viewModel.palettes,
            swatches = swatches[ThemeVariant.AMOLED].orEmpty(),
            selected = settings.mode,
            onSelect = { mode ->
                viewModel.setVariant(ThemeVariant.AMOLED)
                viewModel.setTheme(mode)
            },
        )

    SettingsPage(
        title = stringResource(R.string.settings_item_theme),
        onBack = onBack,
        highlight = highlight,
    ) {
        header(key = ThemeIndex.palettes.key, text = R.string.settings_theme_palettes)
        item("theme.palettes.grid") { ThemeCardGrid(paletteItems) }
    }
}

@Composable
private fun paletteCards(
    palettes: List<ThemeCatalogEntry>,
    swatches: Map<String, ThemeSwatch>,
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
): List<ThemeCardItem> =
    palettes.map { entry ->
        ThemeCardItem(
            key = swatchKey(entry.mode),
            name = stringResource(entry.nameRes),
            description = stringResource(entry.descriptionRes),
            swatch = swatches[swatchKey(entry.mode)],
            selected = entry.mode == selected,
            onClick = { onSelect(entry.mode) },
        )
    }

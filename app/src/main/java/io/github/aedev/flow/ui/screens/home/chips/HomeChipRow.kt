package io.github.aedev.flow.ui.screens.home.chips

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.aedev.flow.R

private val ChipRowHeight = 44.dp
private val ChipRowPadding = 12.dp
private val ChipSpacing = 20.dp

@Composable
internal fun HomeChipRow(
    state: HomeChipsState,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        LazyRow(
            modifier = Modifier.fillMaxWidth().height(ChipRowHeight),
            contentPadding = PaddingValues(horizontal = ChipRowPadding),
            horizontalArrangement = Arrangement.spacedBy(ChipSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(state.chips, key = { it.key }) { chip ->
                val label = chip.label()
                val selected = chip.key == state.selected
                val description = stringResource(R.string.home_chip_description, label)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier =
                        Modifier
                            .height(ChipRowHeight)
                            .clickable { onSelect(chip.key) }
                            .semantics { contentDescription = description },
                ) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            fontSize = 15.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Box(
                        modifier =
                            Modifier
                                .width(40.dp)
                                .height(2.5.dp)
                                .background(if (selected) Color(0xFFFF0033) else Color.Transparent),
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = Color.White.copy(alpha = 0.10f))
    }
}

@StringRes
private fun themeLabel(category: String): Int? =
    when (category) {
        "music" -> R.string.category_music
        "gaming" -> R.string.category_gaming
        "sports" -> R.string.category_sports
        "education" -> R.string.category_education
        "news" -> R.string.category_news
        "science" -> R.string.home_theme_science
        "comedy" -> R.string.home_theme_comedy
        "film" -> R.string.home_theme_film
        "autos" -> R.string.home_theme_autos
        "pets" -> R.string.home_theme_pets
        "travel" -> R.string.home_theme_travel
        "howto" -> R.string.home_theme_howto
        "nonprofits" -> R.string.home_theme_nonprofits
        else -> null
    }

@Composable
private fun HomeChip.label(): String =
    when (this) {
        HomeChip.All -> stringResource(R.string.home_chip_all)
        is HomeChip.Interest -> interest.category?.let(::themeLabel)?.let { stringResource(it) } ?: interest.label
        HomeChip.NewToYou -> stringResource(R.string.home_chip_new_to_you)
        HomeChip.RecentlyUploaded -> stringResource(R.string.home_chip_recently_uploaded)
        HomeChip.Mixes -> stringResource(R.string.home_chip_mixes)
        HomeChip.Live -> stringResource(R.string.home_chip_live)
        HomeChip.Watched -> stringResource(R.string.home_chip_watched)
    }

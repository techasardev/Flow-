package io.github.aedev.flow.util

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import io.github.aedev.flow.R

data class LauncherIcon(
    val suffix: String,
    @StringRes val nameRes: Int,
    @DrawableRes val iconRes: Int,
)

object AppIcons {
    const val NAMESPACE = "io.github.aedev.flow"
    const val DEFAULT_SUFFIX = ".IconFlowRed"

    val ALL: List<LauncherIcon> =
        listOf(
            LauncherIcon(".IconFlowRed", R.string.icon_name_flow_red, R.mipmap.ic_launcher),
        )

    val ALL_SUFFIXES: List<String> = ALL.map { it.suffix }

    fun icon(suffix: String): LauncherIcon = ALL.first()
}

package io.github.aedev.flow.platform

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.aedev.flow.data.local.PlayerPreferences
import io.github.aedev.flow.util.AppIcons
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppIconController
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val playerPreferences: PlayerPreferences,
    ) {
        val selected: Flow<String?> = playerPreferences.selectedAppIcon

        suspend fun activeSuffix(): String = AppIcons.DEFAULT_SUFFIX

        suspend fun apply(suffix: String) {}

        suspend fun repair() {}
    }

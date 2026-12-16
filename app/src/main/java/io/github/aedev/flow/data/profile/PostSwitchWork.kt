package io.github.aedev.flow.data.profile

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class PostSwitchWork @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun run() {}
    fun runIfSwitched() {}
}

package io.github.aedev.flow.applock

import android.app.Activity
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

const val DEFAULT_APP_LOCK_DELAY_MINUTES = 0

data class AppLockSettings(
    val enabled: Boolean = false,
    val delayMinutes: Int = DEFAULT_APP_LOCK_DELAY_MINUTES,
    val hideInRecents: Boolean = false,
)

@Singleton
class AppLock @Inject constructor() {
    val locked: StateFlow<Boolean> = MutableStateFlow(false)
    fun lockNow() {}
    fun unlock() {}
    fun onForeground() {}
    fun onBackground() {}
    suspend fun awaitUnlocked() {}
    fun onPictureInPictureChanged(inPip: Boolean) {}
}

fun Activity.hideFromRecentsWhenAsked(appLock: AppLock) {}

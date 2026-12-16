package io.github.aedev.flow.ui

import android.net.Uri
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import io.github.aedev.flow.R
import io.github.aedev.flow.data.music.model.toMusicTrack
import io.github.aedev.flow.player.GlobalPlayerState
import io.github.aedev.flow.ui.screens.music.sharedMusicPlayerViewModel
import io.github.aedev.flow.ui.screens.player.VideoPlayerViewModel

internal fun widgetPlaylistRoute(
    playlistId: String,
    shuffle: Boolean,
    startVideoId: String? = null,
) {}

internal fun NavGraphBuilder.widgetPlaybackRoutes(
    navController: NavHostController,
    defaultStartRoute: String,
    playerViewModel: VideoPlayerViewModel,
    onMusicStarted: () -> Unit,
) {}

internal fun NavHostController.popTransientRouteOrNavigateStart(defaultStartRoute: String) {}

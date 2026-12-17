// app/src/main/kotlin/app/openframe/navigation/OpenFrameNavHost.kt
package app.openframe.navigation
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import app.openframe.R
import app.openframe.core.designsystem.icon.OpenFrameIcons
import app.openframe.feature.folders.folderScreen
import app.openframe.feature.folders.foldersScreen
import app.openframe.feature.folders.navigateToFolder
import app.openframe.feature.home.HomeRoute
import app.openframe.feature.home.homeScreen
import app.openframe.feature.player.navigateToPlayer
import app.openframe.feature.player.playerScreen
import app.openframe.feature.playlists.navigateToPlaylist
import app.openframe.feature.playlists.playlistScreen
import app.openframe.feature.playlists.playlistsScreen
import app.openframe.feature.settings.settingsScreen
import app.openframe.layout.ComingSoonPane
import app.openframe.layout.OpenFrameScaffold
import app.openframe.layout.SearchRoute
private const val TransitionMillis = 200
@Composable
internal fun OpenFrameNavHost() {
    val navController = rememberNavController()
    OpenFrameScaffold(navController = navController) { contentPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.fillMaxSize(),
            enterTransition = { fadeIn(tween(TransitionMillis)) },
            exitTransition = { fadeOut(tween(TransitionMillis)) },
            popEnterTransition = { fadeIn(tween(TransitionMillis)) },
            popExitTransition = { fadeOut(tween(TransitionMillis)) },
        ) {
            homeScreen(
                contentPadding = contentPadding,
                onVideoClick = { navController.navigateToPlayer(it) },
            )
            foldersScreen(
                contentPadding = contentPadding,
                onFolderClick = { id, name -> navController.navigateToFolder(id, name) },
            )
            folderScreen(
                contentPadding = contentPadding,
                onVideoClick = { navController.navigateToPlayer(it) },
            )
            playlistsScreen(
                contentPadding = contentPadding,
                onPlaylistClick = { id, name -> navController.navigateToPlaylist(id, name) },
            )
            playlistScreen(
                contentPadding = contentPadding,
                onVideoClick = { navController.navigateToPlayer(it) },
            )
            settingsScreen(contentPadding = contentPadding)
            composable<SearchRoute> {
                ComingSoonPane(
                    name = stringResource(R.string.action_search),
                    icon = OpenFrameIcons.Search,
                    contentPadding = contentPadding,
                )
            }
            playerScreen(onBack = { navController.popBackStack() })
        }
    }
}
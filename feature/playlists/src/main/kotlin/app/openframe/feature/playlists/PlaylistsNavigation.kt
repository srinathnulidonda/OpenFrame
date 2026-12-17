// feature/playlists/src/main/kotlin/app/openframe/feature/playlists/PlaylistsNavigation.kt
package app.openframe.feature.playlists
import androidx.compose.foundation.layout.PaddingValues
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
@Serializable
data object PlaylistsRoute
@Serializable
data class PlaylistRoute(val playlistId: Long, val name: String)
fun NavController.navigateToPlaylist(playlistId: Long, name: String) {
    navigate(PlaylistRoute(playlistId, name)) { launchSingleTop = true }
}
fun NavGraphBuilder.playlistsScreen(
    contentPadding: PaddingValues,
    onPlaylistClick: (playlistId: Long, name: String) -> Unit,
) {
    composable<PlaylistsRoute> {
        PlaylistsEntry(contentPadding = contentPadding, onPlaylistClick = onPlaylistClick)
    }
}
fun NavGraphBuilder.playlistScreen(
    contentPadding: PaddingValues,
    onVideoClick: (Long) -> Unit,
) {
    composable<PlaylistRoute> {
        PlaylistDetailEntry(contentPadding = contentPadding, onVideoClick = onVideoClick)
    }
}
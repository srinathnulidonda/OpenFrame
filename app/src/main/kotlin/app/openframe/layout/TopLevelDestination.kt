// app/src/main/kotlin/app/openframe/layout/TopLevelDestination.kt
package app.openframe.layout
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import app.openframe.R
import app.openframe.core.designsystem.icon.OpenFrameIcons
import app.openframe.feature.folders.FoldersRoute
import app.openframe.feature.home.HomeRoute
import app.openframe.feature.playlists.PlaylistsRoute
import kotlinx.serialization.Serializable
@Serializable
internal data object SearchRoute
internal enum class TopLevelDestination(
    val route: Any,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    Videos(HomeRoute, R.string.nav_videos, OpenFrameIcons.Videos),
    Folders(FoldersRoute, R.string.nav_folders, OpenFrameIcons.Folders),
    Playlists(PlaylistsRoute, R.string.nav_playlists, OpenFrameIcons.Playlists),
}
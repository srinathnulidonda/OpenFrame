// feature/folders/src/main/kotlin/app/openframe/feature/folders/FoldersNavigation.kt
package app.openframe.feature.folders
import androidx.compose.foundation.layout.PaddingValues
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
@Serializable
data object FoldersRoute
@Serializable
data class FolderRoute(val folderId: Long, val name: String)
fun NavController.navigateToFolder(folderId: Long, name: String) {
    navigate(FolderRoute(folderId, name)) { launchSingleTop = true }
}
fun NavGraphBuilder.foldersScreen(
    contentPadding: PaddingValues,
    onFolderClick: (folderId: Long, name: String) -> Unit,
) {
    composable<FoldersRoute> {
        FoldersEntry(contentPadding = contentPadding, onFolderClick = onFolderClick)
    }
}
fun NavGraphBuilder.folderScreen(
    contentPadding: PaddingValues,
    onVideoClick: (Long) -> Unit,
) {
    composable<FolderRoute> {
        FolderDetailEntry(contentPadding = contentPadding, onVideoClick = onVideoClick)
    }
}
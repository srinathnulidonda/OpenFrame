// feature/folders/src/main/kotlin/app/openframe/feature/folders/FoldersScreen.kt
package app.openframe.feature.folders
import android.text.format.Formatter
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.openframe.core.designsystem.component.OpenFrameListItem
import app.openframe.core.designsystem.icon.OpenFrameIcons
import app.openframe.core.designsystem.theme.OpenFrameTheme
import app.openframe.core.ui.LoadingPane
import app.openframe.core.ui.MediaPermissionPane
import app.openframe.core.ui.StatusPane
import app.openframe.core.ui.rememberMediaPermissionState
import app.openframe.core.ui.withTopSpacing
import app.openframe.core.ui.R as UiR
@Composable
internal fun FoldersEntry(
    contentPadding: PaddingValues,
    onFolderClick: (Long, String) -> Unit,
) {
    val permission = rememberMediaPermissionState()
    if (permission.granted) {
        FoldersLoaded(contentPadding = contentPadding, onFolderClick = onFolderClick)
    } else {
        MediaPermissionPane(permission, Modifier.fillMaxSize().padding(contentPadding))
    }
}
@Composable
private fun FoldersLoaded(
    contentPadding: PaddingValues,
    onFolderClick: (Long, String) -> Unit,
    viewModel: FoldersViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    FoldersScreen(
        state = state,
        contentPadding = contentPadding,
        onFolderClick = onFolderClick,
        onRetry = viewModel::onRetry,
    )
}
@Composable
internal fun FoldersScreen(
    state: FoldersUiState,
    contentPadding: PaddingValues,
    onFolderClick: (Long, String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenFrameTheme.colors
    val paneModifier = modifier.fillMaxSize().padding(contentPadding)
    when (state) {
        FoldersUiState.Loading -> LoadingPane(paneModifier)
        FoldersUiState.Empty -> StatusPane(
            icon = OpenFrameIcons.Folders,
            iconTint = colors.textSecondary,
            title = stringResource(R.string.folders_empty_title),
            message = stringResource(R.string.folders_empty_message),
            modifier = paneModifier,
        )
        FoldersUiState.LoadFailed -> StatusPane(
            icon = OpenFrameIcons.Folders,
            iconTint = colors.error,
            title = stringResource(R.string.folders_load_failed_title),
            message = stringResource(R.string.folders_load_failed_message),
            modifier = paneModifier,
            actionLabel = stringResource(UiR.string.action_retry),
            onAction = onRetry,
        )
        is FoldersUiState.Content -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = contentPadding.withTopSpacing(),
        ) {
            items(state.folders, key = { it.id }, contentType = { "folder" }) { folder ->
                FolderItem(folder = folder, onClick = onFolderClick)
            }
        }
    }
}
@Composable
private fun FolderItem(
    folder: VideoFolder,
    onClick: (Long, String) -> Unit,
) {
    val context = LocalContext.current
    val unnamed = stringResource(R.string.folders_unnamed)
    val name = folder.name.ifBlank { unnamed }
    val countText = pluralStringResource(R.plurals.folders_video_count, folder.videoCount, folder.videoCount)
    val sizeText = remember(folder.totalSizeBytes) { Formatter.formatShortFileSize(context, folder.totalSizeBytes) }
    OpenFrameListItem(
        title = name,
        subtitle = stringResource(UiR.string.meta_join, countText, sizeText),
        leadingIcon = OpenFrameIcons.Folders,
        onClick = { onClick(folder.id, name) },
        trailing = {
            Icon(
                imageVector = OpenFrameIcons.ChevronRight,
                contentDescription = null,
                tint = OpenFrameTheme.colors.textSecondary,
                modifier = Modifier.padding(end = 12.dp).size(24.dp),
            )
        },
    )
}
// feature/folders/src/main/kotlin/app/openframe/feature/folders/FolderDetailScreen.kt
package app.openframe.feature.folders
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.openframe.core.designsystem.icon.OpenFrameIcons
import app.openframe.core.designsystem.theme.OpenFrameTheme
import app.openframe.core.ui.LoadingPane
import app.openframe.core.ui.StatusPane
import app.openframe.core.ui.VideoRow
import app.openframe.core.ui.withTopSpacing
import app.openframe.core.ui.R as UiR
@Composable
internal fun FolderDetailEntry(
    contentPadding: PaddingValues,
    onVideoClick: (Long) -> Unit,
    viewModel: FolderDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    FolderDetailScreen(
        state = state,
        contentPadding = contentPadding,
        onVideoClick = onVideoClick,
        onRetry = viewModel::onRetry,
    )
}
@Composable
internal fun FolderDetailScreen(
    state: FolderDetailUiState,
    contentPadding: PaddingValues,
    onVideoClick: (Long) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenFrameTheme.colors
    val paneModifier = modifier.fillMaxSize().padding(contentPadding)
    when (state) {
        FolderDetailUiState.Loading -> LoadingPane(paneModifier)
        FolderDetailUiState.Empty -> StatusPane(
            icon = OpenFrameIcons.Folders,
            iconTint = colors.textSecondary,
            title = stringResource(R.string.folder_empty_title),
            message = stringResource(R.string.folder_empty_message),
            modifier = paneModifier,
        )
        FolderDetailUiState.LoadFailed -> StatusPane(
            icon = OpenFrameIcons.Folders,
            iconTint = colors.error,
            title = stringResource(R.string.folders_load_failed_title),
            message = stringResource(R.string.folders_load_failed_message),
            modifier = paneModifier,
            actionLabel = stringResource(UiR.string.action_retry),
            onAction = onRetry,
        )
        is FolderDetailUiState.Content -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = contentPadding.withTopSpacing(),
        ) {
            items(state.videos, key = { it.id }, contentType = { "row" }) { video ->
                VideoRow(video = video, onClick = { onVideoClick(video.id) })
            }
        }
    }
}
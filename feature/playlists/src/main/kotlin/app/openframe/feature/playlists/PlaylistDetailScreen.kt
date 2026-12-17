// feature/playlists/src/main/kotlin/app/openframe/feature/playlists/PlaylistDetailScreen.kt
package app.openframe.feature.playlists
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.openframe.core.designsystem.component.OpenFrameIconButton
import app.openframe.core.designsystem.component.OpenFrameListItem
import app.openframe.core.designsystem.icon.OpenFrameIcons
import app.openframe.core.designsystem.theme.OpenFrameTheme
import app.openframe.core.ui.LoadingPane
import app.openframe.core.ui.StatusPane
import app.openframe.core.ui.VideoRow
import app.openframe.core.ui.withTopSpacing
@Composable
internal fun PlaylistDetailEntry(
    contentPadding: PaddingValues,
    onVideoClick: (Long) -> Unit,
    viewModel: PlaylistDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PlaylistDetailScreen(
        state = state,
        contentPadding = contentPadding,
        onVideoClick = onVideoClick,
        onVideosSelected = viewModel::onVideosSelected,
        onRemoveVideo = viewModel::onRemoveVideo,
    )
}
@Composable
internal fun PlaylistDetailScreen(
    state: PlaylistDetailUiState,
    contentPadding: PaddingValues,
    onVideoClick: (Long) -> Unit,
    onVideosSelected: (Set<Long>) -> Unit,
    onRemoveVideo: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenFrameTheme.colors
    val paneModifier = modifier.fillMaxSize().padding(contentPadding)
    when (state) {
        PlaylistDetailUiState.Loading -> LoadingPane(paneModifier)
        PlaylistDetailUiState.NotFound -> StatusPane(
            icon = OpenFrameIcons.Playlists,
            iconTint = colors.error,
            title = stringResource(R.string.playlists_not_found_title),
            message = stringResource(R.string.playlists_not_found_message),
            modifier = paneModifier,
        )
        is PlaylistDetailUiState.Content -> {
            var picking by rememberSaveable { mutableStateOf(false) }
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = contentPadding.withTopSpacing(),
            ) {
                item(key = "add", contentType = "add") {
                    OpenFrameListItem(
                        title = stringResource(R.string.playlists_add_videos),
                        leadingIcon = OpenFrameIcons.Add,
                        onClick = { picking = true },
                    )
                }
                if (state.videos.isEmpty()) {
                    item(key = "empty", contentType = "empty") {
                        Text(
                            text = stringResource(R.string.playlists_detail_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        )
                    }
                }
                items(state.videos, key = { it.id }, contentType = { "row" }) { video ->
                    VideoRow(
                        video = video,
                        onClick = { onVideoClick(video.id) },
                        trailing = {
                            OpenFrameIconButton(
                                icon = OpenFrameIcons.Delete,
                                contentDescription = stringResource(R.string.playlists_remove_video, video.title),
                                onClick = { onRemoveVideo(video.id) },
                                tint = colors.textSecondary,
                            )
                        },
                    )
                }
            }
            if (picking) {
                VideoPickerDialog(
                    library = state.library,
                    initialSelection = state.videos.map { it.id }.toSet(),
                    onConfirm = {
                        onVideosSelected(it)
                        picking = false
                    },
                    onDismiss = { picking = false },
                )
            }
        }
    }
}

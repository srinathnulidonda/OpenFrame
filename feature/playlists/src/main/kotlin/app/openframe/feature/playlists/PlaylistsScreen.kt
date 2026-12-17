// feature/playlists/src/main/kotlin/app/openframe/feature/playlists/PlaylistsScreen.kt
package app.openframe.feature.playlists
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.openframe.core.designsystem.component.OpenFrameIconButton
import app.openframe.core.designsystem.component.OpenFrameListItem
import app.openframe.core.designsystem.icon.OpenFrameIcons
import app.openframe.core.designsystem.theme.OpenFrameTheme
import app.openframe.core.model.Playlist
import app.openframe.core.ui.LoadingPane
import app.openframe.core.ui.StatusPane
import app.openframe.core.ui.withTopSpacing
@Composable
internal fun PlaylistsEntry(
    contentPadding: PaddingValues,
    onPlaylistClick: (Long, String) -> Unit,
    viewModel: PlaylistsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PlaylistsScreen(
        state = state,
        contentPadding = contentPadding,
        onPlaylistClick = onPlaylistClick,
        onCreate = viewModel::onCreate,
        onDelete = viewModel::onDelete,
    )
}
@Composable
internal fun PlaylistsScreen(
    state: PlaylistsUiState,
    contentPadding: PaddingValues,
    onPlaylistClick: (Long, String) -> Unit,
    onCreate: (String) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenFrameTheme.colors
    var creating by rememberSaveable { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Playlist?>(null) }
    val paneModifier = modifier.fillMaxSize().padding(contentPadding)
    when (state) {
        PlaylistsUiState.Loading -> LoadingPane(paneModifier)
        is PlaylistsUiState.Content -> if (state.playlists.isEmpty()) {
            StatusPane(
                icon = OpenFrameIcons.Playlists,
                iconTint = colors.textSecondary,
                title = stringResource(R.string.playlists_empty_title),
                message = stringResource(R.string.playlists_empty_message),
                modifier = paneModifier,
                actionLabel = stringResource(R.string.playlists_new),
                onAction = { creating = true },
            )
        } else {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = contentPadding.withTopSpacing(),
            ) {
                item(key = "new", contentType = "new") {
                    OpenFrameListItem(
                        title = stringResource(R.string.playlists_new),
                        leadingIcon = OpenFrameIcons.Add,
                        onClick = { creating = true },
                    )
                }
                items(state.playlists, key = { it.id }, contentType = { "playlist" }) { playlist ->
                    PlaylistItem(
                        playlist = playlist,
                        onClick = { onPlaylistClick(playlist.id, playlist.name) },
                        onDelete = { pendingDelete = playlist },
                    )
                }
            }
        }
    }
    if (creating) {
        PlaylistNameDialog(
            onConfirm = {
                onCreate(it)
                creating = false
            },
            onDismiss = { creating = false },
        )
    }
    pendingDelete?.let { playlist ->
        DeletePlaylistDialog(
            name = playlist.name,
            onConfirm = {
                onDelete(playlist.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}
@Composable
private fun PlaylistItem(
    playlist: Playlist,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val count = playlist.videoIds.size
    OpenFrameListItem(
        title = playlist.name,
        subtitle = pluralStringResource(R.plurals.playlists_video_count, count, count),
        leadingIcon = OpenFrameIcons.Playlists,
        onClick = onClick,
        trailing = {
            OpenFrameIconButton(
                icon = OpenFrameIcons.Delete,
                contentDescription = stringResource(R.string.playlists_delete_action, playlist.name),
                onClick = onDelete,
                tint = OpenFrameTheme.colors.textSecondary,
            )
        },
    )
}

// feature/playlists/src/main/kotlin/app/openframe/feature/playlists/PlaylistDetailViewModel.kt
package app.openframe.feature.playlists
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import app.openframe.core.data.PlaylistRepository
import app.openframe.core.data.VideoRepository
import app.openframe.core.model.Playlist
import app.openframe.core.model.Video
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
internal sealed interface PlaylistDetailUiState {
    data object Loading : PlaylistDetailUiState
    data object NotFound : PlaylistDetailUiState
    data class Content(
        val playlist: Playlist,
        val videos: List<Video>,
        val library: List<Video>,
    ) : PlaylistDetailUiState
}
@HiltViewModel
internal class PlaylistDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    videoRepository: VideoRepository,
    private val playlistRepository: PlaylistRepository,
) : ViewModel() {
    private val playlistId: Long = savedStateHandle.toRoute<PlaylistRoute>().playlistId
    val uiState: StateFlow<PlaylistDetailUiState> = combine(
        playlistRepository.observeAll(),
        videoRepository.observeVideos().catch { emit(emptyList()) },
    ) { playlists, library ->
        val playlist = playlists.firstOrNull { it.id == playlistId }
        if (playlist == null) {
            PlaylistDetailUiState.NotFound
        } else {
            val byId = library.associateBy { it.id }
            PlaylistDetailUiState.Content(
                playlist = playlist,
                videos = playlist.videoIds.mapNotNull(byId::get),
                library = library,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopTimeoutMs), PlaylistDetailUiState.Loading)
    fun onVideosSelected(selected: Set<Long>) {
        val content = uiState.value as? PlaylistDetailUiState.Content ?: return
        val current = content.playlist.videoIds
        val kept = current.filter { it in selected }
        val added = content.library.map { it.id }.filter { it in selected && it !in current }
        playlistRepository.setVideos(playlistId, kept + added)
    }
    fun onRemoveVideo(videoId: Long) {
        val content = uiState.value as? PlaylistDetailUiState.Content ?: return
        playlistRepository.setVideos(playlistId, content.playlist.videoIds - videoId)
    }
    private companion object {
        const val StopTimeoutMs = 5_000L
    }
}

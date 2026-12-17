// feature/playlists/src/main/kotlin/app/openframe/feature/playlists/PlaylistsViewModel.kt
package app.openframe.feature.playlists
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.openframe.core.data.PlaylistRepository
import app.openframe.core.model.Playlist
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
internal sealed interface PlaylistsUiState {
    data object Loading : PlaylistsUiState
    data class Content(val playlists: List<Playlist>) : PlaylistsUiState
}
@HiltViewModel
internal class PlaylistsViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
) : ViewModel() {
    val uiState: StateFlow<PlaylistsUiState> = playlistRepository.observeAll()
        .map<List<Playlist>, PlaylistsUiState> { PlaylistsUiState.Content(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopTimeoutMs), PlaylistsUiState.Loading)
    fun onCreate(name: String) {
        playlistRepository.create(name)
    }
    fun onDelete(playlistId: Long) {
        playlistRepository.delete(playlistId)
    }
    private companion object {
        const val StopTimeoutMs = 5_000L
    }
}

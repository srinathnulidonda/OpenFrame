// feature/folders/src/main/kotlin/app/openframe/feature/folders/FoldersViewModel.kt
package app.openframe.feature.folders
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.openframe.core.data.VideoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
internal sealed interface FoldersUiState {
    data object Loading : FoldersUiState
    data object Empty : FoldersUiState
    data object LoadFailed : FoldersUiState
    data class Content(val folders: List<VideoFolder>) : FoldersUiState
}
@HiltViewModel
internal class FoldersViewModel @Inject constructor(
    private val videoRepository: VideoRepository,
) : ViewModel() {
    private val reloadCount = MutableStateFlow(0)
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<FoldersUiState> = reloadCount
        .flatMapLatest {
            videoRepository.observeVideos()
                .map<_, FoldersUiState> { videos ->
                    if (videos.isEmpty()) FoldersUiState.Empty else FoldersUiState.Content(videos.toFolders())
                }
                .catch { emit(FoldersUiState.LoadFailed) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopTimeoutMs), FoldersUiState.Loading)
    fun onRetry() {
        reloadCount.value += 1
    }
    private companion object {
        const val StopTimeoutMs = 5_000L
    }
}

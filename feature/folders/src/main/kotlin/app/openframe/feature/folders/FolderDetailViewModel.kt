// feature/folders/src/main/kotlin/app/openframe/feature/folders/FolderDetailViewModel.kt
package app.openframe.feature.folders
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import app.openframe.core.data.VideoRepository
import app.openframe.core.model.Video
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
internal sealed interface FolderDetailUiState {
    data object Loading : FolderDetailUiState
    data object Empty : FolderDetailUiState
    data object LoadFailed : FolderDetailUiState
    data class Content(val videos: List<Video>) : FolderDetailUiState
}
@HiltViewModel
internal class FolderDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val videoRepository: VideoRepository,
) : ViewModel() {
    private val folderId: Long = savedStateHandle.toRoute<FolderRoute>().folderId
    private val reloadCount = MutableStateFlow(0)
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<FolderDetailUiState> = reloadCount
        .flatMapLatest {
            videoRepository.observeVideos()
                .map<_, FolderDetailUiState> { videos ->
                    val inFolder = videos.filter { it.folderId == folderId }
                    if (inFolder.isEmpty()) FolderDetailUiState.Empty else FolderDetailUiState.Content(inFolder)
                }
                .catch { emit(FolderDetailUiState.LoadFailed) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopTimeoutMs), FolderDetailUiState.Loading)
    fun onRetry() {
        reloadCount.value += 1
    }
    private companion object {
        const val StopTimeoutMs = 5_000L
    }
}

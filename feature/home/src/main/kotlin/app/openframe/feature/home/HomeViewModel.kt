// feature/home/src/main/kotlin/app/openframe/feature/home/HomeViewModel.kt
package app.openframe.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.openframe.core.data.PlaybackProgressRepository
import app.openframe.core.data.VideoRepository
import app.openframe.core.model.PlaybackProgress
import app.openframe.core.model.Video
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

internal data class ContinueWatching(
    val video: Video,
    val progress: Float,
    val remainingMs: Long,
)

internal sealed interface HomeUiState {
    data object Loading : HomeUiState
    data object PermissionRequired : HomeUiState
    data object Empty : HomeUiState
    data object LoadFailed : HomeUiState

    data class Content(
        val continueWatching: ContinueWatching?,
        val recentlyAdded: List<Video>,
        val allVideos: List<Video>,
        val progressById: Map<Long, Float>,
    ) : HomeUiState
}

@HiltViewModel
internal class HomeViewModel @Inject constructor(
    private val videoRepository: VideoRepository,
    private val progressRepository: PlaybackProgressRepository,
) : ViewModel() {

    private val accessGranted = MutableStateFlow<Boolean?>(null)
    private val reloadCount = MutableStateFlow(0)

    @Volatile
    private var hasContent = false

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HomeUiState> = combine(accessGranted, reloadCount) { granted, _ -> granted }
        .flatMapLatest { granted ->
            when (granted) {
                null -> flowOf(HomeUiState.Loading)
                true -> loadVideos()
                false -> {
                    hasContent = false
                    flowOf(HomeUiState.PermissionRequired)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopTimeoutMs), HomeUiState.Loading)

    fun onAccessChanged(granted: Boolean) {
        accessGranted.value = granted
    }

    fun onRetry() {
        reloadCount.value += 1
    }

    private fun loadVideos(): Flow<HomeUiState> =
        combine(
            videoRepository.observeVideos(),
            progressRepository.observeAll().catch { emit(emptyList()) },
        ) { videos, progress -> toUiState(videos, progress) }
            .onStart { if (!hasContent) emit(HomeUiState.Loading) }
            .catch {
                hasContent = false
                emit(HomeUiState.LoadFailed)
            }

    private fun toUiState(videos: List<Video>, progress: List<PlaybackProgress>): HomeUiState {
        if (videos.isEmpty()) {
            hasContent = false
            return HomeUiState.Empty
        }
        val resume = findContinueWatching(videos, progress)
        val cutoffSeconds = nowSeconds() - RecentWindowSeconds
        val recent = videos
            .filter { it.id != resume?.video?.id && it.dateAddedSeconds >= cutoffSeconds }
            .take(RecentLimit)
        val progressById = progress
            .filter { it.fraction > 0f }
            .associate { it.videoId to it.fraction }
        hasContent = true
        return HomeUiState.Content(resume, recent, videos, progressById)
    }

    private fun findContinueWatching(videos: List<Video>, progress: List<PlaybackProgress>): ContinueWatching? {
        val byId = videos.associateBy { it.id }
        return progress.firstNotNullOfOrNull { entry ->
            byId[entry.videoId]?.let { ContinueWatching(it, entry.fraction, entry.remainingMs) }
        }
    }

    private fun nowSeconds(): Long = System.currentTimeMillis() / 1000L

    private companion object {
        const val StopTimeoutMs = 5_000L
        const val RecentLimit = 10
        const val RecentWindowSeconds = 7L * 24 * 60 * 60
    }
}
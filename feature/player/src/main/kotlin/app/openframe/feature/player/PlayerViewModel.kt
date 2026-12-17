// feature/player/src/main/kotlin/app/openframe/feature/player/PlayerViewModel.kt
package app.openframe.feature.player
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.openframe.core.data.PlaybackProgressRepository
import app.openframe.core.data.SettingsRepository
import app.openframe.core.data.VideoRepository
import app.openframe.core.model.PlaybackProgress
import app.openframe.core.model.UserSettings
import app.openframe.core.model.Video
import app.openframe.core.playback.OpenFramePlayer
import app.openframe.core.playback.PlayerFactory
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
internal sealed interface PlayerUiState {
    data object Loading : PlayerUiState
    data object VideoUnavailable : PlayerUiState
    data class Ready(val title: String) : PlayerUiState
}
@HiltViewModel
internal class PlayerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val videoRepository: VideoRepository,
    private val progressRepository: PlaybackProgressRepository,
    private val settingsRepository: SettingsRepository,
    playerFactory: PlayerFactory,
) : ViewModel() {
    private val videoId: Long = checkNotNull(savedStateHandle[PlayerVideoIdKey])
    val player: OpenFramePlayer = playerFactory.create()
    private val _uiState = MutableStateFlow<PlayerUiState>(PlayerUiState.Loading)
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()
    val keepScreenOn: StateFlow<Boolean> = settingsRepository.observe()
        .map { it.keepScreenOn }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopTimeoutMs), UserSettings().keepScreenOn)
    private var video: Video? = null
    private var rememberPosition = true
    init {
        load()
    }
    fun onPlayPause() {
        if (player.state.value.isPlaying) player.pause() else player.play()
    }
    fun onSeek(positionMs: Long) {
        player.seekTo(positionMs)
    }
    fun onSeekBy(deltaMs: Long) {
        val durationMs = player.state.value.durationMs
        val target = (player.positionMs.value + deltaMs).coerceAtLeast(0L)
        player.seekTo(if (durationMs > 0L) target.coerceAtMost(durationMs) else target)
    }
    fun onRetry() {
        if (video != null) player.retry() else load()
    }
    fun onStop() {
        player.pause()
        persistProgress()
    }
    override fun onCleared() {
        persistProgress()
        player.release()
    }
    private fun load() {
        viewModelScope.launch {
            _uiState.value = PlayerUiState.Loading
            val loaded = runCatching { videoRepository.getVideo(videoId) }
                .onFailure { if (it is CancellationException) throw it }
                .getOrNull()
            if (loaded == null) {
                _uiState.value = PlayerUiState.VideoUnavailable
                return@launch
            }
            video = loaded
            rememberPosition = settingsRepository.get().resumePlayback
            val startPositionMs = if (rememberPosition) progressRepository.get(videoId)?.positionMs ?: 0L else 0L
            player.prepare(loaded.uriString, startPositionMs)
            _uiState.value = PlayerUiState.Ready(loaded.title)
        }
    }
    private fun persistProgress() {
        if (video == null || !rememberPosition) return
        val durationMs = player.state.value.durationMs
        if (durationMs <= 0L) return
        val positionMs = player.positionMs.value
        if (positionMs < ResetThresholdMs || durationMs - positionMs < ResetThresholdMs) {
            progressRepository.clear(videoId)
        } else {
            progressRepository.save(PlaybackProgress(videoId, positionMs, durationMs))
        }
    }
    private companion object {
        const val ResetThresholdMs = 5_000L
        const val StopTimeoutMs = 5_000L
    }
}

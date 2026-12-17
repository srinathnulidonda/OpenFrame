// feature/player/src/test/kotlin/app/openframe/feature/player/PlayerViewModelTest.kt
package app.openframe.feature.player
import android.view.SurfaceView
import androidx.lifecycle.SavedStateHandle
import app.openframe.core.data.PlaybackProgressRepository
import app.openframe.core.data.SettingsRepository
import app.openframe.core.data.VideoRepository
import app.openframe.core.model.PlaybackProgress
import app.openframe.core.model.UserSettings
import app.openframe.core.model.Video
import app.openframe.core.playback.OpenFramePlayer
import app.openframe.core.playback.PlaybackState
import app.openframe.core.playback.PlayerFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
@OptIn(ExperimentalCoroutinesApi::class)
class PlayerViewModelTest {
    private val videoRepository = FakeVideoRepository()
    private val progressRepository = FakeProgressRepository()
    private val settingsRepository = FakeSettingsRepository()
    private val player = FakePlayer()
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    private fun viewModel() = PlayerViewModel(
        savedStateHandle = SavedStateHandle(mapOf("videoId" to VideoId)),
        videoRepository = videoRepository,
        progressRepository = progressRepository,
        settingsRepository = settingsRepository,
        playerFactory = object : PlayerFactory {
            override fun create(): OpenFramePlayer = player
        },
    )
    @Test
    fun preparesVideoFromSavedPosition() {
        videoRepository.video = video()
        progressRepository.entry = PlaybackProgress(VideoId, 30_000L, 100_000L)
        val viewModel = viewModel()
        assertEquals(PlayerUiState.Ready("Clip"), viewModel.uiState.value)
        assertEquals(video().uriString, player.preparedUri)
        assertEquals(30_000L, player.preparedStartMs)
    }
    @Test
    fun startsFromTheBeginningWhenResumeIsDisabled() {
        videoRepository.video = video()
        progressRepository.entry = PlaybackProgress(VideoId, 30_000L, 100_000L)
        settingsRepository.settings.value = UserSettings(resumePlayback = false)
        viewModel()
        assertEquals(0L, player.preparedStartMs)
    }
    @Test
    fun reportsUnavailableWhenVideoIsMissing() {
        val viewModel = viewModel()
        assertEquals(PlayerUiState.VideoUnavailable, viewModel.uiState.value)
        assertNull(player.preparedUri)
    }
    @Test
    fun retryReloadsWhenVideoWasMissing() {
        val viewModel = viewModel()
        videoRepository.video = video()
        viewModel.onRetry()
        assertEquals(PlayerUiState.Ready("Clip"), viewModel.uiState.value)
        assertEquals(0, player.retryCount)
    }
    @Test
    fun retryDelegatesToPlayerOnceLoaded() {
        videoRepository.video = video()
        val viewModel = viewModel()
        viewModel.onRetry()
        assertEquals(1, player.retryCount)
    }
    @Test
    fun togglesPlayback() {
        videoRepository.video = video()
        val viewModel = viewModel()
        viewModel.onPlayPause()
        assertTrue(player.state.value.isPlaying)
        viewModel.onPlayPause()
        assertFalse(player.state.value.isPlaying)
    }
    @Test
    fun seekByMovesRelativeToTheCurrentPosition() {
        videoRepository.video = video()
        val viewModel = viewModel()
        player.report(positionMs = 30_000L, durationMs = 100_000L)
        viewModel.onSeekBy(10_000L)
        assertEquals(40_000L, player.positionMs.value)
        viewModel.onSeekBy(-5_000L)
        assertEquals(35_000L, player.positionMs.value)
    }
    @Test
    fun seekByIsClampedToTheVideoBounds() {
        videoRepository.video = video()
        val viewModel = viewModel()
        player.report(positionMs = 5_000L, durationMs = 100_000L)
        viewModel.onSeekBy(-10_000L)
        assertEquals(0L, player.positionMs.value)
        player.report(positionMs = 95_000L, durationMs = 100_000L)
        viewModel.onSeekBy(10_000L)
        assertEquals(100_000L, player.positionMs.value)
    }
    @Test
    fun savesProgressOnStopWhenInsideTheMiddleOfTheVideo() {
        videoRepository.video = video()
        val viewModel = viewModel()
        player.report(positionMs = 30_000L, durationMs = 100_000L)
        viewModel.onStop()
        assertEquals(PlaybackProgress(VideoId, 30_000L, 100_000L), progressRepository.entry)
    }
    @Test
    fun doesNotSaveProgressWhenResumeIsDisabled() {
        videoRepository.video = video()
        settingsRepository.settings.value = UserSettings(resumePlayback = false)
        val viewModel = viewModel()
        player.report(positionMs = 30_000L, durationMs = 100_000L)
        viewModel.onStop()
        assertNull(progressRepository.entry)
    }
    @Test
    fun clearsProgressWhenNearStart() {
        videoRepository.video = video()
        progressRepository.entry = PlaybackProgress(VideoId, 30_000L, 100_000L)
        val viewModel = viewModel()
        player.report(positionMs = 2_000L, durationMs = 100_000L)
        viewModel.onStop()
        assertNull(progressRepository.entry)
    }
    @Test
    fun clearsProgressWhenNearEnd() {
        videoRepository.video = video()
        progressRepository.entry = PlaybackProgress(VideoId, 30_000L, 100_000L)
        val viewModel = viewModel()
        player.report(positionMs = 97_000L, durationMs = 100_000L)
        viewModel.onStop()
        assertNull(progressRepository.entry)
    }
    @Test
    fun keepsProgressWhenDurationIsUnknown() {
        videoRepository.video = video()
        val saved = PlaybackProgress(VideoId, 30_000L, 100_000L)
        progressRepository.entry = saved
        val viewModel = viewModel()
        player.report(positionMs = 0L, durationMs = 0L)
        viewModel.onStop()
        assertEquals(saved, progressRepository.entry)
    }
    private fun video() = Video(
        id = VideoId,
        uriString = "content://media/external/video/media/$VideoId",
        title = "Clip",
        durationMs = 100_000L,
        sizeBytes = 1_000_000L,
        width = 1920,
        height = 1080,
        dateAddedSeconds = 1L,
    )
    private class FakeVideoRepository : VideoRepository {
        var video: Video? = null
        override fun observeVideos(): Flow<List<Video>> = emptyFlow()
        override suspend fun getVideo(id: Long): Video? = video?.takeIf { it.id == id }
    }
    private class FakeProgressRepository : PlaybackProgressRepository {
        var entry: PlaybackProgress? = null
        override fun observeAll(): Flow<List<PlaybackProgress>> = emptyFlow()
        override suspend fun get(videoId: Long): PlaybackProgress? = entry?.takeIf { it.videoId == videoId }
        override fun save(progress: PlaybackProgress) {
            entry = progress
        }
        override fun clear(videoId: Long) {
            if (entry?.videoId == videoId) entry = null
        }
    }
    private class FakeSettingsRepository : SettingsRepository {
        val settings = MutableStateFlow(UserSettings())
        override fun observe(): Flow<UserSettings> = settings
        override suspend fun get(): UserSettings = settings.value
        override fun setResumePlayback(enabled: Boolean) {
            settings.update { it.copy(resumePlayback = enabled) }
        }
        override fun setKeepScreenOn(enabled: Boolean) {
            settings.update { it.copy(keepScreenOn = enabled) }
        }
    }
    private class FakePlayer : OpenFramePlayer {
        private val _state = MutableStateFlow(PlaybackState())
        private val _positionMs = MutableStateFlow(0L)
        override val state: StateFlow<PlaybackState> = _state
        override val positionMs: StateFlow<Long> = _positionMs
        var preparedUri: String? = null
        var preparedStartMs: Long = -1L
        var retryCount: Int = 0
        override fun prepare(uriString: String, startPositionMs: Long) {
            preparedUri = uriString
            preparedStartMs = startPositionMs
        }
        override fun play() {
            _state.update { it.copy(isPlaying = true) }
        }
        override fun pause() {
            _state.update { it.copy(isPlaying = false) }
        }
        override fun seekTo(positionMs: Long) {
            _positionMs.value = positionMs
        }
        override fun retry() {
            retryCount += 1
        }
        override fun attachSurface(surfaceView: SurfaceView) = Unit
        override fun detachSurface(surfaceView: SurfaceView) = Unit
        override fun release() = Unit
        fun report(positionMs: Long, durationMs: Long) {
            _positionMs.value = positionMs
            _state.update { it.copy(durationMs = durationMs) }
        }
    }
    private companion object {
        const val VideoId = 7L
    }
}

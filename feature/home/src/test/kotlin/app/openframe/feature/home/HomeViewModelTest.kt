// feature/home/src/test/kotlin/app/openframe/feature/home/HomeViewModelTest.kt
package app.openframe.feature.home

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import app.openframe.core.data.PlaybackProgressRepository
import app.openframe.core.data.VideoRepository
import app.openframe.core.model.PlaybackProgress
import app.openframe.core.model.Video
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val videoRepository = FakeVideoRepository()
    private val progressRepository = FakeProgressRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = HomeViewModel(videoRepository, progressRepository)

    @Test
    fun staysLoadingUntilAccessIsKnown() = runTest {
        viewModel().uiState.test {
            assertEquals(HomeUiState.Loading, awaitItem())
            expectNoEvents()
        }
    }

    @Test
    fun showsPermissionRequiredWhenAccessDenied() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertEquals(HomeUiState.Loading, awaitItem())
            viewModel.onAccessChanged(false)
            assertEquals(HomeUiState.PermissionRequired, awaitItem())
        }
    }

    @Test
    fun showsEmptyWhenThereAreNoVideos() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            viewModel.onAccessChanged(true)
            assertEquals(HomeUiState.Empty, awaitSettled())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun limitsRecentToTenAndKeepsAllVideos() = runTest {
        videoRepository.videos.value = (1L..12L).map { video(it) }
        val viewModel = viewModel()
        viewModel.uiState.test {
            viewModel.onAccessChanged(true)
            val content = awaitSettled() as HomeUiState.Content
            assertEquals(10, content.recentlyAdded.size)
            assertEquals(12, content.allVideos.size)
            assertNull(content.continueWatching)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun highlightsMostRecentResumableVideoAndExcludesItFromRecent() = runTest {
        videoRepository.videos.value = listOf(video(1), video(2), video(3))
        progressRepository.entries.value = listOf(progress(2), progress(1))
        val viewModel = viewModel()
        viewModel.uiState.test {
            viewModel.onAccessChanged(true)
            val content = awaitSettled() as HomeUiState.Content
            assertEquals(2L, content.continueWatching?.video?.id)
            assertEquals(listOf(1L, 3L), content.recentlyAdded.map { it.id })
            assertEquals(3, content.allVideos.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun ignoresProgressForMissingVideos() = runTest {
        videoRepository.videos.value = listOf(video(1), video(2))
        progressRepository.entries.value = listOf(progress(99))
        val viewModel = viewModel()
        viewModel.uiState.test {
            viewModel.onAccessChanged(true)
            val content = awaitSettled() as HomeUiState.Content
            assertNull(content.continueWatching)
            assertEquals(listOf(1L, 2L), content.recentlyAdded.map { it.id })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun recentOnlyIncludesVideosFromTheLastWeek() = runTest {
        videoRepository.videos.value = listOf(
            video(1, daysAgo = 1),
            video(2, daysAgo = 10),
            video(3, daysAgo = 6),
        )
        val viewModel = viewModel()
        viewModel.uiState.test {
            viewModel.onAccessChanged(true)
            val content = awaitSettled() as HomeUiState.Content
            assertEquals(listOf(1L, 3L), content.recentlyAdded.map { it.id })
            assertEquals(3, content.allVideos.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun hidesRecentWhenNothingWasAddedThisWeek() = runTest {
        videoRepository.videos.value = listOf(video(1, daysAgo = 8), video(2, daysAgo = 30))
        val viewModel = viewModel()
        viewModel.uiState.test {
            viewModel.onAccessChanged(true)
            val content = awaitSettled() as HomeUiState.Content
            assertTrue(content.recentlyAdded.isEmpty())
            assertEquals(2, content.allVideos.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun recoversWhenRetryFollowsFailure() = runTest {
        videoRepository.videos.value = listOf(video(1))
        videoRepository.failure = IOException("boom")
        val viewModel = viewModel()
        viewModel.uiState.test {
            viewModel.onAccessChanged(true)
            assertEquals(HomeUiState.LoadFailed, awaitSettled())
            videoRepository.failure = null
            viewModel.onRetry()
            assertTrue(awaitSettled() is HomeUiState.Content)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private suspend fun ReceiveTurbine<HomeUiState>.awaitSettled(): HomeUiState {
        var item = awaitItem()
        while (item == HomeUiState.Loading) item = awaitItem()
        return item
    }

    private fun video(id: Long, daysAgo: Long = 0) = Video(
        id = id,
        uriString = "content://media/external/video/media/$id",
        title = "Video $id",
        durationMs = 100_000L,
        sizeBytes = 1_000_000L,
        width = 1920,
        height = 1080,
        dateAddedSeconds = System.currentTimeMillis() / 1000L - daysAgo * SecondsPerDay - id * 60L,
    )

    private fun progress(videoId: Long) = PlaybackProgress(
        videoId = videoId,
        positionMs = 40_000L,
        durationMs = 100_000L,
    )

    private class FakeVideoRepository : VideoRepository {
        val videos = MutableStateFlow<List<Video>>(emptyList())
        var failure: Throwable? = null

        override fun observeVideos(): Flow<List<Video>> = flow {
            failure?.let { throw it }
            emitAll(videos)
        }

        override suspend fun getVideo(id: Long): Video? = videos.value.firstOrNull { it.id == id }
    }

    private class FakeProgressRepository : PlaybackProgressRepository {
        val entries = MutableStateFlow<List<PlaybackProgress>>(emptyList())

        override fun observeAll(): Flow<List<PlaybackProgress>> = entries

        override suspend fun get(videoId: Long): PlaybackProgress? =
            entries.value.firstOrNull { it.videoId == videoId }

        override fun save(progress: PlaybackProgress) {
            entries.value = listOf(progress) + entries.value.filterNot { it.videoId == progress.videoId }
        }

        override fun clear(videoId: Long) {
            entries.value = entries.value.filterNot { it.videoId == videoId }
        }
    }

    private companion object {
        const val SecondsPerDay = 24L * 60 * 60
    }
}
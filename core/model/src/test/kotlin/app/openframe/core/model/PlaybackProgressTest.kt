// core/model/src/test/kotlin/app/openframe/core/model/PlaybackProgressTest.kt
package app.openframe.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackProgressTest {

    @Test
    fun `fraction is position over duration`() {
        val progress = PlaybackProgress(videoId = 1L, positionMs = 15_000L, durationMs = 60_000L)

        assertEquals(0.25f, progress.fraction, 0.0001f)
    }

    @Test
    fun `fraction is zero when the duration is unknown`() {
        val progress = PlaybackProgress(videoId = 1L, positionMs = 15_000L, durationMs = 0L)

        assertEquals(0f, progress.fraction, 0f)
    }

    @Test
    fun `fraction is clamped to one`() {
        val progress = PlaybackProgress(videoId = 1L, positionMs = 90_000L, durationMs = 60_000L)

        assertEquals(1f, progress.fraction, 0f)
    }

    @Test
    fun `remaining is duration minus position`() {
        val progress = PlaybackProgress(videoId = 1L, positionMs = 15_000L, durationMs = 60_000L)

        assertEquals(45_000L, progress.remainingMs)
    }

    @Test
    fun `remaining never goes negative`() {
        val progress = PlaybackProgress(videoId = 1L, positionMs = 90_000L, durationMs = 60_000L)

        assertEquals(0L, progress.remainingMs)
    }
}
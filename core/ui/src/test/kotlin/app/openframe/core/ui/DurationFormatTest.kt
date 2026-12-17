// core/ui/src/test/kotlin/app/openframe/core/ui/DurationFormatTest.kt
package app.openframe.core.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class DurationFormatTest {

    @Test
    fun `formats zero as zero minutes and seconds`() {
        assertEquals("0:00", formatDuration(0L))
    }

    @Test
    fun `formats seconds with a leading zero`() {
        assertEquals("0:07", formatDuration(7_000L))
    }

    @Test
    fun `formats minutes and seconds`() {
        assertEquals("1:05", formatDuration(65_000L))
    }

    @Test
    fun `formats hours with padded minutes and seconds`() {
        assertEquals("1:02:05", formatDuration(3_725_000L))
    }

    @Test
    fun `truncates partial seconds`() {
        assertEquals("0:01", formatDuration(1_999L))
    }

    @Test
    fun `treats negative durations as zero`() {
        assertEquals("0:00", formatDuration(-5_000L))
    }
}
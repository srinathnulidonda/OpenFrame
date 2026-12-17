// core/model/src/main/kotlin/app/openframe/core/model/PlaybackProgress.kt
package app.openframe.core.model

data class PlaybackProgress(
    val videoId: Long,
    val positionMs: Long,
    val durationMs: Long,
) {
    val fraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f

    val remainingMs: Long
        get() = (durationMs - positionMs).coerceAtLeast(0L)
}
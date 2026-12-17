// core/playback/src/main/kotlin/app/openframe/core/playback/PlaybackState.kt
package app.openframe.core.playback

data class PlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isEnded: Boolean = false,
    val durationMs: Long = 0L,
    val videoAspectRatio: Float = 0f,
    val error: PlaybackError? = null,
)

enum class PlaybackError {
    SourceUnavailable,
    UnsupportedFormat,
    Unknown,
}
// core/playback/src/main/kotlin/app/openframe/core/playback/OpenFramePlayer.kt
package app.openframe.core.playback

import android.view.SurfaceView
import kotlinx.coroutines.flow.StateFlow

interface OpenFramePlayer {
    val state: StateFlow<PlaybackState>
    val positionMs: StateFlow<Long>

    fun prepare(uriString: String, startPositionMs: Long = 0L)

    fun play()

    fun pause()

    fun seekTo(positionMs: Long)

    fun retry()

    fun attachSurface(surfaceView: SurfaceView)

    fun detachSurface(surfaceView: SurfaceView)

    fun release()
}
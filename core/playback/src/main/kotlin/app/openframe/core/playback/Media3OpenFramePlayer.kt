// core/playback/src/main/kotlin/app/openframe/core/playback/Media3OpenFramePlayer.kt
package app.openframe.core.playback

import android.content.Context
import android.view.SurfaceView
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

internal class Media3OpenFramePlayer(context: Context) : OpenFramePlayer {

    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(context.applicationContext)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                .build(),
            true,
        )
        .setHandleAudioBecomingNoisy(true)
        .build()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mutableState = MutableStateFlow(PlaybackState())
    private val mutablePosition = MutableStateFlow(0L)
    private var currentUri: String? = null
    private var positionJob: Job? = null
    private var isReleased = false

    override val state: StateFlow<PlaybackState> = mutableState.asStateFlow()
    override val positionMs: StateFlow<Long> = mutablePosition.asStateFlow()

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) startPositionTracking() else stopPositionTracking()
            mutableState.update { it.copy(isPlaying = isPlaying) }
            publishSnapshot()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            publishSnapshot()
        }

        override fun onVideoSizeChanged(videoSize: VideoSize) {
            val aspectRatio = if (videoSize.width > 0 && videoSize.height > 0) {
                videoSize.width * videoSize.pixelWidthHeightRatio / videoSize.height
            } else {
                0f
            }
            mutableState.update { it.copy(videoAspectRatio = aspectRatio) }
        }

        override fun onPlayerError(error: PlaybackException) {
            stopPositionTracking()
            mutableState.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    error = error.toPlaybackError(),
                )
            }
        }
    }

    init {
        exoPlayer.addListener(listener)
    }

    override fun prepare(uriString: String, startPositionMs: Long) {
        if (isReleased || uriString == currentUri) return
        currentUri = uriString
        val startMs = startPositionMs.coerceAtLeast(0L)
        mutableState.value = PlaybackState(isBuffering = true)
        mutablePosition.value = startMs
        exoPlayer.setMediaItem(MediaItem.fromUri(uriString), startMs)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    override fun play() {
        if (isReleased) return
        if (exoPlayer.playbackState == Player.STATE_ENDED) {
            exoPlayer.seekTo(0L)
        }
        exoPlayer.play()
    }

    override fun pause() {
        if (isReleased) return
        exoPlayer.pause()
    }

    override fun seekTo(positionMs: Long) {
        if (isReleased) return
        exoPlayer.seekTo(positionMs.coerceAtLeast(0L))
        publishSnapshot()
    }

    override fun retry() {
        if (isReleased) return
        mutableState.update { it.copy(error = null, isBuffering = true) }
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    override fun attachSurface(surfaceView: SurfaceView) {
        if (isReleased) return
        exoPlayer.setVideoSurfaceView(surfaceView)
    }

    override fun detachSurface(surfaceView: SurfaceView) {
        if (isReleased) return
        exoPlayer.clearVideoSurfaceView(surfaceView)
    }

    override fun release() {
        if (isReleased) return
        isReleased = true
        stopPositionTracking()
        scope.cancel()
        exoPlayer.removeListener(listener)
        exoPlayer.release()
    }

    private fun publishSnapshot() {
        val duration = exoPlayer.duration
        val playbackState = exoPlayer.playbackState
        mutablePosition.value = exoPlayer.currentPosition.coerceAtLeast(0L)
        mutableState.update {
            it.copy(
                isBuffering = playbackState == Player.STATE_BUFFERING,
                isEnded = playbackState == Player.STATE_ENDED,
                durationMs = if (duration == C.TIME_UNSET) 0L else duration.coerceAtLeast(0L),
            )
        }
    }

    private fun startPositionTracking() {
        if (positionJob?.isActive == true) return
        positionJob = scope.launch {
            while (isActive) {
                mutablePosition.value = exoPlayer.currentPosition.coerceAtLeast(0L)
                delay(PositionUpdateIntervalMs)
            }
        }
    }

    private fun stopPositionTracking() {
        positionJob?.cancel()
        positionJob = null
    }

    private fun PlaybackException.toPlaybackError(): PlaybackError = when (errorCode) {
        PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND,
        PlaybackException.ERROR_CODE_IO_NO_PERMISSION,
        -> PlaybackError.SourceUnavailable

        PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
        PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES,
        PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
        PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
        -> PlaybackError.UnsupportedFormat

        else -> PlaybackError.Unknown
    }

    private companion object {
        const val PositionUpdateIntervalMs = 250L
    }
}
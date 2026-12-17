// feature/player/src/main/kotlin/app/openframe/feature/player/PlaybackLayer.kt
package app.openframe.feature.player
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import app.openframe.core.designsystem.component.OpenFrameIconButton
import app.openframe.core.designsystem.icon.OpenFrameIcons
import app.openframe.core.designsystem.theme.OpenFrameTheme
import app.openframe.core.playback.OpenFramePlayer
import app.openframe.core.playback.PlaybackState
import app.openframe.core.playback.PlayerSurface
import app.openframe.core.ui.findActivity
import kotlinx.coroutines.delay
private const val ControlsHideDelayMs = 3_000L
@Composable
internal fun PlaybackLayer(
    title: String,
    player: OpenFramePlayer,
    playbackState: PlaybackState,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenFrameTheme.colors
    val view = LocalView.current
    val activity = remember(view) { view.context.findActivity() }
    var controlsVisible by remember { mutableStateOf(true) }
    var scrubbing by remember { mutableStateOf(false) }
    var interactions by remember { mutableIntStateOf(0) }
    val touchExploration = rememberTouchExplorationEnabled()
    val currentOnSeekBy by rememberUpdatedState(onSeekBy)
    val toggleLabel = stringResource(R.string.player_toggle_controls)
    val isPlaying = playbackState.isPlaying
    LaunchedEffect(controlsVisible, isPlaying, scrubbing, touchExploration, interactions) {
        if (controlsVisible && isPlaying && !scrubbing && !touchExploration) {
            delay(ControlsHideDelayMs)
            controlsVisible = false
        }
    }
    LaunchedEffect(playbackState.isEnded) {
        if (playbackState.isEnded) controlsVisible = true
    }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val isLandscape = maxWidth > maxHeight
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            controlsVisible = !controlsVisible
                            interactions += 1
                        },
                        onDoubleTap = { offset ->
                            val delta = if (offset.x < size.width / 2f) -SeekStepMs else SeekStepMs
                            currentOnSeekBy(delta)
                            controlsVisible = true
                            interactions += 1
                        },
                    )
                }
                .semantics {
                    onClick(label = toggleLabel) {
                        controlsVisible = !controlsVisible
                        true
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            PlayerSurface(player = player, videoAspectRatio = playbackState.videoAspectRatio)
        }
        AnimatedVisibility(
            visible = controlsVisible,
            modifier = Modifier.align(Alignment.TopStart),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            PlayerTopBar(title = title, onBack = onBack) {
                OpenFrameIconButton(
                    icon = if (isLandscape) OpenFrameIcons.FullscreenExit else OpenFrameIcons.Fullscreen,
                    contentDescription = stringResource(
                        if (isLandscape) R.string.player_portrait else R.string.player_landscape,
                    ),
                    onClick = {
                        activity?.lockOrientation(landscape = !isLandscape)
                        interactions += 1
                    },
                )
            }
        }
        AnimatedVisibility(
            visible = controlsVisible && !playbackState.isBuffering,
            modifier = Modifier.align(Alignment.Center),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            PlayerTransportControls(
                isPlaying = isPlaying,
                onSeekBack = {
                    onSeekBy(-SeekStepMs)
                    interactions += 1
                },
                onPlayPause = {
                    onPlayPause()
                    interactions += 1
                },
                onSeekForward = {
                    onSeekBy(SeekStepMs)
                    interactions += 1
                },
            )
        }
        if (playbackState.isBuffering) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = colors.blueBright,
            )
        }
        AnimatedVisibility(
            visible = controlsVisible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            PlayerBottomBar(
                positionMs = player.positionMs,
                durationMs = playbackState.durationMs,
                onScrubbingChange = { scrubbing = it },
                onSeek = {
                    onSeek(it)
                    interactions += 1
                },
            )
        }
    }
}

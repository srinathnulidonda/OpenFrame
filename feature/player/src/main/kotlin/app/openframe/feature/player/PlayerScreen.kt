// feature/player/src/main/kotlin/app/openframe/feature/player/PlayerScreen.kt
package app.openframe.feature.player
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.openframe.core.designsystem.icon.OpenFrameIcons
import app.openframe.core.designsystem.theme.OpenFrameTheme
import app.openframe.core.playback.OpenFramePlayer
import app.openframe.core.playback.PlaybackError
import app.openframe.core.playback.PlaybackState
import app.openframe.core.ui.LoadingPane
import app.openframe.core.ui.StatusPane
import app.openframe.core.ui.R as UiR
@Composable
internal fun PlayerEntry(
    onBack: () -> Unit,
    viewModel: PlayerViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.player.state.collectAsStateWithLifecycle()
    val keepScreenOn by viewModel.keepScreenOn.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        viewModel.onStop()
    }
    PlayerScreen(
        uiState = uiState,
        playbackState = playbackState,
        player = viewModel.player,
        keepScreenOnEnabled = keepScreenOn,
        onBack = onBack,
        onPlayPause = viewModel::onPlayPause,
        onSeek = viewModel::onSeek,
        onSeekBy = viewModel::onSeekBy,
        onRetry = viewModel::onRetry,
    )
}
@Composable
internal fun PlayerScreen(
    uiState: PlayerUiState,
    playbackState: PlaybackState,
    player: OpenFramePlayer,
    keepScreenOnEnabled: Boolean,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenFrameTheme.colors
    val error = playbackState.error
    ImmersiveModeEffect()
    RestoreOrientationEffect()
    KeepScreenOnEffect(
        enabled = keepScreenOnEnabled && uiState is PlayerUiState.Ready && error == null && playbackState.isPlaying,
    )
    Box(modifier.fillMaxSize().background(colors.background)) {
        when {
            uiState is PlayerUiState.Loading -> {
                LoadingPane(Modifier.fillMaxSize())
                PlayerTopBar(title = null, onBack = onBack, modifier = Modifier.align(Alignment.TopStart))
            }
            uiState is PlayerUiState.VideoUnavailable -> {
                StatusPane(
                    icon = OpenFrameIcons.VideoLibrary,
                    iconTint = colors.error,
                    title = stringResource(R.string.player_error_title),
                    message = stringResource(R.string.player_unavailable_message),
                    modifier = Modifier.fillMaxSize(),
                )
                PlayerTopBar(title = null, onBack = onBack, modifier = Modifier.align(Alignment.TopStart))
            }
            uiState is PlayerUiState.Ready && error != null -> {
                StatusPane(
                    icon = OpenFrameIcons.VideoLibrary,
                    iconTint = colors.error,
                    title = stringResource(R.string.player_error_title),
                    message = stringResource(error.messageRes()),
                    modifier = Modifier.fillMaxSize(),
                    actionLabel = stringResource(UiR.string.action_retry),
                    onAction = onRetry,
                )
                PlayerTopBar(title = uiState.title, onBack = onBack, modifier = Modifier.align(Alignment.TopStart))
            }
            uiState is PlayerUiState.Ready -> PlaybackLayer(
                title = uiState.title,
                player = player,
                playbackState = playbackState,
                onBack = onBack,
                onPlayPause = onPlayPause,
                onSeek = onSeek,
                onSeekBy = onSeekBy,
            )
        }
    }
}
@StringRes
private fun PlaybackError.messageRes(): Int = when (this) {
    PlaybackError.SourceUnavailable -> R.string.player_error_source
    PlaybackError.UnsupportedFormat -> R.string.player_error_format
    PlaybackError.Unknown -> R.string.player_error_unknown
}

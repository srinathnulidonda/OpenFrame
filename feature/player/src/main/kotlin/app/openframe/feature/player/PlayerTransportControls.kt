// feature/player/src/main/kotlin/app/openframe/feature/player/PlayerTransportControls.kt
package app.openframe.feature.player
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.openframe.core.designsystem.icon.OpenFrameIcons
import app.openframe.core.designsystem.theme.OpenFrameTheme
internal const val SeekStepSeconds = 10
internal const val SeekStepMs = SeekStepSeconds * 1_000L
@Composable
internal fun PlayerTransportControls(
    isPlaying: Boolean,
    onSeekBack: () -> Unit,
    onPlayPause: () -> Unit,
    onSeekForward: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        SeekButton(
            icon = OpenFrameIcons.SeekBack,
            label = stringResource(R.string.player_seek_back, SeekStepSeconds),
            onClick = onSeekBack,
        )
        PlayPauseButton(isPlaying = isPlaying, onClick = onPlayPause)
        SeekButton(
            icon = OpenFrameIcons.SeekForward,
            label = stringResource(R.string.player_seek_forward, SeekStepSeconds),
            onClick = onSeekForward,
        )
    }
}
@Composable
private fun SeekButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenFrameTheme.colors
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(56.dp)
            .semantics { contentDescription = label },
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clearAndSetSemantics { },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.text,
                modifier = Modifier.fillMaxSize(),
            )
            Text(
                text = SeekStepSeconds.toString(),
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.sp),
                color = colors.text,
            )
        }
    }
}

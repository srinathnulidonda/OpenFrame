// feature/player/src/main/kotlin/app/openframe/feature/player/PlayPauseButton.kt
package app.openframe.feature.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.openframe.core.designsystem.icon.OpenFrameIcons
import app.openframe.core.designsystem.theme.OpenFrameTheme

@Composable
internal fun PlayPauseButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenFrameTheme.colors
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(64.dp)
            .background(colors.blueFill, CircleShape),
    ) {
        Icon(
            imageVector = if (isPlaying) OpenFrameIcons.Pause else OpenFrameIcons.Play,
            contentDescription = stringResource(if (isPlaying) R.string.player_pause else R.string.player_play),
            tint = colors.text,
            modifier = Modifier.size(32.dp),
        )
    }
}
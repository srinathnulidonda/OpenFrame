// feature/player/src/main/kotlin/app/openframe/feature/player/PlayerBottomBar.kt
package app.openframe.feature.player
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.openframe.core.designsystem.glass.FrameGlassBox
import app.openframe.core.designsystem.glass.FrameGlassVariant
import app.openframe.core.designsystem.theme.OpenFrameTheme
import app.openframe.core.ui.formatDuration
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
private const val SeekSettleToleranceMs = 1_500L
private const val SeekSettleTimeoutMs = 1_500L
private val BarMaxWidth = 640.dp
@Composable
internal fun PlayerBottomBar(
    positionMs: StateFlow<Long>,
    durationMs: Long,
    onScrubbingChange: (Boolean) -> Unit,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenFrameTheme.colors
    val playerPositionMs by positionMs.collectAsStateWithLifecycle()
    var scrubPositionMs by remember { mutableStateOf<Float?>(null) }
    var pendingSeekMs by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(pendingSeekMs, playerPositionMs) {
        val target = pendingSeekMs
        if (target != null && abs(playerPositionMs - target) < SeekSettleToleranceMs) {
            pendingSeekMs = null
        }
    }
    LaunchedEffect(pendingSeekMs) {
        if (pendingSeekMs != null) {
            delay(SeekSettleTimeoutMs)
            pendingSeekMs = null
        }
    }
    val maxValue = durationMs.coerceAtLeast(1L).toFloat()
    val displayPositionMs = scrubPositionMs ?: pendingSeekMs?.toFloat() ?: playerPositionMs.toFloat()
    val value = displayPositionMs.coerceIn(0f, maxValue)
    val positionText = formatDuration(value.toLong())
    val durationText = formatDuration(durationMs)
    val seekLabel = stringResource(R.string.player_seek_position)
    val seekState = stringResource(R.string.player_position_of_duration, positionText, durationText)
    val timeStyle = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum")
    FrameGlassBox(
        variant = FrameGlassVariant.Player,
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth()
            .widthIn(max = BarMaxWidth),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = positionText,
                style = timeStyle,
                color = colors.textSecondary,
                textAlign = TextAlign.Start,
                modifier = Modifier.widthIn(min = 40.dp),
            )
            Slider(
                value = value,
                onValueChange = {
                    scrubPositionMs = it
                    onScrubbingChange(true)
                },
                onValueChangeFinished = {
                    scrubPositionMs?.let {
                        val target = it.toLong()
                        pendingSeekMs = target
                        onSeek(target)
                    }
                    scrubPositionMs = null
                    onScrubbingChange(false)
                },
                valueRange = 0f..maxValue,
                colors = SliderDefaults.colors(
                    thumbColor = colors.blueBright,
                    activeTrackColor = colors.blueBright,
                    inactiveTrackColor = colors.outlineStrong,
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
                    .semantics {
                        contentDescription = seekLabel
                        stateDescription = seekState
                    },
            )
            Text(
                text = durationText,
                style = timeStyle,
                color = colors.textSecondary,
                textAlign = TextAlign.End,
                modifier = Modifier.widthIn(min = 40.dp),
            )
        }
    }
}

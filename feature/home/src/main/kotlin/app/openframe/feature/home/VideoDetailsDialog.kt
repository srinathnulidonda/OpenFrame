// feature/home/src/main/kotlin/app/openframe/feature/home/VideoDetailsDialog.kt
package app.openframe.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.openframe.core.designsystem.theme.OpenFrameTheme
import app.openframe.core.model.Video
import app.openframe.core.ui.formatDuration
import app.openframe.core.ui.videoDateLabel
import app.openframe.core.ui.videoResolutionLabel

private val LabelMinWidth = 80.dp

@Composable
internal fun VideoDetailsDialog(
    video: Video,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val colors = OpenFrameTheme.colors
    val resolution = videoResolutionLabel(video)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.raised,
        title = {
            Text(
                text = stringResource(R.string.video_details_title),
                color = colors.text,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DetailRow(stringResource(R.string.video_details_name), video.title)
                DetailRow(stringResource(R.string.video_details_duration), formatDuration(video.durationMs))
                if (resolution != null) {
                    DetailRow(stringResource(R.string.video_details_resolution), resolution)
                }
                DetailRow(stringResource(R.string.video_details_added), videoDateLabel(context, video))
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.video_details_close), color = colors.blueBright)
            }
        },
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    val colors = OpenFrameTheme.colors
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = label,
            color = colors.textSecondary,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.widthIn(min = LabelMinWidth),
        )
        Text(
            text = value,
            color = colors.text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
    }
}
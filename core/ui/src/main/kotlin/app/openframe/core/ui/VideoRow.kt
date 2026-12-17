// core/ui/src/main/kotlin/app/openframe/core/ui/VideoRow.kt
package app.openframe.core.ui
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import app.openframe.core.designsystem.component.MediaRow
import app.openframe.core.model.Video
@Composable
fun VideoRow(
    video: Video,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val subtitle = rememberVideoSubtitle(video)
    val durationText = remember(video.durationMs) { formatDuration(video.durationMs) }
    MediaRow(
        title = video.title,
        subtitle = subtitle,
        durationText = durationText,
        onClick = onClick,
        modifier = modifier,
        trailing = trailing,
        thumbnail = { VideoThumbnail(video.id, Modifier.fillMaxSize()) },
    )
}
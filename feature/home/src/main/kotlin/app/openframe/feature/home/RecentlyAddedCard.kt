// feature/home/src/main/kotlin/app/openframe/feature/home/RecentlyAddedCard.kt
package app.openframe.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import app.openframe.core.designsystem.component.MediaCard
import app.openframe.core.model.Video
import app.openframe.core.ui.formatDuration
import app.openframe.core.ui.rememberVideoSubtitle

@Composable
internal fun RecentlyAddedCard(
    video: Video,
    progress: Float?,
    onClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val subtitle = rememberVideoSubtitle(video)
    val durationText = remember(video.durationMs) { formatDuration(video.durationMs) }
    MediaCard(
        title = video.title,
        subtitle = subtitle,
        durationText = durationText,
        onClick = { onClick(video.id) },
        modifier = modifier,
        trailing = { VideoActionsMenu(video = video, onPlay = { onClick(video.id) }) },
        thumbnail = { VideoThumbnailWithProgress(videoId = video.id, progress = progress) },
    )
}
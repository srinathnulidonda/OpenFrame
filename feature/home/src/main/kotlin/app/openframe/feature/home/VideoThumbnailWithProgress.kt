// feature/home/src/main/kotlin/app/openframe/feature/home/VideoThumbnailWithProgress.kt
package app.openframe.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.openframe.core.designsystem.theme.OpenFrameTheme
import app.openframe.core.ui.VideoThumbnail

private val ProgressStripHeight = 3.dp
private const val ProgressTrackAlpha = 0.5f

@Composable
internal fun VideoThumbnailWithProgress(
    videoId: Long,
    progress: Float?,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize()) {
        VideoThumbnail(videoId, Modifier.fillMaxSize())
        if (progress != null && progress > 0f) {
            ProgressStrip(
                progress = progress,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ProgressStrip(progress: Float, modifier: Modifier = Modifier) {
    val colors = OpenFrameTheme.colors
    Box(
        modifier
            .height(ProgressStripHeight)
            .background(Color.Black.copy(alpha = ProgressTrackAlpha)),
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .background(colors.blueBright),
        )
    }
}
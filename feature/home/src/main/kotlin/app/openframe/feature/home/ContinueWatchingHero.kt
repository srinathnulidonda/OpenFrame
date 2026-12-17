// feature/home/src/main/kotlin/app/openframe/feature/home/ContinueWatchingHero.kt
package app.openframe.feature.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.openframe.core.designsystem.component.HeroCard
import app.openframe.core.ui.VideoThumbnail
import app.openframe.core.ui.formatDuration
import app.openframe.core.ui.videoResolutionLabel
import app.openframe.core.ui.R as UiR

@Composable
internal fun ContinueWatchingHero(
    item: ContinueWatching,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HeroCard(
        eyebrow = stringResource(R.string.home_continue_watching),
        title = item.video.title,
        meta = resumeSubtitle(item),
        progress = item.progress,
        clickLabel = stringResource(R.string.home_resume),
        onClick = onClick,
        modifier = modifier,
        background = { VideoThumbnail(item.video.id, Modifier.fillMaxSize()) },
    )
}

@Composable
private fun resumeSubtitle(item: ContinueWatching): String {
    val timeLeft = stringResource(R.string.home_time_left, formatDuration(item.remainingMs))
    val resolution = videoResolutionLabel(item.video) ?: return timeLeft
    return stringResource(UiR.string.meta_join, timeLeft, resolution)
}
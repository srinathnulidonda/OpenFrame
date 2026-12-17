// feature/home/src/main/kotlin/app/openframe/feature/home/HomeContent.kt
package app.openframe.feature.home

import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.openframe.core.designsystem.theme.OpenFrameTheme
import app.openframe.core.model.Video

private val CardMaxWidth = 220.dp
private const val CardWidthFraction = 0.5f
private val ScreenPadding = 20.dp
private val SectionSpacing = 12.dp
private val ListTopSpacing = 8.dp

@Composable
internal fun HomeContent(
    content: HomeUiState.Content,
    contentPadding: PaddingValues,
    onVideoClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val layoutDirection = LocalLayoutDirection.current
    val listPadding = PaddingValues(
        start = contentPadding.calculateStartPadding(layoutDirection),
        top = contentPadding.calculateTopPadding() + ListTopSpacing,
        end = contentPadding.calculateEndPadding(layoutDirection),
        bottom = contentPadding.calculateBottomPadding(),
    )
    val recentState = rememberLazyListState()

    BoxWithConstraints(modifier.fillMaxSize()) {
        val cardWidth = minOf(maxWidth * CardWidthFraction, CardMaxWidth)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = listPadding,
            verticalArrangement = Arrangement.spacedBy(SectionSpacing),
        ) {
            content.continueWatching?.let { resume ->
                item(key = "hero", contentType = "hero") {
                    ContinueWatchingHero(
                        item = resume,
                        onClick = { onVideoClick(resume.video.id) },
                        modifier = Modifier.padding(horizontal = ScreenPadding),
                    )
                }
            }
            if (content.recentlyAdded.isNotEmpty()) {
                item(key = "recent-header", contentType = "header") {
                    SectionHeader(
                        text = stringResource(R.string.home_recently_added),
                        modifier = if (content.continueWatching != null) {
                            Modifier.padding(top = SectionSpacing)
                        } else {
                            Modifier
                        },
                    )
                }
                item(key = "recent-row", contentType = "recent-row") {
                    RecentlyAddedRow(
                        videos = content.recentlyAdded,
                        progressById = content.progressById,
                        state = recentState,
                        cardWidth = cardWidth,
                        onVideoClick = onVideoClick,
                    )
                }
            }
            item(key = "all-header", contentType = "header") {
                SectionHeader(
                    text = stringResource(R.string.home_all_videos),
                    modifier = Modifier.padding(top = SectionSpacing),
                )
            }
            items(content.allVideos, key = { it.id }, contentType = { "row" }) { video ->
                AllVideosRow(
                    video = video,
                    progress = content.progressById[video.id],
                    onClick = onVideoClick,
                )
            }
        }
    }
}

@Composable
private fun RecentlyAddedRow(
    videos: List<Video>,
    progressById: Map<Long, Float>,
    state: LazyListState,
    cardWidth: Dp,
    onVideoClick: (Long) -> Unit,
) {
    LazyRow(
        state = state,
        flingBehavior = rememberSnapFlingBehavior(state),
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(SectionSpacing),
    ) {
        items(videos, key = { it.id }) { video ->
            RecentlyAddedCard(
                video = video,
                progress = progressById[video.id],
                onClick = onVideoClick,
                modifier = Modifier.width(cardWidth),
            )
        }
    }
}

@Composable
private fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = OpenFrameTheme.colors.text,
        modifier = modifier
            .padding(horizontal = ScreenPadding)
            .semantics { heading() },
    )
}
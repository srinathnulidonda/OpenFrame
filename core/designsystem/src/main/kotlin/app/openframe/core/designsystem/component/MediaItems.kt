// core/designsystem/src/main/kotlin/app/openframe/core/designsystem/component/MediaItems.kt
package app.openframe.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.openframe.core.designsystem.theme.OpenFrameShape
import app.openframe.core.designsystem.theme.OpenFrameTheme

private val RowThumbnailWidth = 96.dp
private val RowThumbnailHeight = 54.dp
private const val CardAspectRatio = 16f / 9f
private const val BadgeAlpha = 0.8f

@Composable
fun MediaCard(
    title: String,
    subtitle: String,
    durationText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    thumbnail: @Composable () -> Unit,
) {
    val colors = OpenFrameTheme.colors
    Column(
        modifier = modifier
            .clip(OpenFrameShape.Card)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(CardAspectRatio)
                .clip(OpenFrameShape.Card)
                .background(colors.raised),
        ) {
            thumbnail()
            DurationBadge(
                text = durationText,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(5.dp),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 10.dp),
            ) {
                MediaTexts(title = title, subtitle = subtitle)
            }
            if (trailing != null) {
                Box(modifier = Modifier.padding(top = 4.dp)) {
                    trailing()
                }
            }
        }
    }
}

@Composable
fun MediaRow(
    title: String,
    subtitle: String,
    durationText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    thumbnail: @Composable () -> Unit,
) {
    val colors = OpenFrameTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = 20.dp,
                end = if (trailing != null) 8.dp else 20.dp,
                top = 4.dp,
                bottom = 4.dp,
            )
            .clip(OpenFrameShape.Thumbnail)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = RowThumbnailWidth, height = RowThumbnailHeight)
                .clip(OpenFrameShape.Thumbnail)
                .background(colors.raised),
        ) {
            thumbnail()
            DurationBadge(
                text = durationText,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(5.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            MediaTexts(title = title, subtitle = subtitle)
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
private fun MediaTexts(
    title: String,
    subtitle: String,
) {
    val colors = OpenFrameTheme.colors
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = colors.text,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
    Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun DurationBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = OpenFrameTheme.colors
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = colors.text,
        maxLines = 1,
        modifier = modifier
            .background(colors.background.copy(alpha = BadgeAlpha), OpenFrameShape.Badge)
            .padding(horizontal = 6.dp, vertical = 1.dp),
    )
}
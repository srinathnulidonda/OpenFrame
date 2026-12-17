// core/designsystem/src/main/kotlin/app/openframe/core/designsystem/component/HeroCard.kt
package app.openframe.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.openframe.core.designsystem.icon.OpenFrameIcons
import app.openframe.core.designsystem.theme.OpenFrameShape
import app.openframe.core.designsystem.theme.OpenFrameTheme

private val HeroHeight = 184.dp
private const val ScrimStart = 0.3f
private const val ScrimEndAlpha = 0.92f
private const val ChipAlpha = 0.8f
private const val TrackAlpha = 0.3f

@Composable
fun HeroCard(
    eyebrow: String,
    title: String,
    meta: String,
    progress: Float,
    clickLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    background: @Composable () -> Unit,
) {
    val colors = OpenFrameTheme.colors
    val scrim = remember(colors.background) {
        Brush.verticalGradient(
            ScrimStart to colors.background.copy(alpha = 0f),
            1f to colors.background.copy(alpha = ScrimEndAlpha),
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(HeroHeight)
            .clip(OpenFrameShape.Hero)
            .background(colors.raised)
            .clickable(onClickLabel = clickLabel, role = Role.Button, onClick = onClick),
    ) {
        background()
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(scrim),
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp)
                .height(24.dp)
                .background(colors.background.copy(alpha = ChipAlpha), OpenFrameShape.Chip)
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = eyebrow,
                style = MaterialTheme.typography.labelMedium,
                color = colors.text,
                maxLines = 1,
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, bottom = 16.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(colors.blueFill, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = OpenFrameIcons.Play,
                    contentDescription = null,
                    tint = colors.text,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(4.dp)
                .background(colors.text.copy(alpha = TrackAlpha)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .background(colors.blueBright),
            )
        }
    }
}
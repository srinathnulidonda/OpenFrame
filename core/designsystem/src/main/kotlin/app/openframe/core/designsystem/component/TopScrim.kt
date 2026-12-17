// core/designsystem/src/main/kotlin/app/openframe/core/designsystem/component/TopScrim.kt
package app.openframe.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.openframe.core.designsystem.theme.OpenFrameTheme

private const val ScrimAlpha = 0.72f
private val ScrimContentHeight = 72.dp
private val ScrimFadeHeight = 48.dp

@Composable
fun TopScrim(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val scrimColor = OpenFrameTheme.colors.background.copy(alpha = ScrimAlpha)
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val solidHeight = statusBarHeight + ScrimContentHeight
    val totalHeight = solidHeight + ScrimFadeHeight
    val brush = remember(scrimColor, solidHeight, totalHeight) {
        Brush.verticalGradient(
            0f to scrimColor,
            (solidHeight / totalHeight) to scrimColor,
            1f to Color.Transparent,
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
            .background(brush),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(ScrimContentHeight),
            content = content,
        )
    }
}
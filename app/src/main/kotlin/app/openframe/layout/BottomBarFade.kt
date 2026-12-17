// app/src/main/kotlin/app/openframe/layout/BottomBarFade.kt
package app.openframe.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import app.openframe.core.designsystem.component.OpenFrameNavigationBarClearance
import app.openframe.core.designsystem.theme.OpenFrameTheme

@Composable
internal fun BottomBarFade(modifier: Modifier = Modifier) {
    val colors = OpenFrameTheme.colors
    val height = OpenFrameNavigationBarClearance + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(Brush.verticalGradient(listOf(Color.Transparent, colors.background))),
    )
}
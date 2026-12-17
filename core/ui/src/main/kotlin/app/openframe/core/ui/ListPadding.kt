// core/ui/src/main/kotlin/app/openframe/core/ui/ListPadding.kt
package app.openframe.core.ui
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
private val DefaultTopSpacing = 8.dp
@Composable
fun PaddingValues.withTopSpacing(spacing: Dp = DefaultTopSpacing): PaddingValues {
    val layoutDirection = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(layoutDirection),
        top = calculateTopPadding() + spacing,
        end = calculateEndPadding(layoutDirection),
        bottom = calculateBottomPadding(),
    )
}
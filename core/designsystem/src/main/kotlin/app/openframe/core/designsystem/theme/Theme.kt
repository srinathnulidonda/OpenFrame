// core/designsystem/src/main/kotlin/app/openframe/core/designsystem/theme/Theme.kt
package app.openframe.core.designsystem.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import app.openframe.core.designsystem.glass.LocalReduceEffects
import app.openframe.core.designsystem.glass.rememberSystemReduceEffects

@Composable
fun OpenFrameTheme(
    reduceEffects: Boolean = rememberSystemReduceEffects(),
    content: @Composable () -> Unit,
) {
    val colors = DarkOpenFrameColors
    CompositionLocalProvider(
        LocalOpenFrameColors provides colors,
        LocalReduceEffects provides reduceEffects,
        LocalContentColor provides colors.text,
    ) {
        MaterialTheme(
            colorScheme = colors.toMaterialColorScheme(),
            typography = OpenFrameTypography,
            shapes = OpenFrameShapes,
            content = content,
        )
    }
}

object OpenFrameTheme {
    val colors: OpenFrameColors
        @Composable
        @ReadOnlyComposable
        get() = LocalOpenFrameColors.current

    val reduceEffects: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalReduceEffects.current
}

private fun OpenFrameColors.toMaterialColorScheme() = darkColorScheme(
    primary = blueBright,
    onPrimary = background,
    primaryContainer = blueContainer,
    onPrimaryContainer = text,
    secondary = blueBright,
    onSecondary = background,
    secondaryContainer = blueContainer,
    onSecondaryContainer = text,
    tertiary = blueBright,
    onTertiary = background,
    tertiaryContainer = blueContainer,
    onTertiaryContainer = text,
    background = background,
    onBackground = text,
    surface = surface,
    onSurface = text,
    surfaceVariant = raised,
    onSurfaceVariant = textSecondary,
    surfaceTint = Color.Transparent,
    inverseSurface = text,
    inverseOnSurface = background,
    inversePrimary = blueFill,
    error = error,
    onError = background,
    errorContainer = errorContainer,
    onErrorContainer = error,
    outline = outlineStrong,
    outlineVariant = outline,
    scrim = Color.Black,
    surfaceContainerLowest = background,
    surfaceContainerLow = surface,
    surfaceContainer = surface,
    surfaceContainerHigh = raised,
    surfaceContainerHighest = raised,
)
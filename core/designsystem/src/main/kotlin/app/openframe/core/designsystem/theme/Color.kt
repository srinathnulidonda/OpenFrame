// core/designsystem/src/main/kotlin/app/openframe/core/designsystem/theme/Color.kt
package app.openframe.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class OpenFrameColors(
    val background: Color,
    val surface: Color,
    val raised: Color,
    val outline: Color,
    val outlineStrong: Color,
    val text: Color,
    val textSecondary: Color,
    val blueFill: Color,
    val blueBright: Color,
    val blueContainer: Color,
    val error: Color,
    val errorContainer: Color,
)

internal val DarkOpenFrameColors = OpenFrameColors(
    background = Color(0xFF090A0D),
    surface = Color(0xFF14161B),
    raised = Color(0xFF1D2027),
    outline = Color(0xFF292D35),
    outlineStrong = Color(0xFF6B7280),
    text = Color(0xFFF5F6F8),
    textSecondary = Color(0xFFA1A6B0),
    blueFill = Color(0xFF2C67C5),
    blueBright = Color(0xFF60A5FA),
    blueContainer = Color(0xFF16233A),
    error = Color(0xFFF07878),
    errorContainer = Color(0xFF2A1517),
)

internal val LocalOpenFrameColors = staticCompositionLocalOf<OpenFrameColors> {
    error("OpenFrameColors not provided. Wrap your content in OpenFrameTheme.")
}
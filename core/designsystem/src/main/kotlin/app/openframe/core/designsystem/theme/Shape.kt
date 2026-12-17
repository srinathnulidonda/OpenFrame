// core/designsystem/src/main/kotlin/app/openframe/core/designsystem/theme/Shape.kt
package app.openframe.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

internal val OpenFrameShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

object OpenFrameShape {
    val Card = RoundedCornerShape(20.dp)
    val Hero = RoundedCornerShape(28.dp)
    val Thumbnail = RoundedCornerShape(12.dp)
    val Chip = RoundedCornerShape(12.dp)
    val Badge = RoundedCornerShape(6.dp)
    val NavigationGlass = RoundedCornerShape(28.dp)
    val PlayerGlass = RoundedCornerShape(24.dp)
}
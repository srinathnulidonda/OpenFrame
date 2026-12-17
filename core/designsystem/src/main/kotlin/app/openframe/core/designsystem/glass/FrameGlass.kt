// core/designsystem/src/main/kotlin/app/openframe/core/designsystem/glass/FrameGlass.kt
package app.openframe.core.designsystem.glass

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.openframe.core.designsystem.theme.OpenFrameShape
import app.openframe.core.designsystem.theme.OpenFrameTheme

enum class FrameGlassVariant {
    Navigation,
    Player,
}

val LocalReduceEffects = staticCompositionLocalOf { false }

private const val NavigationTintAlpha = 0.92f
private const val PlayerTintAlpha = 0.85f
private const val EdgeTopAlpha = 0.16f
private const val EdgeBottomAlpha = 0.04f

@Composable
fun rememberSystemReduceEffects(): Boolean {
    val context = LocalContext.current
    var reduceEffects by remember(context) { mutableStateOf(context.animationsDisabled()) }
    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduceEffects = context.animationsDisabled()
            }
        }
        resolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
            false,
            observer,
        )
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return reduceEffects
}

private fun Context.animationsDisabled(): Boolean =
    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

@Composable
fun FrameGlassBox(
    variant: FrameGlassVariant,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = OpenFrameTheme.colors
    val shape = when (variant) {
        FrameGlassVariant.Navigation -> OpenFrameShape.NavigationGlass
        FrameGlassVariant.Player -> OpenFrameShape.PlayerGlass
    }
    val edgeBrush = remember(colors.text) {
        Brush.verticalGradient(
            listOf(
                colors.text.copy(alpha = EdgeTopAlpha),
                colors.text.copy(alpha = EdgeBottomAlpha),
            ),
        )
    }
    val glassModifier = if (OpenFrameTheme.reduceEffects) {
        Modifier
            .background(colors.raised, shape)
            .border(1.dp, colors.outlineStrong, shape)
    } else {
        val tint = when (variant) {
            FrameGlassVariant.Navigation -> colors.surface.copy(alpha = NavigationTintAlpha)
            FrameGlassVariant.Player -> colors.background.copy(alpha = PlayerTintAlpha)
        }
        Modifier
            .background(tint, shape)
            .border(1.dp, edgeBrush, shape)
    }
    Box(
        modifier = modifier
            .then(glassModifier)
            .clip(shape),
        content = content,
    )
}
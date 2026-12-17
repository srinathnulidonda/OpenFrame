// core/playback/src/main/kotlin/app/openframe/core/playback/PlayerSurface.kt
package app.openframe.core.playback

import android.view.SurfaceView
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun PlayerSurface(
    player: OpenFramePlayer,
    videoAspectRatio: Float,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val surfaceView = remember(context) { SurfaceView(context) }

    DisposableEffect(player, surfaceView) {
        player.attachSurface(surfaceView)
        onDispose { player.detachSurface(surfaceView) }
    }

    val sizing = if (videoAspectRatio > 0f) {
        Modifier.aspectRatio(videoAspectRatio)
    } else {
        Modifier.fillMaxSize()
    }

    AndroidView(
        factory = { surfaceView },
        modifier = modifier.then(sizing),
    )
}

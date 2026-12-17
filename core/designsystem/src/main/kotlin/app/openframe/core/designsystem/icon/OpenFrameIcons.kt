// core/designsystem/src/main/kotlin/app/openframe/core/designsystem/icon/OpenFrameIcons.kt
package app.openframe.core.designsystem.icon
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
object OpenFrameIcons {
    val Pause: ImageVector by lazy {
        filled(name = "Pause", pathData = "M6 19h4V5H6v14zm8-14v14h4V5h-4z")
    }
    val Play: ImageVector by lazy {
        filled(name = "Play", pathData = "M8 5.5v13l11-6.5z")
    }
    val MoreVertical: ImageVector by lazy {
        filled(
            name = "MoreVertical",
            pathData = "M12 8c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2zm0 2c-1.1 0-2 .9-2 2s.9 2 2 2 " +
                "2-.9 2-2-.9-2-2-2zm0 6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z",
        )
    }
    val VideoLibrary: ImageVector by lazy {
        filled(
            name = "VideoLibrary",
            pathData = "M4 6H2v14c0 1.1.9 2 2 2h14v-2H4V6zm16-4H8c-1.1 0-2 .9-2 2v12c0 1.1.9 2 " +
                "2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm-8 12.5v-9l6 4.5-6 4.5z",
        )
    }
    val Videos: ImageVector by lazy {
        outlined(
            "Videos",
            "M6 5h12a3 3 0 0 1 3 3v8a3 3 0 0 1-3 3H6a3 3 0 0 1-3-3V8a3 3 0 0 1 3-3z",
            "M10 9.5v5l4.5-2.5z",
        )
    }
    val Folders: ImageVector by lazy {
        outlined(
            "Folders",
            "M3 7a2 2 0 0 1 2-2h4l2 2.5h8a2 2 0 0 1 2 2V17a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z",
        )
    }
    val Playlists: ImageVector by lazy {
        outlined(
            "Playlists",
            "M4 6h12M4 11h12M4 16h7",
            "M15 14.5v6l5-3z",
        )
    }
    val Settings: ImageVector by lazy {
        outlined(
            "Settings",
            "M15 12a3 3 0 1 1-6 0 3 3 0 0 1 6 0z",
            "M19.4 15a1.7 1.7 0 0 0 .3 1.8l.1.1a2 2 0 1 1-2.8 2.8l-.1-.1a1.7 1.7 0 0 0-1.8-.3 " +
                "1.7 1.7 0 0 0-1 1.5V21a2 2 0 1 1-4 0v-.1a1.7 1.7 0 0 0-1.1-1.5 1.7 1.7 0 0 0-1.8.3" +
                "l-.1.1a2 2 0 1 1-2.8-2.8l.1-.1a1.7 1.7 0 0 0 .3-1.8 1.7 1.7 0 0 0-1.5-1H3a2 2 0 1 1 " +
                "0-4h.1a1.7 1.7 0 0 0 1.5-1.1 1.7 1.7 0 0 0-.3-1.8l-.1-.1a2 2 0 1 1 2.8-2.8l.1.1a1.7 " +
                "1.7 0 0 0 1.8.3H9a1.7 1.7 0 0 0 1-1.5V3a2 2 0 1 1 4 0v.1a1.7 1.7 0 0 0 1 1.5 1.7 1.7 " +
                "0 0 0 1.8-.3l.1-.1a2 2 0 1 1 2.8 2.8l-.1.1a1.7 1.7 0 0 0-.3 1.8V9a1.7 1.7 0 0 0 1.5 " +
                "1H21a2 2 0 1 1 0 4h-.1a1.7 1.7 0 0 0-1.5 1z",
        )
    }
    val Search: ImageVector by lazy {
        outlined(
            "Search",
            "M18 11a7 7 0 1 1-14 0 7 7 0 0 1 14 0z",
            "M21 21l-4.35-4.35",
        )
    }
    val ArrowBack: ImageVector by lazy {
        outlined(
            "ArrowBack",
            "M19 12H5",
            "M12 19l-7-7 7-7",
            autoMirror = true,
        )
    }
    val ChevronRight: ImageVector by lazy {
        outlined(
            "ChevronRight",
            "M9 18l6-6-6-6",
            autoMirror = true,
        )
    }
    val Add: ImageVector by lazy {
        outlined(
            "Add",
            "M12 5v14",
            "M5 12h14",
        )
    }
    val Delete: ImageVector by lazy {
        outlined(
            "Delete",
            "M3 6h18",
            "M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6",
            "M10 11v6",
            "M14 11v6",
            "M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2",
        )
    }
    val Fullscreen: ImageVector by lazy {
        outlined(
            "Fullscreen",
            "M8 3H5a2 2 0 0 0-2 2v3",
            "M21 8V5a2 2 0 0 0-2-2h-3",
            "M3 16v3a2 2 0 0 0 2 2h3",
            "M16 21h3a2 2 0 0 0 2-2v-3",
        )
    }
    val FullscreenExit: ImageVector by lazy {
        outlined(
            "FullscreenExit",
            "M8 3v3a2 2 0 0 1-2 2H3",
            "M21 8h-3a2 2 0 0 1-2-2V3",
            "M16 21v-3a2 2 0 0 1 2-2h3",
            "M3 16h3a2 2 0 0 1 2 2v3",
        )
    }
    val SeekBack: ImageVector by lazy {
        outlined(
            "SeekBack",
            "M1 4v6h6",
            "M3.51 15a9 9 0 1 0 2.13-9.36L1 10",
        )
    }
    val SeekForward: ImageVector by lazy {
        outlined(
            "SeekForward",
            "M23 4v6h-6",
            "M20.49 15a9 9 0 1 1-2.12-9.36L23 10",
        )
    }
    private fun filled(name: String, pathData: String): ImageVector =
        builder(name).addPath(
            pathData = addPathNodes(pathData),
            fill = SolidColor(Color.Black),
        ).build()
    private fun outlined(
        name: String,
        vararg pathData: String,
        autoMirror: Boolean = false,
    ): ImageVector {
        val builder = builder(name, autoMirror)
        pathData.forEach { data ->
            builder.addPath(
                pathData = addPathNodes(data),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        return builder.build()
    }
    private fun builder(name: String, autoMirror: Boolean = false): ImageVector.Builder =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = autoMirror,
        )
}
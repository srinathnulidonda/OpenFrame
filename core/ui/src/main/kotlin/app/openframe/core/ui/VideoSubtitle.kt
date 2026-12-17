// core/ui/src/main/kotlin/app/openframe/core/ui/VideoSubtitle.kt
package app.openframe.core.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import app.openframe.core.model.Video
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

private const val UltraHdShortSide = 2160

@Composable
fun rememberVideoSubtitle(video: Video): String {
    val context = LocalContext.current
    return remember(context, video) { videoSubtitle(context, video) }
}

fun videoSubtitle(context: Context, video: Video): String {
    val date = videoDateLabel(context, video)
    val resolution = videoResolutionLabel(video) ?: return date
    return context.getString(R.string.meta_join, date, resolution)
}

fun videoResolutionLabel(video: Video): String? {
    val shortSide = minOf(video.width, video.height)
    return when {
        shortSide <= 0 -> null
        shortSide >= UltraHdShortSide -> "4K"
        else -> "${shortSide}p"
    }
}

fun videoDateLabel(context: Context, video: Video): String {
    val zone = ZoneId.systemDefault()
    val date = Instant.ofEpochSecond(video.dateAddedSeconds).atZone(zone).toLocalDate()
    val days = ChronoUnit.DAYS.between(date, LocalDate.now(zone))
    return when (days) {
        0L -> context.getString(R.string.date_today)
        1L -> context.getString(R.string.date_yesterday)
        in 2L..6L -> date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
        else -> DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).format(date)
    }
}
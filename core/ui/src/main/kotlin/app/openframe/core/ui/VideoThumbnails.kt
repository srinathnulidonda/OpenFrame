// core/ui/src/main/kotlin/app/openframe/core/ui/VideoThumbnails.kt
package app.openframe.core.ui

import android.content.ContentResolver
import android.content.ContentUris
import android.graphics.Bitmap
import android.os.Build
import android.os.CancellationSignal
import android.provider.MediaStore
import android.util.Size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toDrawable
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.DataSource
import coil.fetch.DrawableResult
import coil.fetch.FetchResult
import coil.fetch.Fetcher
import coil.key.Keyer
import coil.request.ImageRequest
import coil.request.Options
import coil.size.Precision
import coil.size.pxOrElse
import java.io.FileNotFoundException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private const val FallbackEdgePx = 512
private const val MinEdgePx = 64
private const val MaxEdgePx = 1280

@Composable
fun VideoThumbnail(
    videoId: Long,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val request = remember(context, videoId) {
        ImageRequest.Builder(context)
            .data(VideoThumbnailSource(videoId))
            .precision(Precision.INEXACT)
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}

fun ImageLoader.Builder.addVideoThumbnailSupport(): ImageLoader.Builder = components {
    add(VideoThumbnailKeyer())
    add(VideoThumbnailFetcher.Factory())
}

private data class VideoThumbnailSource(val videoId: Long)

private class VideoThumbnailKeyer : Keyer<VideoThumbnailSource> {
    override fun key(data: VideoThumbnailSource, options: Options): String =
        "video-thumbnail:${data.videoId}"
}

private class VideoThumbnailFetcher(
    private val data: VideoThumbnailSource,
    private val options: Options,
) : Fetcher {

    override suspend fun fetch(): FetchResult {
        val context = options.context
        val width = options.size.width.pxOrElse { FallbackEdgePx }.coerceIn(MinEdgePx, MaxEdgePx)
        val height = options.size.height.pxOrElse { FallbackEdgePx }.coerceIn(MinEdgePx, MaxEdgePx)
        val bitmap = withCancellationSignal { signal ->
            load(context.contentResolver, width, height, signal)
        }
        return DrawableResult(
            drawable = bitmap.toDrawable(context.resources),
            isSampled = true,
            dataSource = DataSource.DISK,
        )
    }

    @Suppress("DEPRECATION")
    private fun load(
        resolver: ContentResolver,
        width: Int,
        height: Int,
        signal: CancellationSignal,
    ): Bitmap {
        val uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, data.videoId)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            resolver.loadThumbnail(uri, Size(width, height), signal)
        } else {
            MediaStore.Video.Thumbnails.getThumbnail(
                resolver,
                data.videoId,
                MediaStore.Video.Thumbnails.MINI_KIND,
                null,
            ) ?: throw FileNotFoundException("No thumbnail for video ${data.videoId}")
        }
    }

    class Factory : Fetcher.Factory<VideoThumbnailSource> {
        override fun create(
            data: VideoThumbnailSource,
            options: Options,
            imageLoader: ImageLoader,
        ): Fetcher = VideoThumbnailFetcher(data, options)
    }
}

private suspend fun <T> withCancellationSignal(block: (CancellationSignal) -> T): T = coroutineScope {
    val signal = CancellationSignal()
    val watcher = launch(start = CoroutineStart.UNDISPATCHED) {
        try {
            awaitCancellation()
        } finally {
            signal.cancel()
        }
    }
    try {
        block(signal)
    } finally {
        watcher.cancel()
    }
}
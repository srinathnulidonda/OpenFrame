// core/data/src/main/kotlin/app/openframe/core/data/MediaStoreSource.kt
package app.openframe.core.data
import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.database.Cursor
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import app.openframe.core.model.Video
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.withContext
@Singleton
internal class MediaStoreSource @Inject constructor(
    @ApplicationContext context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    private val contentResolver: ContentResolver = context.contentResolver
    fun observeChanges(): Flow<Unit> = callbackFlow<Unit> {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        contentResolver.registerContentObserver(CollectionUri, true, observer)
        trySend(Unit)
        awaitClose { contentResolver.unregisterContentObserver(observer) }
    }.conflate()
    suspend fun queryAll(): List<Video> = withContext(ioDispatcher) {
        query(selection = null, selectionArgs = null)
    }
    suspend fun queryById(id: Long): Video? = withContext(ioDispatcher) {
        query(
            selection = "${MediaStore.Video.Media._ID} = ?",
            selectionArgs = arrayOf(id.toString()),
        ).firstOrNull()
    }
    private fun query(selection: String?, selectionArgs: Array<String>?): List<Video> {
        val cursor = contentResolver.query(
            CollectionUri,
            Projection,
            selection,
            selectionArgs,
            SortOrder,
        ) ?: return emptyList()
        return cursor.use { it.toVideos() }
    }
    private fun Cursor.toVideos(): List<Video> {
        val idIndex = getColumnIndexOrThrow(MediaStore.Video.Media._ID)
        val nameIndex = getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
        val durationIndex = getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
        val sizeIndex = getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
        val widthIndex = getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
        val heightIndex = getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
        val dateAddedIndex = getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
        val folderIdIndex = getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_ID)
        val folderNameIndex = getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
        val videos = ArrayList<Video>(count)
        while (moveToNext()) {
            val id = getLong(idIndex)
            val displayName = getString(nameIndex).orEmpty()
            videos += Video(
                id = id,
                uriString = ContentUris.withAppendedId(CollectionUri, id).toString(),
                title = displayName.substringBeforeLast('.').ifBlank { displayName }.ifBlank { id.toString() },
                durationMs = getLong(durationIndex),
                sizeBytes = getLong(sizeIndex),
                width = getInt(widthIndex),
                height = getInt(heightIndex),
                dateAddedSeconds = getLong(dateAddedIndex),
                folderId = getLong(folderIdIndex),
                folderName = getString(folderNameIndex).orEmpty(),
            )
        }
        return videos
    }
    private companion object {
        val CollectionUri: Uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val Projection: Array<String> = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.BUCKET_ID,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
        )
        const val SortOrder: String = "${MediaStore.Video.Media.DATE_ADDED} DESC"
    }
}
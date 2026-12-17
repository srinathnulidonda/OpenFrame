// core/data/src/main/kotlin/app/openframe/core/data/PlaylistRepository.kt
package app.openframe.core.data
import android.content.Context
import android.content.SharedPreferences
import app.openframe.core.model.Playlist
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
interface PlaylistRepository {
    fun observeAll(): Flow<List<Playlist>>
    fun create(name: String)
    fun delete(playlistId: Long)
    fun setVideos(playlistId: Long, videoIds: List<Long>)
    companion object {
        const val MaxNameLength = 60
    }
}
@Singleton
internal class SharedPreferencesPlaylistRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PlaylistRepository {
    private val preferences: SharedPreferences by lazy {
        context.getSharedPreferences(FileName, Context.MODE_PRIVATE)
    }
    @OptIn(ExperimentalCoroutinesApi::class)
    private val writeScope = CoroutineScope(SupervisorJob() + ioDispatcher.limitedParallelism(1))
    override fun observeAll(): Flow<List<Playlist>> = callbackFlow<Unit> {
        val prefs = preferences
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == EntriesKey) trySend(Unit)
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        trySend(Unit)
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
        .conflate()
        .map { readEntries() }
        .distinctUntilChanged()
        .flowOn(ioDispatcher)
    override fun create(name: String) {
        val trimmed = name.trim().take(PlaylistRepository.MaxNameLength)
        if (trimmed.isEmpty()) return
        update { entries ->
            val nextId = (entries.maxOfOrNull { it.id } ?: 0L) + 1L
            entries + Playlist(id = nextId, name = trimmed, videoIds = emptyList())
        }
    }
    override fun delete(playlistId: Long) {
        update { entries -> entries.filterNot { it.id == playlistId } }
    }
    override fun setVideos(playlistId: Long, videoIds: List<Long>) {
        update { entries ->
            entries.map { if (it.id == playlistId) it.copy(videoIds = videoIds.distinct()) else it }
        }
    }
    private fun update(transform: (List<Playlist>) -> List<Playlist>) {
        writeScope.launch {
            val current = readEntries()
            val updated = transform(current)
            if (updated != current) writeEntries(updated)
        }
    }
    private fun readEntries(): List<Playlist> {
        val raw = preferences.getString(EntriesKey, null)
        if (raw.isNullOrEmpty()) return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { decode(array.optJSONObject(it)) }
        } catch (e: JSONException) {
            emptyList()
        }
    }
    private fun decode(json: JSONObject?): Playlist? {
        if (json == null || !json.has(IdKey)) return null
        val name = json.optString(NameKey)
        if (name.isEmpty()) return null
        val videos = json.optJSONArray(VideosKey)
        val videoIds = if (videos == null) emptyList() else (0 until videos.length()).map { videos.getLong(it) }
        return Playlist(id = json.getLong(IdKey), name = name, videoIds = videoIds)
    }
    private fun writeEntries(entries: List<Playlist>) {
        val editor = preferences.edit()
        if (entries.isEmpty()) {
            editor.remove(EntriesKey)
        } else {
            val array = JSONArray()
            entries.forEach { playlist ->
                array.put(
                    JSONObject()
                        .put(IdKey, playlist.id)
                        .put(NameKey, playlist.name)
                        .put(VideosKey, JSONArray(playlist.videoIds)),
                )
            }
            editor.putString(EntriesKey, array.toString())
        }
        editor.apply()
    }
    private companion object {
        const val FileName = "playlists"
        const val EntriesKey = "entries"
        const val IdKey = "id"
        const val NameKey = "name"
        const val VideosKey = "videos"
    }
}

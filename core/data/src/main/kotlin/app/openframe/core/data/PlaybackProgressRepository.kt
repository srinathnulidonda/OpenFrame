// core/data/src/main/kotlin/app/openframe/core/data/PlaybackProgressRepository.kt
package app.openframe.core.data

import android.content.Context
import android.content.SharedPreferences
import app.openframe.core.model.PlaybackProgress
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
import kotlinx.coroutines.withContext

interface PlaybackProgressRepository {
    fun observeAll(): Flow<List<PlaybackProgress>>
    suspend fun get(videoId: Long): PlaybackProgress?
    fun save(progress: PlaybackProgress)
    fun clear(videoId: Long)
}

@Singleton
internal class SharedPreferencesPlaybackProgressRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PlaybackProgressRepository {

    private val preferences: SharedPreferences by lazy {
        context.getSharedPreferences(FileName, Context.MODE_PRIVATE)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val writeScope = CoroutineScope(SupervisorJob() + ioDispatcher.limitedParallelism(1))

    override fun observeAll(): Flow<List<PlaybackProgress>> = callbackFlow<Unit> {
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

    override suspend fun get(videoId: Long): PlaybackProgress? = withContext(ioDispatcher) {
        readEntries().firstOrNull { it.videoId == videoId }
    }

    override fun save(progress: PlaybackProgress) {
        writeScope.launch {
            val updated = listOf(progress) + readEntries().filterNot { it.videoId == progress.videoId }
            writeEntries(updated.take(MaxEntries))
        }
    }

    override fun clear(videoId: Long) {
        writeScope.launch {
            val current = readEntries()
            val updated = current.filterNot { it.videoId == videoId }
            if (updated.size != current.size) writeEntries(updated)
        }
    }

    private fun readEntries(): List<PlaybackProgress> {
        val raw = preferences.getString(EntriesKey, null)
        if (raw.isNullOrEmpty()) return emptyList()
        return raw.lineSequence().mapNotNull(::decode).toList()
    }

    private fun writeEntries(entries: List<PlaybackProgress>) {
        val editor = preferences.edit()
        if (entries.isEmpty()) {
            editor.remove(EntriesKey)
        } else {
            editor.putString(EntriesKey, entries.joinToString(LineSeparator, transform = ::encode))
        }
        editor.apply()
    }

    private fun encode(progress: PlaybackProgress): String =
        "${progress.videoId}$FieldSeparator${progress.positionMs}$FieldSeparator${progress.durationMs}"

    private fun decode(line: String): PlaybackProgress? {
        val parts = line.split(FieldSeparator)
        if (parts.size != FieldCount) return null
        val videoId = parts[0].toLongOrNull() ?: return null
        val positionMs = parts[1].toLongOrNull() ?: return null
        val durationMs = parts[2].toLongOrNull() ?: return null
        return PlaybackProgress(videoId, positionMs, durationMs)
    }

    private companion object {
        const val FileName = "playback_progress"
        const val EntriesKey = "entries"
        const val LineSeparator = "\n"
        const val FieldSeparator = ","
        const val FieldCount = 3
        const val MaxEntries = 50
    }
}
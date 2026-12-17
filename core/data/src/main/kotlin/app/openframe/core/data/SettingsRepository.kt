// core/data/src/main/kotlin/app/openframe/core/data/SettingsRepository.kt
package app.openframe.core.data
import android.content.Context
import android.content.SharedPreferences
import app.openframe.core.model.UserSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
interface SettingsRepository {
    fun observe(): Flow<UserSettings>
    suspend fun get(): UserSettings
    fun setResumePlayback(enabled: Boolean)
    fun setKeepScreenOn(enabled: Boolean)
}
@Singleton
internal class SharedPreferencesSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : SettingsRepository {
    private val preferences: SharedPreferences by lazy {
        context.getSharedPreferences(FileName, Context.MODE_PRIVATE)
    }
    override fun observe(): Flow<UserSettings> = callbackFlow<Unit> {
        val prefs = preferences
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> trySend(Unit) }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        trySend(Unit)
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
        .conflate()
        .map { read() }
        .distinctUntilChanged()
        .flowOn(ioDispatcher)
    override suspend fun get(): UserSettings = withContext(ioDispatcher) { read() }
    override fun setResumePlayback(enabled: Boolean) {
        preferences.edit().putBoolean(ResumePlaybackKey, enabled).apply()
    }
    override fun setKeepScreenOn(enabled: Boolean) {
        preferences.edit().putBoolean(KeepScreenOnKey, enabled).apply()
    }
    private fun read(): UserSettings = UserSettings(
        resumePlayback = preferences.getBoolean(ResumePlaybackKey, Defaults.resumePlayback),
        keepScreenOn = preferences.getBoolean(KeepScreenOnKey, Defaults.keepScreenOn),
    )
    private companion object {
        const val FileName = "settings"
        const val ResumePlaybackKey = "resume_playback"
        const val KeepScreenOnKey = "keep_screen_on"
        val Defaults = UserSettings()
    }
}

// feature/settings/src/main/kotlin/app/openframe/feature/settings/SettingsViewModel.kt
package app.openframe.feature.settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.openframe.core.data.SettingsRepository
import app.openframe.core.model.UserSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
@HiltViewModel
internal class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    val uiState: StateFlow<UserSettings?> = settingsRepository.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopTimeoutMs), null)
    fun onResumePlaybackChange(enabled: Boolean) {
        settingsRepository.setResumePlayback(enabled)
    }
    fun onKeepScreenOnChange(enabled: Boolean) {
        settingsRepository.setKeepScreenOn(enabled)
    }
    private companion object {
        const val StopTimeoutMs = 5_000L
    }
}
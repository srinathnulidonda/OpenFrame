// feature/settings/src/main/kotlin/app/openframe/feature/settings/SettingsScreen.kt
package app.openframe.feature.settings
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.openframe.core.designsystem.component.OpenFrameListItem
import app.openframe.core.designsystem.component.OpenFrameSectionHeader
import app.openframe.core.designsystem.component.OpenFrameSwitchItem
import app.openframe.core.designsystem.icon.OpenFrameIcons
import app.openframe.core.model.UserSettings
import app.openframe.core.ui.LoadingPane
import app.openframe.core.ui.withTopSpacing
@Composable
internal fun SettingsEntry(
    contentPadding: PaddingValues,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        settings = settings,
        contentPadding = contentPadding,
        onResumePlaybackChange = viewModel::onResumePlaybackChange,
        onKeepScreenOnChange = viewModel::onKeepScreenOnChange,
    )
}
@Composable
internal fun SettingsScreen(
    settings: UserSettings?,
    contentPadding: PaddingValues,
    onResumePlaybackChange: (Boolean) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (settings == null) {
        LoadingPane(modifier.fillMaxSize().padding(contentPadding))
        return
    }
    val context = LocalContext.current
    val versionName = remember(context) { context.appVersionName() }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding.withTopSpacing()),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        OpenFrameSectionHeader(text = stringResource(R.string.settings_playback_section))
        OpenFrameSwitchItem(
            title = stringResource(R.string.settings_resume_title),
            subtitle = stringResource(R.string.settings_resume_subtitle),
            checked = settings.resumePlayback,
            onCheckedChange = onResumePlaybackChange,
        )
        OpenFrameSwitchItem(
            title = stringResource(R.string.settings_keep_screen_on_title),
            subtitle = stringResource(R.string.settings_keep_screen_on_subtitle),
            checked = settings.keepScreenOn,
            onCheckedChange = onKeepScreenOnChange,
        )
        OpenFrameSectionHeader(
            text = stringResource(R.string.settings_about_section),
            modifier = Modifier.padding(top = 16.dp),
        )
        OpenFrameListItem(
            title = stringResource(R.string.settings_about_title),
            subtitle = stringResource(R.string.settings_version, versionName),
            leadingIcon = OpenFrameIcons.Videos,
        )
    }
}
@Suppress("DEPRECATION")
private fun Context.appVersionName(): String =
    try {
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            packageManager.getPackageInfo(packageName, 0)
        }
        info.versionName.orEmpty()
    } catch (e: PackageManager.NameNotFoundException) {
        ""
    }

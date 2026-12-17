// core/ui/src/main/kotlin/app/openframe/core/ui/MediaPermission.kt
package app.openframe.core.ui
import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import app.openframe.core.designsystem.icon.OpenFrameIcons
import app.openframe.core.designsystem.theme.OpenFrameTheme
@Stable
class MediaPermissionState(
    val granted: Boolean,
    val canRequest: Boolean,
    val request: () -> Unit,
    val openSettings: () -> Unit,
)
@Composable
fun rememberMediaPermissionState(): MediaPermissionState {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(context.hasMediaAccess()) }
    var canRequest by remember { mutableStateOf(true) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        granted = context.hasMediaAccess()
        val activity = context.findActivity()
        canRequest = activity != null && MediaPermissions.any {
            ActivityCompat.shouldShowRequestPermissionRationale(activity, it)
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        granted = context.hasMediaAccess()
    }
    return remember(granted, canRequest, launcher, context) {
        MediaPermissionState(
            granted = granted,
            canRequest = canRequest,
            request = { launcher.launch(MediaPermissions) },
            openSettings = { context.openAppSettings() },
        )
    }
}
@Composable
fun MediaPermissionPane(
    permission: MediaPermissionState,
    modifier: Modifier = Modifier,
) {
    StatusPane(
        icon = OpenFrameIcons.VideoLibrary,
        iconTint = OpenFrameTheme.colors.textSecondary,
        title = stringResource(R.string.permission_title),
        message = stringResource(R.string.permission_message),
        modifier = modifier,
        actionLabel = stringResource(
            if (permission.canRequest) R.string.permission_allow else R.string.permission_open_settings,
        ),
        onAction = if (permission.canRequest) permission.request else permission.openSettings,
    )
}
private val MediaPermissions: Array<String> = when {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> arrayOf(
        Manifest.permission.READ_MEDIA_VIDEO,
        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
    )
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(Manifest.permission.READ_MEDIA_VIDEO)
    else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
}
private fun Context.hasMediaAccess(): Boolean =
    MediaPermissions.any {
        ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
    }
private fun Context.openAppSettings() {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", packageName, null),
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        return
    }
}
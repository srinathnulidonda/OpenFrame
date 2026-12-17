// feature/home/src/main/kotlin/app/openframe/feature/home/VideoActionsMenu.kt
package app.openframe.feature.home

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import app.openframe.core.designsystem.component.MoreButton
import app.openframe.core.model.Video

@Composable
internal fun VideoActionsMenu(
    video: Video,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }
    var detailsVisible by remember { mutableStateOf(false) }

    Box(modifier) {
        MoreButton(
            onClick = { menuExpanded = true },
            contentDescription = stringResource(R.string.video_more_options),
        )
        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.video_action_play)) },
                onClick = {
                    menuExpanded = false
                    onPlay()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.video_action_share)) },
                onClick = {
                    menuExpanded = false
                    context.shareVideo(video)
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.video_action_details)) },
                onClick = {
                    menuExpanded = false
                    detailsVisible = true
                },
            )
        }
    }

    if (detailsVisible) {
        VideoDetailsDialog(video = video, onDismiss = { detailsVisible = false })
    }
}

private fun Context.shareVideo(video: Video) {
    val uri = video.uriString.toUri()
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "video/*"
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newRawUri(null, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        startActivity(Intent.createChooser(send, getString(R.string.video_share_title)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, R.string.video_share_failed, Toast.LENGTH_SHORT).show()
    }
}
// feature/playlists/src/main/kotlin/app/openframe/feature/playlists/PlaylistDialogs.kt
package app.openframe.feature.playlists
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.openframe.core.data.PlaylistRepository
import app.openframe.core.designsystem.theme.OpenFrameTheme
import app.openframe.core.model.Video
private val PickerMaxHeight = 360.dp
@Composable
internal fun PlaylistNameDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = OpenFrameTheme.colors
    var name by rememberSaveable { mutableStateOf("") }
    val canConfirm = name.isNotBlank()
    val focusRequester = remember { FocusRequester() }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.raised,
        title = {
            Text(
                text = stringResource(R.string.playlists_new),
                color = colors.text,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            LaunchedEffect(Unit) { focusRequester.requestFocus() }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(PlaylistRepository.MaxNameLength) },
                singleLine = true,
                label = { Text(stringResource(R.string.playlists_name_label)) },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (canConfirm) onConfirm(name) }),
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }, enabled = canConfirm) {
                Text(
                    text = stringResource(R.string.playlists_create),
                    color = if (canConfirm) colors.blueBright else colors.textSecondary,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.playlists_cancel), color = colors.textSecondary)
            }
        },
    )
}
@Composable
internal fun DeletePlaylistDialog(
    name: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = OpenFrameTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.raised,
        title = {
            Text(
                text = stringResource(R.string.playlists_delete_title),
                color = colors.text,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.playlists_delete_message, name),
                color = colors.textSecondary,
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(R.string.playlists_delete), color = colors.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.playlists_cancel), color = colors.textSecondary)
            }
        },
    )
}
@Composable
internal fun VideoPickerDialog(
    library: List<Video>,
    initialSelection: Set<Long>,
    onConfirm: (Set<Long>) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = OpenFrameTheme.colors
    var selection by remember { mutableStateOf(initialSelection) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.raised,
        title = {
            Text(
                text = stringResource(R.string.playlists_add_videos),
                color = colors.text,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            if (library.isEmpty()) {
                Text(
                    text = stringResource(R.string.playlists_picker_empty),
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = PickerMaxHeight)) {
                    items(library, key = { it.id }) { video ->
                        val checked = video.id in selection
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .toggleable(
                                    value = checked,
                                    role = Role.Checkbox,
                                    onValueChange = { selected ->
                                        selection = if (selected) selection + video.id else selection - video.id
                                    },
                                )
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = null,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = colors.blueBright,
                                    uncheckedColor = colors.outlineStrong,
                                    checkmarkColor = colors.background,
                                ),
                            )
                            Text(
                                text = video.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.text,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selection) }) {
                Text(text = stringResource(R.string.playlists_save), color = colors.blueBright)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.playlists_cancel), color = colors.textSecondary)
            }
        },
    )
}

// app/src/main/kotlin/app/openframe/layout/ComingSoonPane.kt
package app.openframe.layout

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import app.openframe.R
import app.openframe.core.designsystem.theme.OpenFrameTheme
import app.openframe.core.ui.StatusPane

@Composable
internal fun ComingSoonPane(
    name: String,
    icon: ImageVector,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    StatusPane(
        icon = icon,
        iconTint = OpenFrameTheme.colors.textSecondary,
        title = stringResource(R.string.coming_soon_title, name),
        message = stringResource(R.string.coming_soon_message),
        modifier = modifier.fillMaxSize().padding(contentPadding),
    )
}
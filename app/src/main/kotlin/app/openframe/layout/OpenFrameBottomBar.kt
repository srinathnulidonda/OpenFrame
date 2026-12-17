// app/src/main/kotlin/app/openframe/layout/OpenFrameBottomBar.kt
package app.openframe.layout

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.openframe.core.designsystem.component.OpenFrameNavigationBar
import app.openframe.core.designsystem.component.OpenFrameNavigationBarItem

@Composable
internal fun OpenFrameBottomBar(
    selected: TopLevelDestination,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    OpenFrameNavigationBar(
        selectedIndex = selected.ordinal,
        itemCount = TopLevelDestination.entries.size,
        modifier = modifier.windowInsetsPadding(
            WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
        ),
    ) {
        TopLevelDestination.entries.forEach { destination ->
            OpenFrameNavigationBarItem(
                selected = destination == selected,
                onClick = { onSelect(destination) },
                icon = destination.icon,
                label = stringResource(destination.labelRes),
            )
        }
    }
}
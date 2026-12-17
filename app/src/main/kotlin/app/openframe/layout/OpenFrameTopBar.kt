// app/src/main/kotlin/app/openframe/layout/OpenFrameTopBar.kt
package app.openframe.layout

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.openframe.R
import app.openframe.core.designsystem.component.OpenFrameIconButton
import app.openframe.core.designsystem.icon.OpenFrameIcons
import app.openframe.core.designsystem.theme.OpenFrameTheme

internal val OpenFrameTopBarHeight = 60.dp

private val FadeHeight = 12.dp
private val LogoStartPadding = 28.dp
private val SecondaryStartPadding = 8.dp

@Composable
internal fun OpenFrameTopBar(
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TopBarContainer(modifier = modifier, startPadding = LogoStartPadding) {
        Image(
            painter = painterResource(R.drawable.ic_openframe_logo),
            contentDescription = stringResource(R.string.app_name),
            contentScale = ContentScale.Fit,
            alignment = Alignment.CenterStart,
            modifier = Modifier.height(28.dp),
        )
        Spacer(Modifier.weight(1f))
        OpenFrameIconButton(
            icon = OpenFrameIcons.Search,
            contentDescription = stringResource(R.string.action_search),
            onClick = onSearchClick,
        )
        OpenFrameIconButton(
            icon = OpenFrameIcons.MoreVertical,
            contentDescription = stringResource(R.string.nav_settings),
            onClick = onSettingsClick,
        )
    }
}

@Composable
internal fun OpenFrameSecondaryTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TopBarContainer(modifier = modifier, startPadding = SecondaryStartPadding) {
        OpenFrameIconButton(
            icon = OpenFrameIcons.ArrowBack,
            contentDescription = stringResource(R.string.action_back),
            onClick = onBack,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = OpenFrameTheme.colors.text,
        )
    }
}

@Composable
private fun TopBarContainer(
    startPadding: Dp,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = OpenFrameTheme.colors
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.background)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .height(OpenFrameTopBarHeight)
                .padding(start = startPadding, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            content = content,
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(FadeHeight)
                .background(Brush.verticalGradient(listOf(colors.background, Color.Transparent))),
        )
    }
}
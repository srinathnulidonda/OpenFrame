// feature/home/src/main/kotlin/app/openframe/feature/home/HomeScreen.kt
package app.openframe.feature.home
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.openframe.core.designsystem.icon.OpenFrameIcons
import app.openframe.core.designsystem.theme.OpenFrameTheme
import app.openframe.core.ui.LoadingPane
import app.openframe.core.ui.MediaPermissionPane
import app.openframe.core.ui.MediaPermissionState
import app.openframe.core.ui.StatusPane
import app.openframe.core.ui.rememberMediaPermissionState
import app.openframe.core.ui.R as UiR
@Composable
internal fun HomeEntry(
    contentPadding: PaddingValues,
    onVideoClick: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val permission = rememberMediaPermissionState()
    LaunchedEffect(permission.granted) {
        viewModel.onAccessChanged(permission.granted)
    }
    HomeScreen(
        state = state,
        contentPadding = contentPadding,
        permission = permission,
        onVideoClick = onVideoClick,
        onRetry = viewModel::onRetry,
    )
}
@Composable
internal fun HomeScreen(
    state: HomeUiState,
    contentPadding: PaddingValues,
    permission: MediaPermissionState,
    onVideoClick: (Long) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenFrameTheme.colors
    val paneModifier = modifier.fillMaxSize().padding(contentPadding)
    when (state) {
        HomeUiState.Loading -> LoadingPane(paneModifier)
        HomeUiState.PermissionRequired -> MediaPermissionPane(permission, paneModifier)
        HomeUiState.Empty -> StatusPane(
            icon = OpenFrameIcons.VideoLibrary,
            iconTint = colors.textSecondary,
            title = stringResource(R.string.empty_title),
            message = stringResource(R.string.empty_message),
            modifier = paneModifier,
        )
        HomeUiState.LoadFailed -> StatusPane(
            icon = OpenFrameIcons.VideoLibrary,
            iconTint = colors.error,
            title = stringResource(R.string.load_failed_title),
            message = stringResource(R.string.load_failed_message),
            modifier = paneModifier,
            actionLabel = stringResource(UiR.string.action_retry),
            onAction = onRetry,
        )
        is HomeUiState.Content -> HomeContent(
            content = state,
            contentPadding = contentPadding,
            onVideoClick = onVideoClick,
            modifier = modifier,
        )
    }
}
// app/src/main/kotlin/app/openframe/layout/OpenFrameScaffold.kt
package app.openframe.layout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.toRoute
import app.openframe.R
import app.openframe.core.designsystem.component.OpenFrameNavigationBarClearance
import app.openframe.core.designsystem.theme.OpenFrameTheme
import app.openframe.feature.folders.FolderRoute
import app.openframe.feature.playlists.PlaylistRoute
import app.openframe.feature.settings.SettingsRoute
@Composable
internal fun OpenFrameScaffold(
    navController: NavController,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val current = TopLevelDestination.entries.firstOrNull { destination?.hasRoute(it.route::class) == true }
    val settingsTitle = stringResource(R.string.nav_settings)
    val searchTitle = stringResource(R.string.action_search)
    val secondaryTitle = when {
        destination?.hasRoute(SettingsRoute::class) == true -> settingsTitle
        destination?.hasRoute(SearchRoute::class) == true -> searchTitle
        destination?.hasRoute(FolderRoute::class) == true -> backStackEntry?.toRoute<FolderRoute>()?.name
        destination?.hasRoute(PlaylistRoute::class) == true -> backStackEntry?.toRoute<PlaylistRoute>()?.name
        else -> null
    }
    val colors = OpenFrameTheme.colors
    val layoutDirection = LocalLayoutDirection.current
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val contentPadding = PaddingValues.Absolute(
        left = insets.calculateLeftPadding(layoutDirection),
        top = insets.calculateTopPadding() + OpenFrameTopBarHeight,
        right = insets.calculateRightPadding(layoutDirection),
        bottom = insets.calculateBottomPadding() + OpenFrameNavigationBarClearance,
    )
    Box(modifier.fillMaxSize().background(colors.background)) {
        content(contentPadding)
        when {
            current != null -> {
                OpenFrameTopBar(
                    onSearchClick = { navController.navigate(SearchRoute) { launchSingleTop = true } },
                    onSettingsClick = { navController.navigate(SettingsRoute) { launchSingleTop = true } },
                    modifier = Modifier.align(Alignment.TopCenter),
                )
                BottomBarFade(Modifier.align(Alignment.BottomCenter))
                OpenFrameBottomBar(
                    selected = current,
                    onSelect = { navController.navigateToTopLevel(it) },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
            secondaryTitle != null -> OpenFrameSecondaryTopBar(
                title = secondaryTitle,
                onBack = { navController.popBackStack() },
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}
private fun NavController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
// feature/home/src/main/kotlin/app/openframe/feature/home/HomeNavigation.kt
package app.openframe.feature.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

fun NavGraphBuilder.homeScreen(
    contentPadding: PaddingValues,
    onVideoClick: (Long) -> Unit,
) {
    composable<HomeRoute> {
        HomeEntry(contentPadding = contentPadding, onVideoClick = onVideoClick)
    }
}
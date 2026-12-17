// feature/player/src/main/kotlin/app/openframe/feature/player/PlayerNavigation.kt
package app.openframe.feature.player

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

internal const val PlayerVideoIdKey = "videoId"

@Serializable
data class PlayerRoute(val videoId: Long)

fun NavController.navigateToPlayer(videoId: Long) {
    navigate(PlayerRoute(videoId)) { launchSingleTop = true }
}

fun NavGraphBuilder.playerScreen(onBack: () -> Unit) {
    composable<PlayerRoute> {
        PlayerEntry(onBack = onBack)
    }
}
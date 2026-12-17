// feature/settings/src/main/kotlin/app/openframe/feature/settings/SettingsNavigation.kt
package app.openframe.feature.settings
import androidx.compose.foundation.layout.PaddingValues
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
@Serializable
data object SettingsRoute
fun NavGraphBuilder.settingsScreen(contentPadding: PaddingValues) {
    composable<SettingsRoute> {
        SettingsEntry(contentPadding = contentPadding)
    }
}

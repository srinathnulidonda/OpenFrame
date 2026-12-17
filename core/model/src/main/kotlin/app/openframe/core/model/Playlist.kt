// core/model/src/main/kotlin/app/openframe/core/model/Playlist.kt
package app.openframe.core.model
data class Playlist(
    val id: Long,
    val name: String,
    val videoIds: List<Long>,
)
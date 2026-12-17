// core/model/src/main/kotlin/app/openframe/core/model/Video.kt
package app.openframe.core.model
data class Video(
    val id: Long,
    val uriString: String,
    val title: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val width: Int,
    val height: Int,
    val dateAddedSeconds: Long,
    val folderId: Long = 0L,
    val folderName: String = "",
)
// feature/folders/src/main/kotlin/app/openframe/feature/folders/VideoFolder.kt
package app.openframe.feature.folders
import app.openframe.core.model.Video
internal data class VideoFolder(
    val id: Long,
    val name: String,
    val videoCount: Int,
    val totalSizeBytes: Long,
)
internal fun List<Video>.toFolders(): List<VideoFolder> =
    groupBy { it.folderId }
        .map { (id, videos) ->
            VideoFolder(
                id = id,
                name = videos.first().folderName,
                videoCount = videos.size,
                totalSizeBytes = videos.sumOf { it.sizeBytes },
            )
        }
        .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
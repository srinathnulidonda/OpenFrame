// feature/folders/src/test/kotlin/app/openframe/feature/folders/VideoFolderTest.kt
package app.openframe.feature.folders
import app.openframe.core.model.Video
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
class VideoFolderTest {
    @Test
    fun `groups videos by folder and sums their sizes`() {
        val folders = listOf(
            video(1, folderId = 10, folderName = "Movies", sizeBytes = 100),
            video(2, folderId = 20, folderName = "Camera", sizeBytes = 50),
            video(3, folderId = 10, folderName = "Movies", sizeBytes = 300),
        ).toFolders()
        val movies = folders.first { it.id == 10L }
        assertEquals(2, folders.size)
        assertEquals(2, movies.videoCount)
        assertEquals(400L, movies.totalSizeBytes)
    }
    @Test
    fun `sorts folders by name ignoring case`() {
        val folders = listOf(
            video(1, folderId = 1, folderName = "movies"),
            video(2, folderId = 2, folderName = "Camera"),
            video(3, folderId = 3, folderName = "Downloads"),
        ).toFolders()
        assertEquals(listOf("Camera", "Downloads", "movies"), folders.map { it.name })
    }
    @Test
    fun `returns no folders when there are no videos`() {
        assertTrue(emptyList<Video>().toFolders().isEmpty())
    }
    private fun video(
        id: Long,
        folderId: Long,
        folderName: String,
        sizeBytes: Long = 1L,
    ) = Video(
        id = id,
        uriString = "content://media/external/video/media/$id",
        title = "Video $id",
        durationMs = 1_000L,
        sizeBytes = sizeBytes,
        width = 1920,
        height = 1080,
        dateAddedSeconds = 1L,
        folderId = folderId,
        folderName = folderName,
    )
}
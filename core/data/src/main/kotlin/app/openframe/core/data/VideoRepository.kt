// core/data/src/main/kotlin/app/openframe/core/data/VideoRepository.kt
package app.openframe.core.data

import app.openframe.core.model.Video
import javax.inject.Inject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

interface VideoRepository {
    fun observeVideos(): Flow<List<Video>>

    suspend fun getVideo(id: Long): Video?
}

internal class DefaultVideoRepository @Inject constructor(
    private val mediaStoreSource: MediaStoreSource,
) : VideoRepository {

    @OptIn(FlowPreview::class)
    override fun observeVideos(): Flow<List<Video>> = flow {
        var isFirstChange = true
        emitAll(
            mediaStoreSource
                .observeChanges()
                .debounce {
                    if (isFirstChange) {
                        isFirstChange = false
                        0L
                    } else {
                        ChangeDebounceMs
                    }
                }
                .map { mediaStoreSource.queryAll() },
        )
    }.distinctUntilChanged()

    override suspend fun getVideo(id: Long): Video? = mediaStoreSource.queryById(id)

    private companion object {
        const val ChangeDebounceMs = 300L
    }
}
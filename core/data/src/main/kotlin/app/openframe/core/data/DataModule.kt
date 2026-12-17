// core/data/src/main/kotlin/app/openframe/core/data/DataModule.kt
package app.openframe.core.data
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class IoDispatcher
@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {
    @Binds
    @Singleton
    abstract fun bindVideoRepository(impl: DefaultVideoRepository): VideoRepository
    @Binds
    @Singleton
    abstract fun bindPlaybackProgressRepository(
        impl: SharedPreferencesPlaybackProgressRepository,
    ): PlaybackProgressRepository
    @Binds
    @Singleton
    abstract fun bindPlaylistRepository(impl: SharedPreferencesPlaylistRepository): PlaylistRepository
    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SharedPreferencesSettingsRepository): SettingsRepository
    companion object {
        @Provides
        @IoDispatcher
        fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
    }
}

// core/playback/src/main/kotlin/app/openframe/core/playback/PlayerFactory.kt
package app.openframe.core.playback

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject

interface PlayerFactory {
    fun create(): OpenFramePlayer
}

internal class Media3PlayerFactory @Inject constructor(
    @ApplicationContext private val context: Context,
) : PlayerFactory {

    override fun create(): OpenFramePlayer = Media3OpenFramePlayer(context)
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class PlaybackModule {

    @Binds
    abstract fun bindPlayerFactory(impl: Media3PlayerFactory): PlayerFactory
}

// app/src/main/kotlin/app/openframe/OpenFrameApplication.kt
package app.openframe

import android.app.Application
import app.openframe.core.ui.addVideoThumbnailSupport
import coil.ImageLoader
import coil.ImageLoaderFactory
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class OpenFrameApplication : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .apply { addVideoThumbnailSupport() }
            .build()
}
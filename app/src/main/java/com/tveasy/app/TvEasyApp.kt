package com.tveasy.app

import android.app.Application
import android.content.ComponentCallbacks2
import android.graphics.Bitmap
import coil.Coil
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.tveasy.app.data.ChannelRepository
import com.tveasy.app.data.PpvApiClient
import com.tveasy.app.data.PrefsManager
import com.tveasy.app.data.SweetFoxApiClient
import com.tveasy.app.data.TvEasyDatabase
import com.tveasy.app.network.NetworkModule
import com.tveasy.app.update.AppUpdater
import com.tveasy.app.util.DeviceUtils
import com.tveasy.app.util.ThemeHelper

class TvEasyApp : Application(), ImageLoaderFactory {

    lateinit var prefs: PrefsManager
        private set
    lateinit var database: TvEasyDatabase
        private set
    lateinit var network: NetworkModule
        private set
    lateinit var repository: ChannelRepository
        private set
    lateinit var ppvClient: PpvApiClient
        private set
    lateinit var sweetFoxClient: SweetFoxApiClient
        private set
    lateinit var updater: AppUpdater
        private set

    override fun onCreate() {
        super.onCreate()
        prefs = PrefsManager(this)
        ThemeHelper.apply(prefs.themeMode)
        database = TvEasyDatabase(this)
        network = NetworkModule(prefs)
        repository = ChannelRepository(this, database, prefs, network)
        ppvClient = PpvApiClient(network, prefs)
        sweetFoxClient = SweetFoxApiClient(network, prefs)
        updater = AppUpdater(this, network, prefs)
        AppUpdater.cleanupInstalledUpdates(this, prefs, BuildConfig.VERSION_NAME)
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW ||
            level == ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN
        ) {
            clearCoilMemoryCache()
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        clearCoilMemoryCache()
    }

    /** Frees UI bitmap cache before launching heavy native video or WebView screens on 1GB TVs. */
    fun releaseUiMemoryForPlayback() {
        if (DeviceUtils.isLowRamModeActive(this, prefs) || DeviceUtils.isTv(this)) {
            clearCoilMemoryCache()
        }
    }

    private fun clearCoilMemoryCache() {
        try {
            Coil.imageLoader(this).memoryCache?.clear()
        } catch (_: Throwable) {
            // Safe cleanup
        }
    }

    override fun newImageLoader(): ImageLoader {
        val lowRam = DeviceUtils.isLowRamModeActive(this, prefs)
        val isTv = DeviceUtils.isTv(this)
        return ImageLoader.Builder(this)
            .okHttpClient { network.okHttpClient() }
            .bitmapConfig(Bitmap.Config.RGB_565)
            .allowRgb565(true)
            .allowHardware(false) // Safer on Android 8.0 low-end GPUs
            .crossfade(!isTv && !lowRam)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(if (lowRam) 0.04 else 0.12)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("coil_logos"))
                    .maxSizeBytes(15L * 1024L * 1024L) // 15 MB cap for 8GB storage TVs
                    .build()
            }
            .build()
    }
}

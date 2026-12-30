package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.soloprono.auratv.core.network.AssetCacheManager

class AuraTvApplication : Application(), ImageLoaderFactory {

    lateinit var assetCacheManager: AssetCacheManager
        private set

    override fun onCreate() {
        super.onCreate()
        assetCacheManager = AssetCacheManager(this)
    }

    override fun newImageLoader(): ImageLoader {
        return assetCacheManager.buildLowRamImageLoader()
    }
}

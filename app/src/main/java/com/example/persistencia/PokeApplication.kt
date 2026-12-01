package com.example.persistencia

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory

class PokeApplication : Application(), ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .respectCacheHeaders(false)
            .build()
}

package com.example

import android.app.Application
import org.osmdroid.config.Configuration
import java.io.File

class TetouanTourismApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Keep osmdroid tile cache strictly in app-internal storage (zero storage permissions needed).
        val osmBase = File(filesDir, "osmdroid").apply { mkdirs() }
        val tileCache = File(osmBase, "tiles").apply { mkdirs() }
        Configuration.getInstance().apply {
            userAgentValue = "$packageName/1.0"
            osmdroidBasePath = osmBase
            osmdroidTileCache = tileCache
            tileFileSystemCacheMaxBytes = 250L * 1024L * 1024L
            tileFileSystemCacheTrimBytes = 200L * 1024L * 1024L
        }
    }
}

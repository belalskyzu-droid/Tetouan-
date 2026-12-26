package com.example.data.offline

import android.content.Context
import com.example.core.PreferencesStore
import com.example.data.local.CachedPlaceEntity
import com.example.data.local.CachedReviewEntity
import com.example.data.local.TetouanDao
import com.example.data.model.Place
import com.example.data.model.Review
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.tan

data class TileCoord(val z: Int, val x: Int, val y: Int)

data class OfflineDownloadState(
    val isDownloading: Boolean = false,
    val downloadedTiles: Int = 0,
    val totalTiles: Int = 0,
    val bytesDownloaded: Long = 0L,
    val errorMessage: String? = null,
    val completedNow: Boolean = false
) {
    val progress: Float
        get() = if (totalTiles <= 0) 0f else (downloadedTiles.toFloat() / totalTiles.toFloat()).coerceIn(0f, 1f)
}

/**
 * Downloads real OpenStreetMap tiles for Tetouan and the coastal corridor into osmdroid's
 * internal tile cache so MapView renders seamlessly without an internet connection, and persists
 * the full tourist guide + published reviews in Room.
 */
class OfflinePackManager(
    private val context: Context,
    private val dao: TetouanDao,
    private val prefs: PreferencesStore
) {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val tilesRootDir: File
        get() = File(context.filesDir, "osmdroid/tiles/Mapnik").apply { mkdirs() }

    private val _state = MutableStateFlow(OfflineDownloadState())
    val state: StateFlow<OfflineDownloadState> = _state.asStateFlow()

    @Volatile
    private var cancelRequested = false

    fun cancelDownload() {
        cancelRequested = true
    }

    fun clearTransientStatus() {
        _state.value = _state.value.copy(errorMessage = null, completedNow = false)
    }

    suspend fun downloadFullTetouanPack(
        places: List<Place>,
        reviews: List<Review>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        cancelRequested = false
        val tiles = buildTetouanTilePlan()
        _state.value = OfflineDownloadState(
            isDownloading = true,
            downloadedTiles = 0,
            totalTiles = tiles.size,
            bytesDownloaded = 0L
        )
        try {
            // 1. Persist guide places and published reviews in Room for instant offline access.
            val now = System.currentTimeMillis()
            dao.clearPlaces()
            dao.insertPlaces(places.filter { it.id.isNotBlank() }.map { CachedPlaceEntity.fromDomain(it, now) })
            dao.clearReviews()
            dao.insertReviews(reviews.filter { it.id.isNotBlank() }.map { CachedReviewEntity.fromDomain(it, now) })

            // 2. Download real OpenStreetMap tiles into osmdroid's Mapnik directory layout.
            var savedTiles = 0
            var totalBytes = 0L
            for ((index, tile) in tiles.withIndex()) {
                if (cancelRequested) {
                    _state.value = OfflineDownloadState(isDownloading = false)
                    return@withContext Result.failure(CancellationException("Download cancelled"))
                }
                val tileFile = File(tilesRootDir, "${tile.z}/${tile.x}/${tile.y}.png")
                if (tileFile.exists() && tileFile.length() > 100L) {
                    savedTiles++
                    totalBytes += tileFile.length()
                } else {
                    val bytes = fetchTileBytes(tile)
                    if (bytes != null && bytes.size > 100) {
                        tileFile.parentFile?.mkdirs()
                        tileFile.writeBytes(bytes)
                        savedTiles++
                        totalBytes += bytes.size.toLong()
                    }
                }
                _state.value = OfflineDownloadState(
                    isDownloading = true,
                    downloadedTiles = index + 1,
                    totalTiles = tiles.size,
                    bytesDownloaded = totalBytes
                )
            }

            prefs.saveOfflinePackMeta(
                tileCount = savedTiles,
                placesCount = places.size,
                bytes = totalBytes,
                updatedAtMs = System.currentTimeMillis()
            )
            _state.value = OfflineDownloadState(
                isDownloading = false,
                downloadedTiles = savedTiles,
                totalTiles = tiles.size,
                bytesDownloaded = totalBytes,
                completedNow = true
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            _state.value = OfflineDownloadState(isDownloading = false)
            throw e
        } catch (e: Exception) {
            _state.value = OfflineDownloadState(
                isDownloading = false,
                errorMessage = e.localizedMessage ?: "Offline download failed"
            )
            Result.failure(e)
        }
    }

    suspend fun deleteOfflinePack(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            cancelRequested = true
            if (tilesRootDir.exists()) {
                tilesRootDir.deleteRecursively()
            }
            prefs.clearOfflinePackMeta()
            _state.value = OfflineDownloadState()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun fetchTileBytes(tile: TileCoord): ByteArray? {
        val url = "https://tile.openstreetmap.org/${tile.z}/${tile.x}/${tile.y}.png"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "${context.packageName}/1.0 (Tetouan Tourism Offline Guide)")
            .build()
        return runCatching {
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) response.body?.bytes() else null
            }
        }.getOrNull()
    }

    private fun buildTetouanTilePlan(): List<TileCoord> {
        val result = mutableListOf<TileCoord>()
        // Zoom 11: Full regional province overview (Fnideq/Belyounech to Stehat/Talassemtane)
        result += tilesForBounds(35.15, -5.52, 35.93, -4.82, 11)
        // Zoom 12: Regional overview covering Tetouan, Martil, M'diq, and Cabo Negro
        result += tilesForBounds(35.54, -5.42, 35.71, -5.25, 12)
        // Zoom 13: Tetouan & Martil corridor
        result += tilesForBounds(35.55, -5.40, 35.63, -5.26, 13)
        // Zoom 14: Full Tetouan urban city
        result += tilesForBounds(35.555, -5.398, 35.595, -5.335, 14)
        // Zoom 15: Detailed street & alley level for Old Medina and Ensanche
        result += tilesForBounds(35.564, -5.382, 35.580, -5.356, 15)
        return result.distinct()
    }

    private fun tilesForBounds(
        minLat: Double,
        minLon: Double,
        maxLat: Double,
        maxLon: Double,
        zoom: Int
    ): List<TileCoord> {
        val xMin = lonToTileX(minLon, zoom)
        val xMax = lonToTileX(maxLon, zoom)
        val yMin = latToTileY(maxLat, zoom)
        val yMax = latToTileY(minLat, zoom)
        val list = mutableListOf<TileCoord>()
        for (x in xMin..xMax) {
            for (y in yMin..yMax) {
                list += TileCoord(zoom, x, y)
            }
        }
        return list
    }

    private fun lonToTileX(lon: Double, zoom: Int): Int =
        floor((lon + 180.0) / 360.0 * 2.0.pow(zoom)).toInt()

    private fun latToTileY(lat: Double, zoom: Int): Int {
        val latRad = Math.toRadians(lat)
        return floor((1.0 - ln(tan(latRad) + 1.0 / kotlin.math.cos(latRad)) / Math.PI) / 2.0 * 2.0.pow(zoom)).toInt()
    }
}

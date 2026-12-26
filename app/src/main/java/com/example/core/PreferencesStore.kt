package com.example.core

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tetouanDataStore by preferencesDataStore(name = "tetouan_prefs")

data class OfflinePrefsSnapshot(
    val language: AppLanguage = AppLanguage.AR,
    val forceOfflineMode: Boolean = false,
    val offlinePackUpdatedAtMs: Long = 0L,
    val offlineTileCount: Int = 0,
    val offlinePlacesCount: Int = 0,
    val offlineBytes: Long = 0L,
    val cachedTotalVisits: Long = 0L,
    val cachedUniqueVisitors: Long = 0L
) {
    val hasPack: Boolean get() = offlinePlacesCount > 0 && offlinePackUpdatedAtMs > 0L
}

class PreferencesStore(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val FORCE_OFFLINE = booleanPreferencesKey("force_offline_mode")
        val PACK_UPDATED_AT = longPreferencesKey("offline_pack_updated_at")
        val PACK_TILES = intPreferencesKey("offline_pack_tiles")
        val PACK_PLACES = intPreferencesKey("offline_pack_places")
        val PACK_BYTES = longPreferencesKey("offline_pack_bytes")
        val TOTAL_VISITS = longPreferencesKey("cached_total_visits")
        val UNIQUE_VISITORS = longPreferencesKey("cached_unique_visitors")
    }

    val snapshotFlow: Flow<OfflinePrefsSnapshot> = context.tetouanDataStore.data.map { prefs ->
        OfflinePrefsSnapshot(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            forceOfflineMode = prefs[Keys.FORCE_OFFLINE] ?: false,
            offlinePackUpdatedAtMs = prefs[Keys.PACK_UPDATED_AT] ?: 0L,
            offlineTileCount = prefs[Keys.PACK_TILES] ?: 0,
            offlinePlacesCount = prefs[Keys.PACK_PLACES] ?: 0,
            offlineBytes = prefs[Keys.PACK_BYTES] ?: 0L,
            cachedTotalVisits = prefs[Keys.TOTAL_VISITS] ?: 0L,
            cachedUniqueVisitors = prefs[Keys.UNIQUE_VISITORS] ?: 0L
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.tetouanDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setForceOfflineMode(enabled: Boolean) {
        context.tetouanDataStore.edit { it[Keys.FORCE_OFFLINE] = enabled }
    }

    suspend fun saveOfflinePackMeta(tileCount: Int, placesCount: Int, bytes: Long, updatedAtMs: Long) {
        context.tetouanDataStore.edit {
            it[Keys.PACK_TILES] = tileCount
            it[Keys.PACK_PLACES] = placesCount
            it[Keys.PACK_BYTES] = bytes
            it[Keys.PACK_UPDATED_AT] = updatedAtMs
        }
    }

    suspend fun clearOfflinePackMeta() {
        context.tetouanDataStore.edit {
            it[Keys.PACK_TILES] = 0
            it[Keys.PACK_PLACES] = 0
            it[Keys.PACK_BYTES] = 0L
            it[Keys.PACK_UPDATED_AT] = 0L
            it[Keys.FORCE_OFFLINE] = false
        }
    }

    suspend fun saveVisitorStatsCache(totalVisits: Long, uniqueVisitors: Long) {
        context.tetouanDataStore.edit {
            it[Keys.TOTAL_VISITS] = totalVisits
            it[Keys.UNIQUE_VISITORS] = uniqueVisitors
        }
    }
}

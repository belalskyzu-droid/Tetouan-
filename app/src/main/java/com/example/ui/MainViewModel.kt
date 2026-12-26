package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppLanguage
import com.example.core.ConnectivityMonitor
import com.example.core.OfflinePrefsSnapshot
import com.example.core.PreferencesStore
import com.example.core.stringsFor
import com.example.data.model.AppRating
import com.example.data.model.AppRatingStats
import com.example.data.model.AppStats
import com.example.data.model.PartnerPlan
import com.example.data.model.Place
import com.example.data.model.PlaceCategory
import com.example.data.model.PlaceRatingStats
import com.example.data.model.Review
import com.example.data.model.UserProfile
import com.example.data.model.VerifiedTetouanData
import com.example.data.offline.OfflineDownloadState
import com.example.data.offline.OfflinePackManager
import com.example.data.repository.TetouanRepository
import com.example.data.repository.unwrapFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UserCoords(val lat: Double, val lon: Double)

class MainViewModel(
    private val repository: TetouanRepository,
    private val preferencesStore: PreferencesStore,
    private val connectivityMonitor: ConnectivityMonitor,
    private val offlinePackManager: OfflinePackManager,
    val currentUserId: String
) : ViewModel() {

    val isOnline: StateFlow<Boolean> = connectivityMonitor.isOnline

    val prefs: StateFlow<OfflinePrefsSnapshot> = preferencesStore.snapshotFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = OfflinePrefsSnapshot()
        )

    val offlineDownloadState: StateFlow<OfflineDownloadState> = offlinePackManager.state

    private val _selectedCategory = MutableStateFlow<PlaceCategory?>(null)
    val selectedCategory: StateFlow<PlaceCategory?> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _userLocation = MutableStateFlow<UserCoords?>(null)
    val userLocation: StateFlow<UserCoords?> = _userLocation.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _adminUsers = MutableStateFlow<List<UserProfile>>(emptyList())
    val adminUsers: StateFlow<List<UserProfile>> = _adminUsers.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _remotePlaces = MutableStateFlow<List<Place>>(emptyList())
    private val _remoteReviews = MutableStateFlow<List<Review>>(emptyList())
    private val _remoteFavorites = MutableStateFlow<Set<String>>(emptySet())
    private val _partnerPlans = MutableStateFlow<List<PartnerPlan>>(VerifiedTetouanData.defaultPartnerPlans)
    private val _appRatings = MutableStateFlow<List<AppRating>>(emptyList())
    private val _remoteAppStats = MutableStateFlow<AppStats?>(null)

    val cachedPlaces: StateFlow<List<Place>> = repository.observeCachedPlaces()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), VerifiedTetouanData.places)

    private val cachedReviews: StateFlow<List<Review>> = repository.observeCachedReviews()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val cachedFavorites: StateFlow<Set<String>> = repository.observeCachedFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val isOfflineEffective: StateFlow<Boolean> = combine(isOnline, prefs) { online, p ->
        !online || p.forceOfflineMode
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val places: StateFlow<List<Place>> = combine(_remotePlaces, cachedPlaces, isOfflineEffective) { remote, cached, offline ->
        val merged = if (offline || remote.isEmpty()) {
            cached
        } else {
            val byId = LinkedHashMap<String, Place>()
            cached.forEach { if (it.id.isNotBlank()) byId[it.id] = it }
            remote.forEach { if (it.id.isNotBlank()) byId[it.id] = it }
            byId.values.toList()
        }
        merged.ifEmpty { VerifiedTetouanData.places }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), VerifiedTetouanData.places)

    val reviews: StateFlow<List<Review>> = combine(_remoteReviews, cachedReviews, isOfflineEffective) { remote, cached, offline ->
        if (offline) cached else remote.ifEmpty { cached }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val ratingStatsByPlace: StateFlow<Map<String, PlaceRatingStats>> = combine(reviews) { arr ->
        val list = arr.first()
        list.groupBy { it.placeId }.mapValues { (_, placeReviews) ->
            val avg = placeReviews.map { it.stars }.average()
            val dist = (1..5).associateWith { star -> placeReviews.count { it.stars == star } }
            PlaceRatingStats(average = avg, count = placeReviews.size, distribution = dist)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val favorites: StateFlow<Set<String>> = combine(_remoteFavorites, cachedFavorites, isOfflineEffective) { remote, cached, offline ->
        if (offline) cached else remote.ifEmpty { cached }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val partnerPlans: StateFlow<List<PartnerPlan>> = _partnerPlans.asStateFlow()

    val appRatings: StateFlow<List<AppRating>> = _appRatings.asStateFlow()

    val appRatingStats: StateFlow<AppRatingStats> = combine(_appRatings) { arr ->
        val list = arr.first()
        if (list.isEmpty()) {
            AppRatingStats()
        } else {
            val avg = list.map { it.stars }.average()
            val dist = (1..5).associateWith { star -> list.count { it.stars == star } }
            AppRatingStats(average = avg, count = list.size, distribution = dist)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppRatingStats())

    val currentUserAppRating: StateFlow<AppRating?> = combine(_appRatings) { arr ->
        arr.first().firstOrNull { it.userId == currentUserId || it.id == currentUserId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val appStats: StateFlow<AppStats> = combine(_remoteAppStats, prefs) { remote, p ->
        val total = maxOf(remote?.totalVisits ?: 0L, p.cachedTotalVisits)
        val unique = maxOf(remote?.uniqueVisitors ?: 0L, p.cachedUniqueVisitors)
        AppStats(id = "public", totalVisits = total, uniqueVisitors = unique, updatedAt = remote?.updatedAt)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppStats())

    init {
        viewModelScope.launch {
            repository.ensureLocalSeedLoaded()
            repository.upsertUserProfile(prefs.value.language)
            _isAdmin.value = repository.checkIsAdmin()
        }
        viewModelScope.launch {
            repository.observeRemotePlaces()
                .catch { error ->
                    val fsErr = error.unwrapFirestoreException()
                    if (fsErr == null && error is CancellationException) throw error
                    Log.w(TAG, "Places remote stream fallback to cache: ${fsErr?.message ?: error.message}")
                }
                .collect { _remotePlaces.value = it }
        }
        viewModelScope.launch {
            repository.observeRemoteReviews()
                .catch { error ->
                    val fsErr = error.unwrapFirestoreException()
                    if (fsErr == null && error is CancellationException) throw error
                    Log.w(TAG, "Reviews remote stream fallback to cache: ${fsErr?.message ?: error.message}")
                }
                .collect { _remoteReviews.value = it }
        }
        viewModelScope.launch {
            repository.observeFavorites(currentUserId)
                .catch { error ->
                    val fsErr = error.unwrapFirestoreException()
                    if (fsErr == null && error is CancellationException) throw error
                    Log.w(TAG, "Favorites remote stream fallback to cache: ${fsErr?.message ?: error.message}")
                }
                .collect { _remoteFavorites.value = it }
        }
        viewModelScope.launch {
            repository.observePartnerPlans()
                .catch { error ->
                    val fsErr = error.unwrapFirestoreException()
                    if (fsErr == null && error is CancellationException) throw error
                    Log.w(TAG, "Partner plans stream fallback to default: ${fsErr?.message ?: error.message}")
                }
                .collect { if (it.isNotEmpty()) _partnerPlans.value = it }
        }
        viewModelScope.launch {
            repository.observeAppRatings()
                .catch { error ->
                    val fsErr = error.unwrapFirestoreException()
                    if (fsErr == null && error is CancellationException) throw error
                    Log.w(TAG, "App ratings stream error: ${fsErr?.message ?: error.message}")
                }
                .collect { _appRatings.value = it }
        }
        viewModelScope.launch {
            repository.observeAppStats()
                .catch { error ->
                    val fsErr = error.unwrapFirestoreException()
                    if (fsErr == null && error is CancellationException) throw error
                    Log.w(TAG, "App stats stream error: ${fsErr?.message ?: error.message}")
                }
                .collect { stats ->
                    _remoteAppStats.value = stats
                    if (stats.totalVisits > 0L) {
                        preferencesStore.saveVisitorStatsCache(stats.totalVisits, stats.uniqueVisitors)
                    }
                }
        }
        viewModelScope.launch {
            repository.recordAppVisit().onSuccess { updated ->
                _remoteAppStats.value = updated
                preferencesStore.saveVisitorStatsCache(updated.totalVisits, updated.uniqueVisitors)
            }
        }
    }

    fun selectCategory(category: PlaceCategory?) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateUserLocation(lat: Double, lon: Double) {
        _userLocation.value = UserCoords(lat, lon)
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesStore.setLanguage(language)
            repository.updatePreferredLanguage(language)
        }
    }

    fun setForceOfflineMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesStore.setForceOfflineMode(enabled)
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun toggleFavorite(placeId: String) {
        val saved = favorites.value.contains(placeId)
        viewModelScope.launch {
            val result = repository.toggleFavorite(placeId, saved)
            if (result.isFailure) {
                _statusBanner.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to update favorite"
            }
        }
    }

    fun submitReview(placeId: String, rating: Int, comment: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.submitOrUpdateReview(placeId, rating, comment)
            _isSubmitting.value = false
            result.onSuccess {
                onDone()
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not save review"
            }
        }
    }

    fun deleteReview(reviewId: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.deleteReview(reviewId)
            _isSubmitting.value = false
            result.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not delete review"
            }
        }
    }

    fun submitAppRating(rating: Int, comment: String?, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.submitOrUpdateAppRating(rating, comment)
            _isSubmitting.value = false
            result.onSuccess {
                _statusBanner.value = stringsFor(prefs.value.language).appRatingSaved
                onDone()
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not save app rating"
            }
        }
    }

    fun deleteAppRating(userId: String = currentUserId, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.deleteAppRating(userId)
            _isSubmitting.value = false
            result.onSuccess {
                onDone()
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not delete app rating"
            }
        }
    }

    fun downloadOfflinePack() {
        if (!isOnline.value) {
            _statusBanner.value = stringsFor(prefs.value.language).noInternetForDownload
            return
        }
        viewModelScope.launch {
            val result = offlinePackManager.downloadFullTetouanPack(
                places = places.value,
                reviews = reviews.value
            )
            result.onSuccess {
                _statusBanner.value = stringsFor(prefs.value.language).downloadComplete
            }.onFailure { err ->
                if (err !is CancellationException) {
                    _statusBanner.value = err.localizedMessage ?: "Offline download failed"
                }
            }
        }
    }

    fun cancelOfflineDownload() {
        offlinePackManager.cancelDownload()
    }

    fun deleteOfflinePack() {
        viewModelScope.launch {
            offlinePackManager.deleteOfflinePack()
        }
    }

    fun savePlaceAdmin(place: Place, isNew: Boolean, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.savePlaceAdmin(place, isNew)
            _isSubmitting.value = false
            result.onSuccess {
                onDone()
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Admin save failed"
            }
        }
    }

    fun deletePlaceAdmin(placeId: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.deletePlaceAdmin(placeId)
            _isSubmitting.value = false
            result.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Admin delete failed"
            }
        }
    }

    fun seedVerifiedCatalog() {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.seedVerifiedCatalogToCloud()
            _isSubmitting.value = false
            result.onSuccess { count ->
                _statusBanner.value = "Synced $count verified Tetouan locations"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Sync failed"
            }
        }
    }

    fun loadAdminUsers() {
        viewModelScope.launch {
            repository.fetchAllUsersAdmin().onSuccess { _adminUsers.value = it }
        }
    }

    override fun onCleared() {
        super.onCleared()
        connectivityMonitor.release()
    }

    private companion object {
        const val TAG = "MainViewModel"
    }
}

package com.example.data.repository

import com.example.core.AppLanguage
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.local.CachedFavoriteEntity
import com.example.data.local.CachedPlaceEntity
import com.example.data.local.CachedReviewEntity
import com.example.data.local.TetouanDao
import com.example.BuildConfig
import com.example.data.model.AppRating
import com.example.data.model.AppStats
import com.example.data.model.PartnerPlan
import com.example.data.model.Place
import com.example.data.model.Review
import com.example.data.model.UserProfile
import com.example.data.model.VerifiedTetouanData
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.tasks.await

private const val ADMIN_EMAIL = "belalskyzuff@gmail.com"

class TetouanRepository(
    private val db: FirebaseFirestore,
    private val dao: TetouanDao,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("User must be signed in with Google.")

    fun observeCachedPlaces(): Flow<List<Place>> =
        dao.observePlaces().map { list -> list.map { it.toDomain() } }

    fun observeCachedReviews(): Flow<List<Review>> =
        dao.observeReviews().map { list -> list.map { it.toDomain() } }

    fun observeCachedFavorites(): Flow<Set<String>> =
        dao.observeFavorites().map { it.toSet() }

    suspend fun ensureLocalSeedLoaded() {
        runCatching {
            dao.insertPlaces(VerifiedTetouanData.places.map { CachedPlaceEntity.fromDomain(it) })
        }
    }

    fun observeRemotePlaces(): Flow<List<Place>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("places")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Place::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .onEach { remote ->
                    if (remote.isNotEmpty()) {
                        dao.insertPlaces(remote.map { CachedPlaceEntity.fromDomain(it) })
                    }
                }
                .catch { error ->
                    val firestoreError = error.unwrapFirestoreException()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, "places")
                    }
                    throw error
                }
        )
    }

    fun observeRemoteReviews(): Flow<List<Review>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("reviews")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Review::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .onEach { remote ->
                    dao.clearReviews()
                    if (remote.isNotEmpty()) {
                        dao.insertReviews(remote.map { CachedReviewEntity.fromDomain(it) })
                    }
                }
                .catch { error ->
                    val firestoreError = error.unwrapFirestoreException()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, "reviews")
                    }
                    throw error
                }
        )
    }

    fun observeFavorites(userId: String): Flow<Set<String>> = flow {
        val uid = requireUserId()
        if (uid != userId) return@flow
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { snapshot -> snapshot.documents.map { it.id }.toSet() }
                .onEach { favs ->
                    dao.clearFavorites()
                    if (favs.isNotEmpty()) {
                        dao.insertFavorites(favs.map { CachedFavoriteEntity(it) })
                    }
                }
                .catch { error ->
                    val firestoreError = error.unwrapFirestoreException()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, "users/$userId/favorites")
                    }
                    throw error
                }
        )
    }

    fun observePartnerPlans(): Flow<List<PartnerPlan>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("partner_plans")
                .whereEqualTo("active", true)
                .snapshots()
                .map { it.toObjects(PartnerPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = error.unwrapFirestoreException()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, "partner_plans")
                    }
                    throw error
                }
        )
    }

    suspend fun upsertUserProfile(preferredLanguage: AppLanguage): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val existing = docRef.get().await()
            val safeName = (user.displayName ?: "Traveler").take(80).ifBlank { "Traveler" }
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to user.uid,
                    "displayName" to safeName,
                    "email" to user.email?.take(160),
                    "photoUrl" to user.photoUrl?.toString()?.take(500),
                    "preferredLanguage" to preferredLanguage.code,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "displayName" to safeName,
                    "email" to user.email?.take(160),
                    "photoUrl" to user.photoUrl?.toString()?.take(500),
                    "preferredLanguage" to preferredLanguage.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredLanguage(language: AppLanguage): Result<Unit> {
        val user = auth.currentUser ?: return Result.success(Unit)
        val path = "users/${user.uid}"
        return try {
            db.collection("users").document(user.uid).update(
                mapOf(
                    "preferredLanguage" to language.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(placeId: String, currentlySaved: Boolean): Result<Unit> {
        return try {
            val uid = requireUserId()
            val safeId = sanitizeId(placeId)
            val docRef = db.collection("users").document(uid).collection("favorites").document(safeId)
            if (currentlySaved) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "placeId" to safeId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/favorites/$placeId")
            Result.failure(e)
        }
    }

    suspend fun submitOrUpdateReview(
        placeId: String,
        rating: Int,
        comment: String
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val safePlaceId = sanitizeId(placeId)
        val reviewId = "${safePlaceId}_${user.uid}"
        val path = "reviews/$reviewId"
        val trimmedComment = comment.trim()
        if (rating !in 1..5) return Result.failure(IllegalArgumentException("Rating must be 1..5"))
        if (trimmedComment.isBlank() || trimmedComment.length > 1000) {
            return Result.failure(IllegalArgumentException("Comment must be between 1 and 1000 characters"))
        }
        val displayName = (user.displayName ?: "Visitor").trim().take(80).ifBlank { "Visitor" }
        return try {
            val docRef = db.collection("reviews").document(reviewId)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "placeId" to safePlaceId,
                        "userId" to user.uid,
                        "userDisplayName" to displayName,
                        "rating" to rating,
                        "comment" to trimmedComment,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "rating" to rating,
                        "comment" to trimmedComment,
                        "userDisplayName" to displayName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteReview(reviewId: String): Result<Unit> {
        val path = "reviews/$reviewId"
        return try {
            requireUserId()
            db.collection("reviews").document(reviewId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun checkIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.email.equals(ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified) {
            return true
        }
        return try {
            db.collection("admins").document(user.uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun savePlaceAdmin(place: Place, isNew: Boolean): Result<Unit> {
        val safeId = sanitizeId(place.id.ifBlank { "place_${System.currentTimeMillis()}" })
        val path = "places/$safeId"
        return try {
            requireUserId()
            val lat = place.latitude.coerceIn(35.1, 36.0)
            val lon = place.longitude.coerceIn(-5.8, -4.6)
            val docRef = db.collection("places").document(safeId)
            val baseMap = mutableMapOf<String, Any?>(
                "nameAr" to place.nameAr.trim().take(140).ifBlank { place.nameEn.trim().take(140) },
                "nameEn" to place.nameEn.trim().take(140).ifBlank { place.nameAr.trim().take(140) },
                "nameFr" to place.nameFr.trim().take(140).ifBlank { null },
                "nameEs" to place.nameEs.trim().take(140).ifBlank { null },
                "nameDe" to place.nameDe.trim().take(140).ifBlank { null },
                "nameIt" to place.nameIt.trim().take(140).ifBlank { null },
                "descriptionAr" to place.descriptionAr.trim().take(2000).ifBlank { place.descriptionEn.trim().take(2000) },
                "descriptionEn" to place.descriptionEn.trim().take(2000).ifBlank { place.descriptionAr.trim().take(2000) },
                "descriptionFr" to place.descriptionFr.trim().take(2000).ifBlank { null },
                "descriptionEs" to place.descriptionEs.trim().take(2000).ifBlank { null },
                "descriptionDe" to place.descriptionDe.trim().take(2000).ifBlank { null },
                "descriptionIt" to place.descriptionIt.trim().take(2000).ifBlank { null },
                "historyAr" to place.historyAr?.trim()?.take(3000)?.ifBlank { null },
                "historyEn" to place.historyEn?.trim()?.take(3000)?.ifBlank { null },
                "category" to place.categoryEnum.name,
                "medina" to place.medina,
                "latitude" to lat,
                "longitude" to lon,
                "imageUrl" to place.imageUrl?.trim()?.take(600)?.ifBlank { null },
                "localImageKey" to place.localImageKey?.trim()?.take(80)?.ifBlank { null },
                "phone" to place.phone?.trim()?.take(40)?.ifBlank { null },
                "openingHours" to place.openingHours?.trim()?.take(160)?.ifBlank { null },
                "address" to place.address?.trim()?.take(240)?.ifBlank { null },
                "featured" to place.featured,
                "sponsoredTier" to place.sponsoredTierEnum.name,
                "verified" to place.verified,
                "published" to place.published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                baseMap["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(baseMap.filterValues { it != null }).await()
            } else {
                docRef.update(baseMap.filterValues { it != null }).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePlaceAdmin(placeId: String): Result<Unit> {
        val path = "places/$placeId"
        return try {
            requireUserId()
            db.collection("places").document(placeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun seedVerifiedCatalogToCloud(): Result<Int> {
        return try {
            requireUserId()
            var count = 0
            for (place in VerifiedTetouanData.places) {
                val res = savePlaceAdmin(place, isNew = true)
                if (res.isSuccess) count++
            }
            for (plan in VerifiedTetouanData.defaultPartnerPlans) {
                db.collection("partner_plans").document(plan.id).set(
                    mapOf(
                        "titleEn" to plan.titleEn,
                        "titleAr" to plan.titleAr,
                        "priceLabel" to plan.priceLabel,
                        "tier" to plan.tier,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "places")
            Result.failure(e)
        }
    }

    suspend fun fetchAllUsersAdmin(): Result<List<UserProfile>> {
        return try {
            requireUserId()
            val list = db.collection("users").get().await()
                .toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "users")
            Result.failure(e)
        }
    }

    fun observeAppRatings(): Flow<List<AppRating>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("app_ratings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AppRating::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = error.unwrapFirestoreException()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, "app_ratings")
                    }
                    throw error
                }
        )
    }

    fun observeAppStats(): Flow<AppStats> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("app_stats").document("public")
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) {
                        AppStats(id = "public", totalVisits = 0L, uniqueVisitors = 0L)
                    } else {
                        snapshot.toObject(AppStats::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: AppStats(id = "public", totalVisits = 0L, uniqueVisitors = 0L)
                    }
                }
                .catch { error ->
                    val firestoreError = error.unwrapFirestoreException()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, "app_stats/public")
                    }
                    throw error
                }
        )
    }

    suspend fun recordAppVisit(): Result<AppStats> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val statsRef = db.collection("app_stats").document("public")
        val visitorRef = db.collection("visitors").document(uid)
        return try {
            val updatedStats = db.runTransaction { tx ->
                val statsSnap = tx.get(statsRef)
                val visitorSnap = tx.get(visitorRef)
                val isNewVisitor = !visitorSnap.exists()

                val currentTotal = (statsSnap.get("totalVisits") as? Number)?.toLong() ?: 0L
                val currentUnique = (statsSnap.get("uniqueVisitors") as? Number)?.toLong() ?: 0L
                val newTotal = if (statsSnap.exists()) currentTotal + 1L else 1L
                val newUnique = if (statsSnap.exists()) {
                    if (isNewVisitor) currentUnique + 1L else currentUnique
                } else {
                    1L
                }

                if (isNewVisitor) {
                    tx.set(
                        visitorRef,
                        mapOf(
                            "userId" to uid,
                            "visitCount" to 1,
                            "firstVisitAt" to FieldValue.serverTimestamp(),
                            "lastVisitAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    val prevCount = (visitorSnap.get("visitCount") as? Number)?.toLong() ?: 1L
                    tx.update(
                        visitorRef,
                        mapOf(
                            "visitCount" to prevCount + 1L,
                            "lastVisitAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                if (!statsSnap.exists()) {
                    tx.set(
                        statsRef,
                        mapOf(
                            "totalVisits" to 1,
                            "uniqueVisitors" to 1,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    tx.update(
                        statsRef,
                        mapOf(
                            "totalVisits" to newTotal,
                            "uniqueVisitors" to newUnique,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                AppStats(id = "public", totalVisits = newTotal, uniqueVisitors = newUnique)
            }.await()
            Result.success(updatedStats)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "app_stats/public")
            Result.failure(e)
        }
    }

    suspend fun submitOrUpdateAppRating(rating: Int, comment: String?): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "app_ratings/${user.uid}"
        if (rating !in 1..5) return Result.failure(IllegalArgumentException("Rating must be 1..5"))
        val cleanComment = comment?.trim()?.take(600)?.ifBlank { null }
        val displayName = (user.displayName ?: "Visitor").trim().take(80).ifBlank { "Visitor" }
        val version = BuildConfig.VERSION_NAME.take(20)
        return try {
            val docRef = db.collection("app_ratings").document(user.uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to user.uid,
                    "userDisplayName" to displayName,
                    "rating" to rating,
                    "comment" to cleanComment,
                    "appVersion" to version,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "userDisplayName" to displayName,
                    "rating" to rating,
                    "appVersion" to version,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanComment != null) {
                    updates["comment"] = cleanComment
                } else if (existing.contains("comment")) {
                    updates["comment"] = FieldValue.delete()
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAppRating(userId: String): Result<Unit> {
        val path = "app_ratings/$userId"
        return try {
            requireUserId()
            db.collection("app_ratings").document(userId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "item_${System.currentTimeMillis()}" }
}

fun Throwable.unwrapFirestoreException(): FirebaseFirestoreException? =
    generateSequence(this) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()

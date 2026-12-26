package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.Place
import com.example.data.model.Review
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_places")
data class CachedPlaceEntity(
    @PrimaryKey val id: String,
    val nameAr: String,
    val nameFr: String,
    val nameEn: String,
    val nameEs: String,
    val nameDe: String,
    val nameIt: String,
    val descriptionAr: String,
    val descriptionFr: String,
    val descriptionEn: String,
    val descriptionEs: String,
    val descriptionDe: String,
    val descriptionIt: String,
    val historyAr: String?,
    val historyEn: String?,
    val category: String,
    val medina: Boolean,
    val latitude: Double,
    val longitude: Double,
    val imageUrl: String?,
    val localImageKey: String?,
    val phone: String?,
    val openingHours: String?,
    val address: String?,
    val featured: Boolean,
    val sponsoredTier: String,
    val verified: Boolean,
    val published: Boolean,
    val savedAtMs: Long
) {
    fun toDomain(): Place = Place(
        id = id,
        nameAr = nameAr,
        nameFr = nameFr,
        nameEn = nameEn,
        nameEs = nameEs,
        nameDe = nameDe,
        nameIt = nameIt,
        descriptionAr = descriptionAr,
        descriptionFr = descriptionFr,
        descriptionEn = descriptionEn,
        descriptionEs = descriptionEs,
        descriptionDe = descriptionDe,
        descriptionIt = descriptionIt,
        historyAr = historyAr,
        historyEn = historyEn,
        category = category,
        medina = medina,
        latitude = latitude,
        longitude = longitude,
        imageUrl = imageUrl,
        localImageKey = localImageKey,
        phone = phone,
        openingHours = openingHours,
        address = address,
        featured = featured,
        sponsoredTier = sponsoredTier,
        verified = verified,
        published = published
    )

    companion object {
        fun fromDomain(place: Place, savedAtMs: Long = System.currentTimeMillis()): CachedPlaceEntity =
            CachedPlaceEntity(
                id = place.id,
                nameAr = place.nameAr,
                nameFr = place.nameFr,
                nameEn = place.nameEn,
                nameEs = place.nameEs,
                nameDe = place.nameDe,
                nameIt = place.nameIt,
                descriptionAr = place.descriptionAr,
                descriptionFr = place.descriptionFr,
                descriptionEn = place.descriptionEn,
                descriptionEs = place.descriptionEs,
                descriptionDe = place.descriptionDe,
                descriptionIt = place.descriptionIt,
                historyAr = place.historyAr,
                historyEn = place.historyEn,
                category = place.category,
                medina = place.medina,
                latitude = place.latitude,
                longitude = place.longitude,
                imageUrl = place.imageUrl,
                localImageKey = place.localImageKey,
                phone = place.phone,
                openingHours = place.openingHours,
                address = place.address,
                featured = place.featured,
                sponsoredTier = place.sponsoredTier,
                verified = place.verified,
                published = place.published,
                savedAtMs = savedAtMs
            )
    }
}

@Entity(tableName = "cached_reviews")
data class CachedReviewEntity(
    @PrimaryKey val id: String,
    val placeId: String,
    val userId: String,
    val userDisplayName: String,
    val rating: Long,
    val comment: String,
    val published: Boolean,
    val savedAtMs: Long
) {
    fun toDomain(): Review = Review(
        id = id,
        placeId = placeId,
        userId = userId,
        userDisplayName = userDisplayName,
        rating = rating,
        comment = comment,
        published = published
    )

    companion object {
        fun fromDomain(review: Review, savedAtMs: Long = System.currentTimeMillis()): CachedReviewEntity =
            CachedReviewEntity(
                id = review.id,
                placeId = review.placeId,
                userId = review.userId,
                userDisplayName = review.userDisplayName,
                rating = review.rating,
                comment = review.comment,
                published = review.published,
                savedAtMs = savedAtMs
            )
    }
}

@Entity(tableName = "cached_favorites")
data class CachedFavoriteEntity(
    @PrimaryKey val placeId: String
)

@Dao
interface TetouanDao {
    @Query("SELECT * FROM cached_places WHERE published = 1 ORDER BY featured DESC, nameEn ASC")
    fun observePlaces(): Flow<List<CachedPlaceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaces(places: List<CachedPlaceEntity>)

    @Query("DELETE FROM cached_places")
    suspend fun clearPlaces()

    @Query("SELECT * FROM cached_reviews WHERE published = 1")
    fun observeReviews(): Flow<List<CachedReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<CachedReviewEntity>)

    @Query("DELETE FROM cached_reviews")
    suspend fun clearReviews()

    @Query("SELECT placeId FROM cached_favorites")
    fun observeFavorites(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorites(favorites: List<CachedFavoriteEntity>)

    @Query("DELETE FROM cached_favorites")
    suspend fun clearFavorites()
}

@Database(
    entities = [CachedPlaceEntity::class, CachedReviewEntity::class, CachedFavoriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class OfflineDatabase : RoomDatabase() {
    abstract fun tetouanDao(): TetouanDao

    companion object {
        @Volatile
        private var instance: OfflineDatabase? = null

        fun getInstance(context: Context): OfflineDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    OfflineDatabase::class.java,
                    "tetouan_offline_cache.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { instance = it }
            }
    }
}

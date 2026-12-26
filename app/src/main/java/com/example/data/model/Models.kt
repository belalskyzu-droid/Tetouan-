package com.example.data.model

import androidx.annotation.Keep
import com.example.core.AppLanguage
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class PlaceCategory {
    ATTRACTIONS,
    MEDINA,
    HOTELS,
    RESTAURANTS,
    MOSQUES,
    CHURCHES,
    SHRINES,
    BEACHES,
    HAMMAMS,
    GYMS,
    PARKS,
    KIDS_PLAY,
    SOUKS,
    MALLS,
    HEALTH,
    TRANSPORT,
    ATMS;

    companion object {
        fun fromRaw(raw: String?): PlaceCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ATTRACTIONS
    }
}

enum class SponsoredTier {
    NONE,
    PARTNER,
    FEATURED;

    companion object {
        fun fromRaw(raw: String?): SponsoredTier =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NONE
    }
}

@Keep
@IgnoreExtraProperties
data class Place(
    @DocumentId val id: String = "",
    val nameAr: String = "",
    val nameFr: String = "",
    val nameEn: String = "",
    val nameEs: String = "",
    val nameDe: String = "",
    val nameIt: String = "",
    val descriptionAr: String = "",
    val descriptionFr: String = "",
    val descriptionEn: String = "",
    val descriptionEs: String = "",
    val descriptionDe: String = "",
    val descriptionIt: String = "",
    val historyAr: String? = null,
    val historyEn: String? = null,
    val category: String = PlaceCategory.ATTRACTIONS.name,
    val medina: Boolean = false,
    val latitude: Double = 35.5714,
    val longitude: Double = -5.3679,
    val imageUrl: String? = null,
    val localImageKey: String? = null,
    val phone: String? = null,
    val openingHours: String? = null,
    val address: String? = null,
    val featured: Boolean = false,
    val sponsoredTier: String = SponsoredTier.NONE.name,
    val verified: Boolean = true,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: PlaceCategory get() = PlaceCategory.fromRaw(category)
    val sponsoredTierEnum: SponsoredTier get() = SponsoredTier.fromRaw(sponsoredTier)

    fun localizedName(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> nameAr.ifBlank { nameEn }
        AppLanguage.FR -> nameFr.ifBlank { nameEn }
        AppLanguage.EN -> nameEn.ifBlank { nameAr }
        AppLanguage.ES -> nameEs.ifBlank { nameEn }
        AppLanguage.DE -> nameDe.ifBlank { nameEn }
        AppLanguage.IT -> nameIt.ifBlank { nameEn }
    }

    fun localizedDescription(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> descriptionAr.ifBlank { descriptionEn }
        AppLanguage.FR -> descriptionFr.ifBlank { descriptionEn }
        AppLanguage.EN -> descriptionEn.ifBlank { descriptionAr }
        AppLanguage.ES -> descriptionEs.ifBlank { descriptionEn }
        AppLanguage.DE -> descriptionDe.ifBlank { descriptionEn }
        AppLanguage.IT -> descriptionIt.ifBlank { descriptionEn }
    }

    fun localizedHistory(lang: AppLanguage): String? = when (lang) {
        AppLanguage.AR -> historyAr?.ifBlank { null } ?: historyEn?.ifBlank { null }
        else -> historyEn?.ifBlank { null } ?: historyAr?.ifBlank { null }
    }
}

@Keep
@IgnoreExtraProperties
data class Review(
    @DocumentId val id: String = "",
    val placeId: String = "",
    val userId: String = "",
    val userDisplayName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val stars: Int get() = rating.toInt().coerceIn(1, 5)
}

data class PlaceRatingStats(
    val average: Double = 0.0,
    val count: Int = 0,
    val distribution: Map<Int, Int> = emptyMap()
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    val preferredLanguage: String = AppLanguage.AR.code,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CategoryConfig(
    @DocumentId val id: String = "",
    val key: String = "",
    val labelAr: String = "",
    val labelFr: String? = null,
    val labelEn: String = "",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LanguageConfig(
    @DocumentId val id: String = "",
    val code: String = "",
    val nativeName: String = "",
    val rtl: Boolean = false,
    val enabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PartnerPlan(
    @DocumentId val id: String = "",
    val titleEn: String = "",
    val titleAr: String = "",
    val priceLabel: String = "",
    val tier: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppRating(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userDisplayName: String = "",
    val rating: Long = 5L,
    val comment: String? = null,
    val appVersion: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val stars: Int get() = rating.toInt().coerceIn(1, 5)
}

data class AppRatingStats(
    val average: Double = 0.0,
    val count: Int = 0,
    val distribution: Map<Int, Int> = emptyMap()
)

@Keep
@IgnoreExtraProperties
data class AppStats(
    @DocumentId val id: String = "",
    val totalVisits: Long = 0L,
    val uniqueVisitors: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)


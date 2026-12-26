package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Attractions
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Church
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalAtm
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AppLanguage
import com.example.core.LocationUtils
import com.example.core.UiStrings
import com.example.core.categoryLabel
import com.example.data.model.Place
import com.example.data.model.PlaceCategory
import com.example.data.model.PlaceRatingStats
import com.example.data.model.SponsoredTier
import com.example.ui.theme.HeritageBrass
import com.example.ui.theme.StatusOffline
import com.example.ui.theme.StatusOfflineContainer
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.StatusOnlineContainer
import java.util.Locale

fun localDrawableFor(key: String?): Int = when (key) {
    "medina_alley" -> R.drawable.img_medina_alley_1798068702680
    "hassan_square" -> R.drawable.img_place_hassan_square_1798068703256
    "coast" -> R.drawable.img_place_mediterranean_coast_1798068704028
    "mosque" -> R.drawable.img_tetouan_mosque_1798320381029
    "church" -> R.drawable.img_tetouan_church_1798320381519
    "gate" -> R.drawable.img_tetouan_gate_1798320381143
    "park" -> R.drawable.img_tetouan_park_1798320382652
    "mall" -> R.drawable.img_tetouan_mall_1798320381712
    else -> R.drawable.img_hero_tetouan_1798068702443
}

fun categoryIcon(category: PlaceCategory): ImageVector = when (category) {
    PlaceCategory.ATTRACTIONS -> Icons.Rounded.Attractions
    PlaceCategory.MEDINA -> Icons.Rounded.AccountBalance
    PlaceCategory.HOTELS -> Icons.Rounded.Hotel
    PlaceCategory.RESTAURANTS -> Icons.Rounded.Restaurant
    PlaceCategory.MOSQUES -> Icons.Rounded.Mosque
    PlaceCategory.CHURCHES -> Icons.Rounded.Church
    PlaceCategory.SHRINES -> Icons.Rounded.AutoAwesome
    PlaceCategory.BEACHES -> Icons.Rounded.BeachAccess
    PlaceCategory.HAMMAMS -> Icons.Rounded.Spa
    PlaceCategory.GYMS -> Icons.Rounded.FitnessCenter
    PlaceCategory.PARKS -> Icons.Rounded.Park
    PlaceCategory.KIDS_PLAY -> Icons.Rounded.ChildCare
    PlaceCategory.SOUKS -> Icons.Rounded.Storefront
    PlaceCategory.MALLS -> Icons.Rounded.ShoppingBag
    PlaceCategory.HEALTH -> Icons.Rounded.LocalHospital
    PlaceCategory.TRANSPORT -> Icons.Rounded.DirectionsBus
    PlaceCategory.ATMS -> Icons.Rounded.LocalAtm
}

@Composable
fun PlaceImage(
    place: Place,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val fallbackRes = localDrawableFor(place.localImageKey)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(fallbackRes)
    } else {
        null
    }
    if (!place.imageUrl.isNullOrBlank()) {
        AsyncImage(
            model = place.imageUrl,
            contentDescription = contentDescription,
            placeholder = painterResource(fallbackRes),
            error = painterResource(fallbackRes),
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        AsyncImage(
            model = fallbackRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
fun OnlineOfflinePill(
    isOffline: Boolean,
    strings: UiStrings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (isOffline) StatusOfflineContainer else StatusOnlineContainer
    val fg = if (isOffline) StatusOffline else StatusOnline
    Surface(
        onClick = onClick,
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier.minimumInteractiveComponentSize().testTag("offline_status_pill")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = if (isOffline) Icons.Rounded.CloudOff else Icons.Rounded.CloudDone,
                contentDescription = if (isOffline) strings.offlineStatus else strings.onlineStatus,
                tint = fg,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (isOffline) strings.offlineStatus else strings.onlineStatus,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun OfflineActiveBanner(
    strings: UiStrings,
    onOpenManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = StatusOfflineContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenManager)
            .testTag("offline_active_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = strings.offlineStatus,
                tint = StatusOffline,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = strings.offlineActiveBanner,
                style = MaterialTheme.typography.bodySmall,
                color = StatusOffline,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun RatingSummaryChip(
    stats: PlaceRatingStats?,
    strings: UiStrings,
    modifier: Modifier = Modifier
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = strings.ratingLabel,
            tint = if (stats != null && stats.count > 0) HeritageBrass else MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(4.dp))
        val label = if (stats != null && stats.count > 0) {
            String.format(Locale.US, "%.1f (%d)", stats.average, stats.count)
        } else {
            "—"
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun InteractiveStarPicker(
    selectedRating: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        for (star in 1..5) {
            IconButton(
                onClick = { onSelect(star) },
                modifier = Modifier.testTag("star_picker_$star")
            ) {
                Icon(
                    imageVector = if (star <= selectedRating) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                    contentDescription = "$star stars",
                    tint = if (star <= selectedRating) HeritageBrass else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
fun PlaceCard(
    place: Place,
    lang: AppLanguage,
    strings: UiStrings,
    stats: PlaceRatingStats?,
    distanceMeters: Double?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("place_card_${place.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                PlaceImage(
                    place = place,
                    contentDescription = place.localizedName(lang),
                    modifier = Modifier.fillMaxSize()
                )
                if (place.sponsoredTierEnum != SponsoredTier.NONE) {
                    Surface(
                        color = HeritageBrass,
                        shape = RoundedCornerShape(bottomEnd = 10.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = strings.partnerBadge,
                            tint = Color.White,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(14.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = if (place.medina) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (place.medina) strings.medinaBadge else categoryLabel(place.categoryEnum, lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (place.medina) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (place.verified) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = strings.verifiedBadge,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = place.localizedName(lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = place.localizedDescription(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RatingSummaryChip(stats = stats, strings = strings)
                    if (distanceMeters != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = strings.distanceLabel,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = LocationUtils.formatDistance(distanceMeters),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("fav_toggle_${place.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (isFavorite) strings.savedFavorite else strings.saveFavorite,
                    tint = if (isFavorite) Color(0xFFD63B5B) else MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
fun FeaturedPlaceCard(
    place: Place,
    lang: AppLanguage,
    strings: UiStrings,
    stats: PlaceRatingStats?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .width(260.dp)
            .height(190.dp)
            .testTag("featured_card_${place.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            PlaceImage(
                place = place,
                contentDescription = place.localizedName(lang),
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)),
                            startY = 120f
                        )
                    )
            )
            if (place.sponsoredTierEnum != SponsoredTier.NONE) {
                Surface(
                    color = HeritageBrass,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = strings.partnerBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            ) {
                Text(
                    text = place.localizedName(lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = categoryLabel(place.categoryEnum, lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    if (stats != null && stats.count > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = strings.ratingLabel,
                                tint = HeritageBrass,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f", stats.average),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerSheet(
    currentLanguage: AppLanguage,
    strings: UiStrings,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = strings.languageTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(16.dp))
            AppLanguage.entries.forEach { lang ->
                val selected = lang == currentLanguage
                Surface(
                    onClick = {
                        onSelect(lang)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .testTag("lang_option_${lang.code}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                )
                        ) {
                            Text(
                                text = lang.code.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Text(
                            text = lang.nativeName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

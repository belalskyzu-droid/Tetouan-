package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.LocationUtils
import com.example.core.UiStrings
import com.example.core.categoryLabel
import com.example.data.model.Place
import com.example.data.model.PlaceRatingStats
import com.example.data.model.Review
import com.example.ui.UserCoords
import com.example.ui.components.FeaturedPlaceCard
import com.example.ui.components.InteractiveStarPicker
import com.example.ui.components.PlaceImage
import com.example.ui.theme.HeritageBrass
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun PlaceDetailScreen(
    place: Place,
    allPlaces: List<Place>,
    reviews: List<Review>,
    ratingStats: PlaceRatingStats?,
    ratingStatsMap: Map<String, PlaceRatingStats>,
    currentUserId: String,
    isFavorite: Boolean,
    userLocation: UserCoords?,
    isSubmitting: Boolean,
    lang: AppLanguage,
    strings: UiStrings,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShowOnMap: (String) -> Unit,
    onOpenPlace: (String) -> Unit,
    onSubmitReview: (Int, String, () -> Unit) -> Unit,
    onDeleteReview: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val existingMyReview = remember(reviews, currentUserId) {
        reviews.firstOrNull { it.userId == currentUserId }
    }
    var selectedStars by remember(existingMyReview?.id, existingMyReview?.rating) {
        mutableIntStateOf(existingMyReview?.stars ?: 5)
    }
    var commentText by remember(existingMyReview?.id, existingMyReview?.comment) {
        mutableStateOf(existingMyReview?.comment.orEmpty())
    }

    val nearbyPlaces = remember(allPlaces, place.id) {
        allPlaces.filter { it.id != place.id }
            .sortedBy { LocationUtils.distanceMeters(place.latitude, place.longitude, it.latitude, it.longitude) }
            .take(5)
    }
    val distanceFromUser = userLocation?.let {
        LocationUtils.distanceMeters(it.lat, it.lon, place.latitude, place.longitude)
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 36.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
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
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.42f),
                                    Color.Transparent,
                                    Color(0xFF0A243E).copy(alpha = 0.85f)
                                )
                            )
                        )
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.45f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("detail_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.backLabel,
                                tint = Color.White
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.45f)
                    ) {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("detail_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isFavorite) strings.savedFavorite else strings.saveFavorite,
                                tint = if (isFavorite) Color(0xFFFF6B86) else Color.White
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondary,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = categoryLabel(place.categoryEnum, lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (place.verified) {
                            Surface(
                                color = Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = strings.verifiedBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = place.localizedName(lang),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(16.dp)) {
                // Quick Actions Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            LocationUtils.openDirections(
                                context,
                                place.latitude,
                                place.longitude,
                                place.localizedName(lang)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("detail_directions_button")
                    ) {
                        Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.directions)
                    }
                    OutlinedButton(
                        onClick = { onShowOnMap(place.id) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("detail_show_on_map_button")
                    ) {
                        Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.navMap)
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = place.localizedDescription(lang),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                place.localizedHistory(lang)?.let { history ->
                    Spacer(Modifier.height(16.dp))
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = strings.historyTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = history,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = strings.infoTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        InfoLine(
                            icon = Icons.Rounded.LocationOn,
                            label = strings.addressLabel,
                            value = place.address?.takeIf { it.isNotBlank() } ?: strings.notVerified
                        )
                        InfoLine(
                            icon = Icons.Rounded.GpsFixed,
                            label = strings.coordinatesLabel,
                            value = String.format(Locale.US, "%.5f, %.5f", place.latitude, place.longitude) +
                                if (distanceFromUser != null) " (${LocationUtils.formatDistance(distanceFromUser)})" else ""
                        )
                        InfoLine(
                            icon = Icons.Rounded.AccessTime,
                            label = strings.hoursLabel,
                            value = place.openingHours?.takeIf { it.isNotBlank() } ?: strings.notVerified
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.weight(1f)) {
                                InfoLine(
                                    icon = Icons.Rounded.Phone,
                                    label = strings.phoneLabel,
                                    value = place.phone?.takeIf { it.isNotBlank() } ?: strings.notVerified
                                )
                            }
                            if (!place.phone.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = { LocationUtils.openDialer(context, place.phone) },
                                    modifier = Modifier.testTag("detail_call_button")
                                ) {
                                    Text(strings.callPlace)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Interactive Ratings & Reviews Section
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = strings.reviewsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(10.dp))

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(96.dp)
                        ) {
                            Text(
                                text = if (ratingStats != null && ratingStats.count > 0) {
                                    String.format(Locale.US, "%.1f", ratingStats.average)
                                } else "—",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Row {
                                repeat(5) { idx ->
                                    val filled = ratingStats != null && idx < ratingStats.average.roundToInt()
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = if (filled) HeritageBrass else MaterialTheme.colorScheme.outlineVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${ratingStats?.count ?: 0} ${strings.reviewsCountSuffix}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            val total = (ratingStats?.count ?: 0).coerceAtLeast(1)
                            for (star in 5 downTo 1) {
                                val count = ratingStats?.distribution?.get(star) ?: 0
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "$star",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.width(14.dp)
                                    )
                                    LinearProgressIndicator(
                                        progress = { if ((ratingStats?.count ?: 0) == 0) 0f else count.toFloat() / total.toFloat() },
                                        color = HeritageBrass,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Interactive Star Rating & Comment Form
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (existingMyReview != null) strings.updateReviewButton else strings.writeReviewTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        InteractiveStarPicker(
                            selectedRating = selectedStars,
                            onSelect = { selectedStars = it }
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = commentText,
                            onValueChange = { if (it.length <= 1000) commentText = it },
                            placeholder = { Text(strings.commentHint) },
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("review_comment_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    onSubmitReview(selectedStars, commentText) {
                                        if (existingMyReview == null) commentText = ""
                                    }
                                },
                                enabled = !isSubmitting && commentText.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("submit_review_button")
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Text(if (existingMyReview != null) strings.updateReviewButton else strings.submitReviewButton)
                                }
                            }
                            if (existingMyReview != null) {
                                TextButton(
                                    onClick = { onDeleteReview(existingMyReview.id) },
                                    modifier = Modifier.testTag("delete_my_review_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = strings.deleteReviewButton,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        if (reviews.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = strings.noReviewsYet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(reviews, key = { it.id }) { review ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                        .testTag("review_item_${review.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = review.userDisplayName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Row {
                                repeat(5) { idx ->
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = if (idx < review.stars) HeritageBrass else MaterialTheme.colorScheme.outlineVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = review.comment,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (nearbyPlaces.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(top = 20.dp)) {
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = strings.nearbyTitle,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(nearbyPlaces, key = { "near_${it.id}" }) { near ->
                            FeaturedPlaceCard(
                                place = near,
                                lang = lang,
                                strings = strings,
                                stats = ratingStatsMap[near.id],
                                onClick = { onOpenPlace(near.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoLine(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

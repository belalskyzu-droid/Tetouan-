package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.AppLanguage
import com.example.core.OfflinePrefsSnapshot
import com.example.core.UiStrings
import com.example.data.model.AppRating
import com.example.data.model.AppRatingStats
import com.example.data.model.AppStats
import com.example.data.model.PartnerPlan
import com.example.data.model.Place
import com.example.data.model.PlaceRatingStats
import com.example.data.offline.OfflineDownloadState
import com.example.ui.components.AppRatingSectionCard
import com.example.ui.components.OfflinePackCard
import com.example.ui.components.PlaceCard
import com.example.ui.theme.HeritageBrass

@Composable
fun ProfileScreen(
    displayName: String,
    email: String?,
    photoUrl: String?,
    isAdmin: Boolean,
    favoritePlaces: List<Place>,
    ratingStats: Map<String, PlaceRatingStats>,
    partnerPlans: List<PartnerPlan>,
    prefs: OfflinePrefsSnapshot,
    downloadState: OfflineDownloadState,
    isOnline: Boolean,
    lang: AppLanguage,
    strings: UiStrings,
    onOpenPlace: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onDownloadOffline: () -> Unit,
    onCancelOffline: () -> Unit,
    onDeleteOffline: () -> Unit,
    onToggleForceOffline: (Boolean) -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit,
    appStats: AppStats,
    appRatingStats: AppRatingStats,
    currentUserAppRating: AppRating?,
    onOpenAppRating: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    if (!photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = displayName,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (!email.isNullOrBlank()) {
                            Text(
                                text = email,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenLanguagePicker,
                        modifier = Modifier.testTag("profile_language_button")
                    ) {
                        Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(lang.code.uppercase())
                    }
                }
            }
        }

        // Offline Mode Pack Manager
        item {
            OfflinePackCard(
                prefs = prefs,
                downloadState = downloadState,
                isOnline = isOnline,
                strings = strings,
                onDownload = onDownloadOffline,
                onCancel = onCancelOffline,
                onDelete = onDeleteOffline,
                onToggleForceOffline = onToggleForceOffline
            )
        }

        // App Rating & Community Visitor Stats
        item {
            AppRatingSectionCard(
                appStats = appStats,
                appRatingStats = appRatingStats,
                currentUserRating = currentUserAppRating,
                strings = strings,
                onOpenRatingDialog = onOpenAppRating
            )
        }

        // Admin Dashboard shortcut (visible only to verified admins)
        if (isAdmin) {
            item {
                Button(
                    onClick = onOpenAdmin,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("open_admin_button")
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text(strings.adminDashboard, style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        // Creator-Program-Compliant Partner Tiers (Direct sponsorships, ZERO ad SDKs)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = HeritageBrass)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.partnerPlansTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.partnerPlansSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    partnerPlans.forEach { plan ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.AR) plan.titleAr else plan.titleEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = plan.priceLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Saved Favorites
        item {
            Text(
                text = strings.favoritesTitle,
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (favoritePlaces.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.noFavorites,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(favoritePlaces, key = { "fav_${it.id}" }) { place ->
                PlaceCard(
                    place = place,
                    lang = lang,
                    strings = strings,
                    stats = ratingStats[place.id],
                    distanceMeters = null,
                    isFavorite = true,
                    onToggleFavorite = { onToggleFavorite(place.id) },
                    onClick = { onOpenPlace(place.id) }
                )
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.signOut)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

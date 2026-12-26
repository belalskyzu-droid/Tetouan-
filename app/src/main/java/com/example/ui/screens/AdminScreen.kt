package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.UiStrings
import com.example.data.model.AppRating
import com.example.data.model.AppRatingStats
import com.example.data.model.AppStats
import com.example.data.model.Place
import com.example.data.model.PlaceCategory
import com.example.data.model.Review
import com.example.data.model.SponsoredTier
import com.example.data.model.UserProfile
import java.util.Locale

@Composable
fun AdminScreen(
    places: List<Place>,
    reviews: List<Review>,
    users: List<UserProfile>,
    isSubmitting: Boolean,
    lang: AppLanguage,
    strings: UiStrings,
    onBack: () -> Unit,
    onLoadUsers: () -> Unit,
    onSeedCatalog: () -> Unit,
    onSavePlace: (Place, Boolean, () -> Unit) -> Unit,
    onDeletePlace: (String) -> Unit,
    onDeleteReview: (String) -> Unit,
    appStats: AppStats,
    appRatings: List<AppRating>,
    appRatingStats: AppRatingStats,
    onDeleteAppRating: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var tabIndex by remember { mutableIntStateOf(0) }
    var editingPlace by remember { mutableStateOf<Place?>(null) }
    var isNewPlace by remember { mutableStateOf(false) }

    LaunchedEffect(tabIndex) {
        if (tabIndex == 2) onLoadUsers()
    }

    Scaffold(
        floatingActionButton = {
            if (tabIndex == 0) {
                FloatingActionButton(
                    onClick = {
                        isNewPlace = true
                        editingPlace = Place(id = "place_${System.currentTimeMillis()}")
                    },
                    modifier = Modifier.testTag("admin_add_place_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = strings.addPlace)
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.close)
                }
                Text(
                    text = strings.adminDashboard,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }

            TabRow(selectedTabIndex = tabIndex) {
                Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text(strings.adminPlacesTab) })
                Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text(strings.adminReviewsTab) })
                Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text(strings.adminConfigTab) })
            }

            when (tabIndex) {
                0 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Button(
                            onClick = onSeedCatalog,
                            enabled = !isSubmitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_seed_button")
                        ) {
                            Icon(Icons.Rounded.CloudUpload, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.adminSeedButton)
                        }
                    }
                    items(places, key = { it.id }) { place ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = place.localizedName(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${place.category} · ${place.sponsoredTier}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = {
                                    isNewPlace = false
                                    editingPlace = place
                                }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = strings.editPlace)
                                }
                                IconButton(onClick = { onDeletePlace(place.id) }) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = strings.delete,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (reviews.isEmpty()) {
                        item {
                            Text(
                                text = strings.noReviewsYet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        items(reviews, key = { it.id }) { review ->
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${review.userDisplayName} · ${review.stars}★",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(text = review.comment, style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            text = review.placeId,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onDeleteReview(review.id) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = strings.delete,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (appRatings.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${strings.appRatingTitle} (${appRatings.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        items(appRatings, key = { "app_rating_${it.userId.ifBlank { it.id }}" }) { item ->
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${item.userDisplayName} · ${item.stars}★",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        item.comment?.takeIf { it.isNotBlank() }?.let {
                                            Text(text = it, style = MaterialTheme.typography.bodySmall)
                                        }
                                        item.appVersion?.takeIf { it.isNotBlank() }?.let {
                                            Text(
                                                text = "v$it",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onDeleteAppRating(item.userId.ifBlank { item.id }) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = strings.delete,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "${strings.visitorsLabel} & ${strings.appRatingTitle}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${strings.totalVisitsLabel}: ${appStats.totalVisits} · ${strings.uniqueVisitorsLabel}: ${appStats.uniqueVisitors}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = if (appRatingStats.count > 0) {
                                        "${strings.appRatingTitle}: ${String.format(Locale.US, "%.1f", appRatingStats.average)}★ (${appRatingStats.count} ${strings.appRatingsCountSuffix})"
                                    } else {
                                        strings.noAppRatingsYet
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    item {
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Supported Languages (${AppLanguage.entries.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = AppLanguage.entries.joinToString(" · ") { "${it.nativeName} (${it.code})" },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    item {
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Active Categories (${PlaceCategory.entries.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = PlaceCategory.entries.joinToString(" · ") { it.name },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    item {
                        Text(
                            text = "Registered Users (${users.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(users, key = { it.id.ifBlank { it.userId } }) { user ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Text(user.displayName, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${user.email ?: "—"} · ${user.preferredLanguage}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    editingPlace?.let { initial ->
        PlaceEditorDialog(
            initial = initial,
            strings = strings,
            onDismiss = { editingPlace = null },
            onSave = { updated ->
                onSavePlace(updated, isNewPlace) { editingPlace = null }
            }
        )
    }
}

@Composable
private fun PlaceEditorDialog(
    initial: Place,
    strings: UiStrings,
    onDismiss: () -> Unit,
    onSave: (Place) -> Unit
) {
    var nameAr by remember { mutableStateOf(initial.nameAr) }
    var nameEn by remember { mutableStateOf(initial.nameEn) }
    var descAr by remember { mutableStateOf(initial.descriptionAr) }
    var descEn by remember { mutableStateOf(initial.descriptionEn) }
    var latText by remember { mutableStateOf(initial.latitude.toString()) }
    var lonText by remember { mutableStateOf(initial.longitude.toString()) }
    var phone by remember { mutableStateOf(initial.phone.orEmpty()) }
    var hours by remember { mutableStateOf(initial.openingHours.orEmpty()) }
    var imageUrl by remember { mutableStateOf(initial.imageUrl.orEmpty()) }
    var address by remember { mutableStateOf(initial.address.orEmpty()) }
    var medina by remember { mutableStateOf(initial.medina) }
    var featured by remember { mutableStateOf(initial.featured) }
    var categoryIndex by remember { mutableIntStateOf(PlaceCategory.entries.indexOf(initial.categoryEnum).coerceAtLeast(0)) }
    var tierIndex by remember { mutableIntStateOf(SponsoredTier.entries.indexOf(initial.sponsoredTierEnum).coerceAtLeast(0)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.nameEn.isBlank()) strings.addPlace else strings.editPlace) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(value = nameAr, onValueChange = { nameAr = it }, label = { Text("Name (AR)") }, singleLine = true)
                OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("Name (EN)") }, singleLine = true)
                OutlinedTextField(value = descAr, onValueChange = { descAr = it }, label = { Text("Description (AR)") }, maxLines = 3)
                OutlinedTextField(value = descEn, onValueChange = { descEn = it }, label = { Text("Description (EN)") }, maxLines = 3)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = latText, onValueChange = { latText = it }, label = { Text("Lat") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = lonText, onValueChange = { lonText = it }, label = { Text("Lon") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text(strings.addressLabel) }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(strings.phoneLabel) }, singleLine = true)
                OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text(strings.hoursLabel) }, singleLine = true)
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Image URL (https://...)") }, singleLine = true)
                OutlinedButton(
                    onClick = { categoryIndex = (categoryIndex + 1) % PlaceCategory.entries.size },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Category: ${PlaceCategory.entries[categoryIndex].name}")
                }
                OutlinedButton(
                    onClick = { tierIndex = (tierIndex + 1) % SponsoredTier.entries.size },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Tier: ${SponsoredTier.entries[tierIndex].name}")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = medina, onCheckedChange = { medina = it })
                    Text(strings.medinaBadge)
                    Spacer(Modifier.width(12.dp))
                    Checkbox(checked = featured, onCheckedChange = { featured = it })
                    Text("Featured")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    initial.copy(
                        nameAr = nameAr,
                        nameEn = nameEn,
                        descriptionAr = descAr,
                        descriptionEn = descEn,
                        latitude = latText.toDoubleOrNull() ?: initial.latitude,
                        longitude = lonText.toDoubleOrNull() ?: initial.longitude,
                        address = address.ifBlank { null },
                        phone = phone.ifBlank { null },
                        openingHours = hours.ifBlank { null },
                        imageUrl = imageUrl.ifBlank { null },
                        category = PlaceCategory.entries[categoryIndex].name,
                        sponsoredTier = SponsoredTier.entries[tierIndex].name,
                        medina = medina,
                        featured = featured
                    )
                )
            }) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}

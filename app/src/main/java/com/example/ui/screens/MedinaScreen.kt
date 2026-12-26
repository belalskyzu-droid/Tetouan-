package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AppLanguage
import com.example.core.LocationUtils
import com.example.core.UiStrings
import com.example.data.model.Place
import com.example.data.model.PlaceCategory
import com.example.data.model.PlaceRatingStats
import com.example.ui.UserCoords
import com.example.ui.components.EasyBackHeader
import com.example.ui.components.MoorishArchShape
import com.example.ui.components.PlaceCard
import com.example.ui.components.SevenGatesRibbon
import com.example.ui.theme.HeritageBrass

private enum class MedinaFilter { ALL, MOSQUES, SHRINES, LANDMARKS, SOUKS, PLAZAS }

@Composable
fun MedinaScreen(
    places: List<Place>,
    ratingStats: Map<String, PlaceRatingStats>,
    favorites: Set<String>,
    userLocation: UserCoords?,
    lang: AppLanguage,
    strings: UiStrings,
    onToggleFavorite: (String) -> Unit,
    onOpenPlace: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var filter by remember { mutableStateOf(MedinaFilter.ALL) }
    val medinaPlaces = remember(places, filter) {
        places.filter { it.medina }.filter { place ->
            when (filter) {
                MedinaFilter.ALL -> true
                MedinaFilter.MOSQUES -> place.categoryEnum == PlaceCategory.MOSQUES
                MedinaFilter.SHRINES -> place.categoryEnum == PlaceCategory.SHRINES
                MedinaFilter.LANDMARKS -> place.categoryEnum == PlaceCategory.MEDINA || place.categoryEnum == PlaceCategory.ATTRACTIONS
                MedinaFilter.SOUKS -> place.categoryEnum == PlaceCategory.SOUKS
                MedinaFilter.PLAZAS -> place.id.contains("hassan") || place.id.contains("bab_")
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            EasyBackHeader(
                title = strings.navMedina,
                subtitle = "${medinaPlaces.size} ${strings.placesCountSuffix}",
                strings = strings,
                onBack = onBack,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 10.dp)
            )
        }
        item {
            val archShape = remember {
                MoorishArchShape(archHeightFraction = 0.25f, bottomCornerRadius = 26.dp)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(220.dp)
                    .clip(archShape)
                    .border(2.dp, HeritageBrass.copy(alpha = 0.72f), archShape)
            ) {
                val medinaPreview = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_tetouan_gate_1798320381143)
                } else null
                AsyncImage(
                    model = R.drawable.img_tetouan_gate_1798320381143,
                    contentDescription = strings.medinaHeroTitle,
                    placeholder = medinaPreview,
                    error = medinaPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xFF0A243E).copy(alpha = 0.90f))
                            )
                        )
                )
                Surface(
                    color = HeritageBrass,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 18.dp)
                ) {
                    Text(
                        text = "UNESCO · 1997",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Text(
                        text = strings.medinaHeroTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.medinaHeroBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 3
                    )
                }
            }
        }
        item {
            SevenGatesRibbon(
                places = places,
                lang = lang,
                onOpenGate = onOpenPlace,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val items = listOf(
                    MedinaFilter.ALL to strings.medinaAll,
                    MedinaFilter.MOSQUES to strings.medinaMosques,
                    MedinaFilter.SHRINES to strings.medinaShrines,
                    MedinaFilter.LANDMARKS to strings.medinaLandmarks,
                    MedinaFilter.SOUKS to strings.medinaSouks,
                    MedinaFilter.PLAZAS to strings.medinaPlazas
                )
                items(items) { (key, label) ->
                    FilterChip(
                        selected = filter == key,
                        onClick = { filter = key },
                        label = { Text(label) },
                        modifier = Modifier.testTag("medina_filter_${key.name}")
                    )
                }
            }
        }

        items(medinaPlaces, key = { it.id }) { place ->
            val dist = userLocation?.let {
                LocationUtils.distanceMeters(it.lat, it.lon, place.latitude, place.longitude)
            }
            PlaceCard(
                place = place,
                lang = lang,
                strings = strings,
                stats = ratingStats[place.id],
                distanceMeters = dist,
                isFavorite = favorites.contains(place.id),
                onToggleFavorite = { onToggleFavorite(place.id) },
                onClick = { onOpenPlace(place.id) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.core.OfflinePrefsSnapshot
import com.example.core.UiStrings
import com.example.core.categoryLabel
import com.example.data.model.AppRating
import com.example.data.model.AppRatingStats
import com.example.data.model.AppStats
import com.example.data.model.Place
import com.example.data.model.PlaceCategory
import com.example.data.model.PlaceRatingStats
import com.example.data.model.SponsoredTier
import com.example.ui.UserCoords
import com.example.ui.components.AppRatingSectionCard
import com.example.ui.components.CategoryAppIconGrid
import com.example.ui.components.CategorySquircleBadge
import com.example.ui.components.CommunityStatsStrip
import com.example.ui.components.EasyBackHeader
import com.example.ui.components.FeaturedPlaceCard
import com.example.ui.components.MoorishArchShape
import com.example.ui.components.OfflineActiveBanner
import com.example.ui.components.OnlineOfflinePill
import com.example.ui.components.PlaceCard
import com.example.ui.components.SevenGatesRibbon
import com.example.ui.components.ZelligeDivider
import com.example.ui.components.ZelligeStarMark
import com.example.ui.theme.HeritageBrass

@Composable
fun HomeScreen(
    places: List<Place>,
    ratingStats: Map<String, PlaceRatingStats>,
    favorites: Set<String>,
    selectedCategory: PlaceCategory?,
    searchQuery: String,
    userLocation: UserCoords?,
    isOfflineEffective: Boolean,
    prefs: OfflinePrefsSnapshot,
    lang: AppLanguage,
    strings: UiStrings,
    onSelectCategory: (PlaceCategory?) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenPlace: (String) -> Unit,
    onOpenMedina: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onOpenOfflineManager: () -> Unit,
    appStats: AppStats,
    appRatingStats: AppRatingStats,
    currentUserAppRating: AppRating?,
    onOpenAppRating: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var sectionMode by remember { mutableStateOf(HomeSectionMode.DASHBOARD) }
    var partnersFilter by remember { mutableStateOf(PartnersCafesFilter.ALL) }
    val isPartnersMode = sectionMode == HomeSectionMode.PARTNERS_CAFES
    val isBrowsingCategoryOrSearch = sectionMode != HomeSectionMode.DASHBOARD ||
        selectedCategory != null || searchQuery.isNotBlank()

    // Effortless system back returns from any focused section/category/search to the main dashboard
    BackHandler(enabled = isBrowsingCategoryOrSearch) {
        sectionMode = HomeSectionMode.DASHBOARD
        partnersFilter = PartnersCafesFilter.ALL
        if (selectedCategory != null) onSelectCategory(null)
        if (searchQuery.isNotBlank()) onSearchChange("")
    }

    val countsByCategory = remember(places) {
        places.groupingBy { it.categoryEnum }.eachCount()
    }
    val localPartnersList = remember(places) {
        places.filter { isLocalPartnerPlace(it) }
    }
    val cafesList = remember(places) {
        places.filter { isCafePlace(it) }
    }
    val partnersAndCafesCombined = remember(places) {
        places.filter { isLocalPartnerPlace(it) || isCafePlace(it) }
    }
    val featured = remember(places) { localPartnersList }
    val filtered = remember(places, selectedCategory, searchQuery, lang, sectionMode, partnersFilter) {
        val base = if (sectionMode == HomeSectionMode.PARTNERS_CAFES) {
            when (partnersFilter) {
                PartnersCafesFilter.ALL -> partnersAndCafesCombined
                PartnersCafesFilter.PARTNERS -> localPartnersList
                PartnersCafesFilter.CAFES -> cafesList
            }
        } else {
            places
        }
        base.filter { place ->
            val catOk = sectionMode == HomeSectionMode.PARTNERS_CAFES ||
                selectedCategory == null || place.categoryEnum == selectedCategory
            val q = searchQuery.trim().lowercase()
            val queryOk = q.isEmpty() ||
                place.localizedName(lang).lowercase().contains(q) ||
                place.localizedDescription(lang).lowercase().contains(q) ||
                place.nameEn.lowercase().contains(q) ||
                place.nameFr.lowercase().contains(q) ||
                place.nameEs.lowercase().contains(q) ||
                place.nameAr.contains(q) ||
                place.address?.lowercase()?.contains(q) == true
            catOk && queryOk
        }
    }
    val topRated = remember(places, ratingStats) {
        places.filter { (ratingStats[it.id]?.count ?: 0) > 0 }
            .sortedByDescending { ratingStats[it.id]?.average ?: 0.0 }
            .take(5)
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp, bottom = 8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ZelligeStarMark(size = 18.dp, tint = HeritageBrass)
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = strings.tagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OnlineOfflinePill(
                        isOffline = isOfflineEffective,
                        strings = strings,
                        onClick = onOpenOfflineManager
                    )
                    IconButton(
                        onClick = onOpenLanguagePicker,
                        modifier = Modifier.testTag("home_language_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = strings.languageTitle,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                ZelligeDivider(height = 7.dp)
            }
        }

        if (isOfflineEffective) {
            item {
                OfflineActiveBanner(
                    strings = strings,
                    onOpenManager = onOpenOfflineManager,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Focused Back Header when inside Partners & Cafés, All-in-One, or a category
        if (sectionMode != HomeSectionMode.DASHBOARD || selectedCategory != null) {
            item {
                val activeCat = selectedCategory
                val headerTitle = when {
                    isPartnersMode -> partnersCafesTitle(lang)
                    activeCat != null -> categoryLabel(activeCat, lang)
                    else -> when (lang) {
                        AppLanguage.AR -> "الكل في قسم واحد"
                        AppLanguage.FR -> "Tout dans une section"
                        AppLanguage.ES -> "Todo en una sección"
                        AppLanguage.DE -> "Alles an einem Ort"
                        AppLanguage.IT -> "Tutto in un'unica sezione"
                        AppLanguage.EN -> "All Places in One Section"
                    }
                }
                EasyBackHeader(
                    title = headerTitle,
                    subtitle = "${filtered.size} ${strings.placesCountSuffix}",
                    strings = strings,
                    onBack = {
                        sectionMode = HomeSectionMode.DASHBOARD
                        partnersFilter = PartnersCafesFilter.ALL
                        onSelectCategory(null)
                        onSearchChange("")
                    },
                    leadingBadge = {
                        when {
                            isPartnersMode -> Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = HeritageBrass,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalCafe,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            activeCat != null -> CategorySquircleBadge(
                                category = activeCat,
                                size = 38.dp,
                                iconSize = 20.dp
                            )
                            else -> Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.GridView,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    },
                    trailingAction = {
                        if (!isPartnersMode && activeCat != null) {
                            TextButton(
                                onClick = {
                                    sectionMode = HomeSectionMode.ALL_IN_ONE
                                    onSelectCategory(null)
                                    onSearchChange("")
                                },
                                modifier = Modifier.testTag("home_show_all_button")
                            ) {
                                Text(strings.allCategories)
                            }
                        }
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Arched Seven Gates Hero Banner shown on main dashboard only
        if (!isBrowsingCategoryOrSearch) {
            item {
                val heroArchShape = remember {
                    MoorishArchShape(archHeightFraction = 0.26f, bottomCornerRadius = 26.dp)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(206.dp)
                        .clip(heroArchShape)
                        .border(2.dp, HeritageBrass.copy(alpha = 0.7f), heroArchShape)
                ) {
                    val heroPreview = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_seven_gates_hero_1798321205613)
                    } else null
                    AsyncImage(
                        model = R.drawable.img_seven_gates_hero_1798321205613,
                        contentDescription = strings.discoverTetouan,
                        placeholder = heroPreview,
                        error = heroPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xFF0A243E).copy(alpha = 0.88f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = strings.discoverTetouan,
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onOpenMedina,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary
                                ),
                                modifier = Modifier.testTag("hero_explore_medina_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalance,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(strings.navMedina)
                            }
                            OutlinedButton(
                                onClick = onOpenOfflineManager,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White.copy(alpha = 0.16f),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("hero_offline_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (prefs.hasPack) strings.offlineStatus else strings.downloadPack)
                            }
                        }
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
                CommunityStatsStrip(
                    appStats = appStats,
                    appRatingStats = appRatingStats,
                    placesCount = places.size,
                    strings = strings,
                    onRateAppClick = {
                        onOpenAppRating(currentUserAppRating?.stars ?: 5)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Quick Search input always accessible
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(strings.searchHint) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.close)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_search_input")
            )
        }

        // Horizontal instant filter bar inside focused views
        if (isBrowsingCategoryOrSearch && isPartnersMode) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, HeritageBrass.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = HeritageBrass,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = partnersCafesTitle(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.partnerPlansSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = partnersFilter == PartnersCafesFilter.ALL,
                                onClick = { partnersFilter = PartnersCafesFilter.ALL },
                                label = { Text("${strings.allCategories} (${partnersAndCafesCombined.size})") },
                                modifier = Modifier.testTag("partners_filter_ALL")
                            )
                        }
                        item {
                            FilterChip(
                                selected = partnersFilter == PartnersCafesFilter.PARTNERS,
                                onClick = { partnersFilter = PartnersCafesFilter.PARTNERS },
                                label = { Text("${partnersOnlyLabel(lang)} (${localPartnersList.size})") },
                                modifier = Modifier.testTag("partners_filter_PARTNERS")
                            )
                        }
                        item {
                            FilterChip(
                                selected = partnersFilter == PartnersCafesFilter.CAFES,
                                onClick = { partnersFilter = PartnersCafesFilter.CAFES },
                                label = { Text("${cafesOnlyLabel(lang)} (${cafesList.size})") },
                                modifier = Modifier.testTag("partners_filter_CAFES")
                            )
                        }
                    }
                }
            }
        } else if (isBrowsingCategoryOrSearch) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = {
                                sectionMode = HomeSectionMode.ALL_IN_ONE
                                onSelectCategory(null)
                            },
                            label = { Text("${strings.allCategories} (${places.size})") },
                            modifier = Modifier.testTag("unified_filter_ALL")
                        )
                    }
                    items(PlaceCategory.entries) { cat ->
                        val catCount = countsByCategory[cat] ?: 0
                        if (catCount > 0) {
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = {
                                    sectionMode = HomeSectionMode.ALL_IN_ONE
                                    onSelectCategory(if (selectedCategory == cat) null else cat)
                                },
                                label = { Text("${categoryLabel(cat, lang)} ($catCount)") },
                                modifier = Modifier.testTag("unified_filter_${cat.name}")
                            )
                        }
                    }
                }
            }
        }

        // Gate-arch-styled Category Launcher Grid on main dashboard
        if (!isBrowsingCategoryOrSearch) {
            item {
                val allInOneTitle = when (lang) {
                    AppLanguage.AR -> "جمع الكل في قسم واحد"
                    AppLanguage.FR -> "Tout dans une seule section"
                    AppLanguage.ES -> "Todo en una sola sección"
                    AppLanguage.DE -> "Alle Orte an einem Ort"
                    AppLanguage.IT -> "Tutto in un'unica sezione"
                    AppLanguage.EN -> "All Places in One Section"
                }
                val allInOneSubtitle = when (lang) {
                    AppLanguage.AR -> "تصفح جميع المعالم والفنادق والمقاهي والشواطئ والصرافات والمؤسسات (${places.size})"
                    AppLanguage.FR -> "Parcourir tous les lieux, hôtels, cafés, plages et services (${places.size})"
                    AppLanguage.ES -> "Explora todos los lugares, hoteles, cafés, playas y servicios (${places.size})"
                    AppLanguage.DE -> "Alle Orte, Hotels, Cafés, Strände und Services (${places.size})"
                    AppLanguage.IT -> "Esplora tutti i luoghi, hotel, caffè, spiagge e servizi (${places.size})"
                    AppLanguage.EN -> "Browse every landmark, hotel, café, beach & service (${places.size})"
                }
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, HeritageBrass.copy(alpha = 0.3f)),
                    tonalElevation = 1.dp,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column {
                        ZelligeDivider(height = 6.dp)
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)) {
                            // Prominent single unified "All in One" entry card
                            Surface(
                                onClick = {
                                    onSelectCategory(null)
                                    onSearchChange("")
                                    sectionMode = HomeSectionMode.ALL_IN_ONE
                                },
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.primary,
                                border = BorderStroke(1.5.dp, HeritageBrass.copy(alpha = 0.72f)),
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp)
                                    .testTag("home_all_in_one_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = HeritageBrass,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.GridView,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = allInOneTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = allInOneSubtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.88f),
                                            maxLines = 2
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            // Dedicated "Local Partners & Cafés" entry card
                            Surface(
                                onClick = {
                                    onSelectCategory(null)
                                    onSearchChange("")
                                    partnersFilter = PartnersCafesFilter.ALL
                                    sectionMode = HomeSectionMode.PARTNERS_CAFES
                                },
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.secondary,
                                border = BorderStroke(1.5.dp, HeritageBrass.copy(alpha = 0.72f)),
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp)
                                    .testTag("home_partners_cafes_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = HeritageBrass,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocalCafe,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = partnersCafesTitle(lang),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "${partnersOnlyLabel(lang)} (${localPartnersList.size}) · ${cafesOnlyLabel(lang)} (${cafesList.size})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.90f),
                                            maxLines = 1
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ZelligeStarMark(size = 15.dp, tint = HeritageBrass)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = strings.categoriesTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "${places.size} ${strings.placesCountSuffix}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            CategoryAppIconGrid(
                                categories = PlaceCategory.entries,
                                countsByCategory = countsByCategory,
                                selectedCategory = selectedCategory,
                                lang = lang,
                                onSelect = { cat ->
                                    sectionMode = HomeSectionMode.ALL_IN_ONE
                                    onSelectCategory(cat)
                                }
                            )
                        }
                    }
                }
            }
        }

        if (!isBrowsingCategoryOrSearch && featured.isNotEmpty()) {
            item {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = partnersCafesTitle(lang),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                onSelectCategory(null)
                                onSearchChange("")
                                partnersFilter = PartnersCafesFilter.ALL
                                sectionMode = HomeSectionMode.PARTNERS_CAFES
                            },
                            modifier = Modifier.testTag("featured_open_partners_cafes_button")
                        ) {
                            Text(strings.allCategories)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(featured, key = { it.id }) { place ->
                            FeaturedPlaceCard(
                                place = place,
                                lang = lang,
                                strings = strings,
                                stats = ratingStats[place.id],
                                onClick = { onOpenPlace(place.id) }
                            )
                        }
                    }
                }
            }
        }

        if (topRated.isNotEmpty() && !isBrowsingCategoryOrSearch) {
            item {
                Column {
                    Text(
                        text = strings.topRatedTitle,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(topRated, key = { "top_${it.id}" }) { place ->
                            FeaturedPlaceCard(
                                place = place,
                                lang = lang,
                                strings = strings,
                                stats = ratingStats[place.id],
                                onClick = { onOpenPlace(place.id) }
                            )
                        }
                    }
                }
            }
        }

        if (!isBrowsingCategoryOrSearch) {
            item {
                AppRatingSectionCard(
                    appStats = appStats,
                    appRatingStats = appRatingStats,
                    currentUserRating = currentUserAppRating,
                    strings = strings,
                    onOpenRatingDialog = onOpenAppRating,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        if (!isPartnersMode && selectedCategory == null) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = if (userLocation != null) strings.nearbyTitle else strings.allCategories,
                        style = MaterialTheme.typography.titleLarge
                    )
                    if (searchQuery.isNotBlank()) {
                        TextButton(onClick = { onSearchChange("") }) {
                            Text(strings.backLabel)
                        }
                    }
                }
            }
        }

        val sortedList = if (userLocation != null) {
            filtered.sortedBy {
                LocationUtils.distanceMeters(userLocation.lat, userLocation.lon, it.latitude, it.longitude)
            }
        } else filtered

        if (sortedList.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = strings.emptyResults,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
        } else {
            items(sortedList, key = { it.id }) { place ->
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
}

private enum class HomeSectionMode {
    DASHBOARD,
    ALL_IN_ONE,
    PARTNERS_CAFES
}

private enum class PartnersCafesFilter {
    ALL,
    PARTNERS,
    CAFES
}

private fun isLocalPartnerPlace(place: Place): Boolean =
    place.featured || place.sponsoredTier != SponsoredTier.NONE.name

private fun isCafePlace(place: Place): Boolean =
    place.id.startsWith("cafe_") ||
        place.nameAr.contains("مقهى") ||
        place.nameAr.contains("مقاهي") ||
        place.nameFr.lowercase().contains("café") ||
        place.nameEn.lowercase().contains("café") ||
        place.nameEn.lowercase().contains("cafe")

private fun partnersCafesTitle(lang: AppLanguage): String = when (lang) {
    AppLanguage.AR -> "الشركاء المحليون والمقاهي"
    AppLanguage.FR -> "Partenaires locaux & Cafés"
    AppLanguage.ES -> "Socios locales y Cafés"
    AppLanguage.DE -> "Lokale Partner & Cafés"
    AppLanguage.IT -> "Partner locali e Caffè"
    AppLanguage.EN -> "Local Partners & Cafés"
}

private fun partnersOnlyLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.AR -> "الشركاء المحليون"
    AppLanguage.FR -> "Partenaires locaux"
    AppLanguage.ES -> "Socios locales"
    AppLanguage.DE -> "Lokale Partner"
    AppLanguage.IT -> "Partner locali"
    AppLanguage.EN -> "Local Partners"
}

private fun cafesOnlyLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.AR -> "المقاهي"
    AppLanguage.FR -> "Cafés"
    AppLanguage.ES -> "Cafés"
    AppLanguage.DE -> "Cafés"
    AppLanguage.IT -> "Caffè"
    AppLanguage.EN -> "Cafés"
}

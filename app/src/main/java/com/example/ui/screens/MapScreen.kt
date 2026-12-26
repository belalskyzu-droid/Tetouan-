package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Looper
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.core.AppLanguage
import com.example.core.LocationUtils
import com.example.core.OfflinePrefsSnapshot
import com.example.core.UiStrings
import com.example.core.categoryLabel
import com.example.data.model.Place
import com.example.data.model.PlaceCategory
import com.example.data.model.PlaceRatingStats
import com.example.ui.UserCoords
import com.example.ui.components.OnlineOfflinePill
import com.example.ui.components.PlaceImage
import com.example.ui.components.RatingSummaryChip
import com.example.ui.components.ZelligeDivider
import com.example.ui.theme.HeritageBrass
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

@SuppressLint("MissingPermission")
@Composable
fun MapScreen(
    places: List<Place>,
    ratingStats: Map<String, PlaceRatingStats>,
    userLocation: UserCoords?,
    isOfflineEffective: Boolean,
    prefs: OfflinePrefsSnapshot,
    focusPlaceId: String?,
    lang: AppLanguage,
    strings: UiStrings,
    onLocationUpdated: (Double, Double) -> Unit,
    onOpenPlace: (String) -> Unit,
    onOpenOfflineManager: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<PlaceCategory?>(null) }
    var selectedPlace by remember(focusPlaceId, places) {
        mutableStateOf(places.firstOrNull { it.id == focusPlaceId } ?: places.firstOrNull())
    }
    var showGpsConsentDialog by remember { mutableStateOf(false) }
    var pendingWalkAfterPermission by remember { mutableStateOf(false) }
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }

    // Real foreground GPS walking mode state (zero background tracking)
    var isWalkingMode by remember { mutableStateOf(false) }
    var autoFollowWalker by remember { mutableStateOf(true) }
    var walkedMeters by remember { mutableDoubleStateOf(0.0) }
    val walkTrailPoints = remember { mutableStateListOf<GeoPoint>() }

    fun hasLocationPermission(): Boolean {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return hasFine || hasCoarse
    }

    var hasLocationPerm by remember { mutableStateOf(hasLocationPermission()) }
    val fusedClient = remember(context) { LocationServices.getFusedLocationProviderClient(context) }

    fun fetchCurrentLocationAndCenter() {
        runCatching {
            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        onLocationUpdated(loc.latitude, loc.longitude)
                        mapViewRef?.controller?.animateTo(GeoPoint(loc.latitude, loc.longitude))
                        mapViewRef?.controller?.setZoom(if (isWalkingMode) 17.5 else 15.5)
                    } else {
                        fusedClient.lastLocation.addOnSuccessListener { last ->
                            if (last != null) {
                                onLocationUpdated(last.latitude, last.longitude)
                                mapViewRef?.controller?.animateTo(GeoPoint(last.latitude, last.longitude))
                            }
                        }
                    }
                }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPerm = granted
        if (granted) {
            if (pendingWalkAfterPermission) {
                pendingWalkAfterPermission = false
                walkedMeters = 0.0
                walkTrailPoints.clear()
                autoFollowWalker = true
                isWalkingMode = true
            }
            fetchCurrentLocationAndCenter()
        } else {
            pendingWalkAfterPermission = false
        }
    }

    fun requestOrLocate(startWalk: Boolean = false) {
        if (hasLocationPermission()) {
            hasLocationPerm = true
            if (startWalk) {
                walkedMeters = 0.0
                walkTrailPoints.clear()
                autoFollowWalker = true
                isWalkingMode = true
            }
            fetchCurrentLocationAndCenter()
        } else {
            pendingWalkAfterPermission = startWalk
            showGpsConsentDialog = true
        }
    }

    fun toggleWalkingMode() {
        if (isWalkingMode) {
            isWalkingMode = false
        } else {
            requestOrLocate(startWalk = true)
        }
    }

    // Continuous foreground-only GPS updates while Walking Mode is enabled
    DisposableEffect(isWalkingMode, hasLocationPerm) {
        if (!isWalkingMode || !hasLocationPerm) {
            onDispose { }
        } else {
            val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2500L)
                .setMinUpdateIntervalMillis(1500L)
                .setMinUpdateDistanceMeters(3f)
                .build()

            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    val loc = result.lastLocation ?: return
                    // Accept first fix even if coarse; filter noisy jumps afterwards
                    if (walkTrailPoints.isNotEmpty() && loc.hasAccuracy() && loc.accuracy > 50f) return
                    val point = GeoPoint(loc.latitude, loc.longitude)
                    val prev = walkTrailPoints.lastOrNull()
                    if (prev == null) {
                        walkTrailPoints.add(point)
                    } else {
                        val delta = LocationUtils.distanceMeters(
                            prev.latitude, prev.longitude, point.latitude, point.longitude
                        )
                        if (delta in 2.5..120.0) {
                            walkedMeters += delta
                            walkTrailPoints.add(point)
                            if (walkTrailPoints.size > 300) {
                                walkTrailPoints.removeAt(0)
                            }
                        }
                    }
                    onLocationUpdated(loc.latitude, loc.longitude)
                    if (autoFollowWalker) {
                        mapViewRef?.controller?.animateTo(point)
                        if ((mapViewRef?.zoomLevelDouble ?: 14.0) < 16.5) {
                            mapViewRef?.controller?.setZoom(17.5)
                        }
                    }
                }
            }

            runCatching {
                fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
            }
            onDispose {
                runCatching { fusedClient.removeLocationUpdates(callback) }
            }
        }
    }

    val visiblePlaces = remember(places, selectedCategory) {
        places.filter { selectedCategory == null || it.categoryEnum == selectedCategory }
    }

    DisposableEffect(Unit) {
        onDispose { mapViewRef?.onDetach() }
    }

    LaunchedEffect(focusPlaceId, mapViewRef) {
        val target = places.firstOrNull { it.id == focusPlaceId } ?: return@LaunchedEffect
        selectedPlace = target
        mapViewRef?.controller?.let { ctrl ->
            ctrl.setZoom(16.0)
            ctrl.animateTo(GeoPoint(target.latitude, target.longitude))
        }
    }

    val walkDistanceRemaining = if (isWalkingMode && userLocation != null && selectedPlace != null) {
        LocationUtils.distanceMeters(
            userLocation.lat, userLocation.lon,
            selectedPlace!!.latitude, selectedPlace!!.longitude
        )
    } else null

    val walkBearingLabel = if (isWalkingMode && userLocation != null && selectedPlace != null) {
        val deg = LocationUtils.bearingDegrees(
            userLocation.lat, userLocation.lon,
            selectedPlace!!.latitude, selectedPlace!!.longitude
        )
        "${LocationUtils.compassDirection(deg)} · ${deg.toInt()}°"
    } else null

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    setUseDataConnection(!isOfflineEffective)
                    controller.setZoom(14.0)
                    val initial = selectedPlace?.let { GeoPoint(it.latitude, it.longitude) }
                        ?: GeoPoint(LocationUtils.TETOUAN_CENTER_LAT, LocationUtils.TETOUAN_CENTER_LON)
                    controller.setCenter(initial)
                    mapViewRef = this
                }
            },
            update = { mapView ->
                mapView.setUseDataConnection(!isOfflineEffective)
                mapView.overlays.clear()

                // Walked breadcrumb trail polyline (Rif emerald-teal)
                if (isWalkingMode && walkTrailPoints.size >= 2) {
                    val trail = Polyline(mapView).apply {
                        setPoints(walkTrailPoints.toList())
                        outlinePaint.color = AndroidColor.parseColor("#1E7563")
                        outlinePaint.strokeWidth = 10f
                        outlinePaint.isAntiAlias = true
                    }
                    mapView.overlays.add(trail)
                }

                // Active straight-line guide vector from live walker position to selected destination
                if (isWalkingMode && userLocation != null && selectedPlace != null) {
                    val guideLine = Polyline(mapView).apply {
                        setPoints(
                            listOf(
                                GeoPoint(userLocation.lat, userLocation.lon),
                                GeoPoint(selectedPlace!!.latitude, selectedPlace!!.longitude)
                            )
                        )
                        outlinePaint.color = AndroidColor.parseColor("#0F4C81")
                        outlinePaint.strokeWidth = 7f
                        outlinePaint.alpha = 200
                        outlinePaint.isAntiAlias = true
                    }
                    mapView.overlays.add(guideLine)
                }

                visiblePlaces.forEach { place ->
                    val marker = Marker(mapView).apply {
                        position = GeoPoint(place.latitude, place.longitude)
                        title = place.localizedName(lang)
                        snippet = categoryLabel(place.categoryEnum, lang)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        setOnMarkerClickListener { _, _ ->
                            selectedPlace = place
                            if (!isWalkingMode) {
                                mapView.controller.animateTo(position)
                            }
                            true
                        }
                    }
                    mapView.overlays.add(marker)
                }

                userLocation?.let { loc ->
                    val userMarker = Marker(mapView).apply {
                        position = GeoPoint(loc.lat, loc.lon)
                        title = if (isWalkingMode) strings.walkModeActive else strings.centerOnMe
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    }
                    mapView.overlays.add(userMarker)
                }
                mapView.invalidate()
            },
            modifier = Modifier
                .fillMaxSize()
                .testTag("tetouan_osm_map")
        )

        // Top controls: Title, Offline status pill, Category filters, and live Walk Mode HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(50),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                    ),
                    border = BorderStroke(1.dp, HeritageBrass.copy(alpha = 0.35f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("map_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.backLabel,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = strings.mapTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = 14.dp)
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                OnlineOfflinePill(
                    isOffline = isOfflineEffective,
                    strings = strings,
                    onClick = onOpenOfflineManager
                )
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(strings.allCategories) }
                    )
                }
                items(PlaceCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(categoryLabel(cat, lang)) }
                    )
                }
            }

            // Live GPS Walking Mode HUD
            if (isWalkingMode) {
                val arrived = walkDistanceRemaining != null && walkDistanceRemaining < 30.0
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (arrived) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                    border = BorderStroke(
                        1.5.dp,
                        if (arrived) MaterialTheme.colorScheme.secondary else HeritageBrass.copy(alpha = 0.6f)
                    ),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .testTag("walk_mode_hud")
                ) {
                    Column {
                        ZelligeDivider(height = 5.dp)
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = if (arrived) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.DirectionsWalk,
                                    contentDescription = null,
                                    tint = if (arrived) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (arrived) strings.walkArrivedLabel else strings.walkModeActive,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (userLocation == null) {
                                            strings.waitingForGps
                                        } else {
                                            selectedPlace?.localizedName(lang).orEmpty()
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                TextButton(
                                    onClick = { autoFollowWalker = !autoFollowWalker },
                                    modifier = Modifier.testTag("walk_follow_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (autoFollowWalker) Icons.Rounded.MyLocation else Icons.Rounded.NearMe,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (autoFollowWalker) strings.followMeLabel else strings.freePanLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                }
                                IconButton(
                                    onClick = { isWalkingMode = false },
                                    modifier = Modifier.testTag("walk_mode_stop_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = strings.stopWalkMode,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            if (userLocation != null) {
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (walkDistanceRemaining != null) {
                                        WalkHudMetric(
                                            label = strings.walkDistanceLabel,
                                            value = LocationUtils.formatDistance(walkDistanceRemaining)
                                        )
                                        WalkHudMetric(
                                            label = strings.walkTimeLabel,
                                            value = "~${LocationUtils.estimateWalkMinutes(walkDistanceRemaining)} ${strings.minutesShort}"
                                        )
                                    }
                                    if (walkBearingLabel != null) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.Explore,
                                                contentDescription = null,
                                                tint = HeritageBrass,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = walkBearingLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    WalkHudMetric(
                                        label = strings.walkSessionLabel,
                                        value = LocationUtils.formatDistance(walkedMeters)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Right floating map actions
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.End,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 14.dp)
        ) {
            SmallFloatingActionButton(
                onClick = onOpenOfflineManager,
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.testTag("map_offline_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudDownload,
                    contentDescription = strings.offlineModeTitle,
                    tint = if (prefs.hasPack) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                )
            }
            SmallFloatingActionButton(
                onClick = {
                    autoFollowWalker = false
                    mapViewRef?.controller?.animateTo(
                        GeoPoint(LocationUtils.TETOUAN_CENTER_LAT, LocationUtils.TETOUAN_CENTER_LON)
                    )
                    mapViewRef?.controller?.setZoom(14.0)
                },
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.testTag("map_center_tetouan_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CenterFocusStrong,
                    contentDescription = strings.centerTetouan,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            FloatingActionButton(
                onClick = { toggleWalkingMode() },
                containerColor = if (isWalkingMode) MaterialTheme.colorScheme.secondary else HeritageBrass,
                contentColor = Color.White,
                modifier = Modifier.testTag("map_walk_mode_fab")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                    contentDescription = strings.walkModeLabel
                )
            }
            FloatingActionButton(
                onClick = { requestOrLocate(startWalk = false) },
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("map_gps_fab")
            ) {
                Icon(
                    imageVector = if (userLocation != null) Icons.Rounded.MyLocation else Icons.Rounded.GpsFixed,
                    contentDescription = strings.enableGps
                )
            }
        }

        // Selected place preview card at bottom
        selectedPlace?.let { place ->
            val dist = userLocation?.let {
                LocationUtils.distanceMeters(it.lat, it.lon, place.latitude, place.longitude)
            }
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, HeritageBrass.copy(alpha = 0.35f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(14.dp)
                    .testTag("map_selected_card")
            ) {
                Column {
                    ZelligeDivider(height = 5.dp)
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PlaceImage(
                                place = place,
                                contentDescription = place.localizedName(lang),
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = place.localizedName(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = categoryLabel(place.categoryEnum, lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    RatingSummaryChip(stats = ratingStats[place.id], strings = strings)
                                    if (dist != null) {
                                        Text(
                                            text = "${LocationUtils.formatDistance(dist)} ${strings.away}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { onOpenPlace(place.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("map_open_detail_button")
                            ) {
                                Text(strings.viewDetails, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Button(
                                onClick = { requestOrLocate(startWalk = true) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("map_walk_here_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(strings.walkToPlace, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(
                                onClick = {
                                    LocationUtils.openDirections(
                                        context,
                                        place.latitude,
                                        place.longitude,
                                        place.localizedName(lang)
                                    )
                                },
                                modifier = Modifier.testTag("map_directions_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Directions,
                                    contentDescription = strings.directions,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGpsConsentDialog) {
        AlertDialog(
            onDismissRequest = {
                pendingWalkAfterPermission = false
                showGpsConsentDialog = false
            },
            title = { Text(strings.gpsConsentTitle) },
            text = { Text(strings.gpsConsentBody) },
            confirmButton = {
                Button(onClick = {
                    showGpsConsentDialog = false
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }) {
                    Text(strings.allowGps)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingWalkAfterPermission = false
                    showGpsConsentDialog = false
                }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun WalkHudMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

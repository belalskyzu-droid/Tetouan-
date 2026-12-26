package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.signOut
import com.example.core.ConnectivityMonitor
import com.example.core.PreferencesStore
import com.example.core.stringsFor
import com.example.data.local.OfflineDatabase
import com.example.data.offline.OfflinePackManager
import com.example.data.repository.TetouanRepository
import com.example.ui.MainViewModel
import com.example.ui.components.AppRatingDialog
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.OfflinePackSheet
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MapScreen
import com.example.ui.screens.MedinaScreen
import com.example.ui.screens.PlaceDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.TetouanTourismTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private const val ROUTE_HOME = "home"
private const val ROUTE_MEDINA = "medina"
private const val ROUTE_MAP = "map"
private const val ROUTE_PROFILE = "profile"
private const val ROUTE_DETAIL = "detail"
private const val ROUTE_ADMIN = "admin"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppRoot()
        }
    }
}

@Composable
private fun AppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsStore = remember(context) { PreferencesStore(context.applicationContext) }
    val prefsSnapshot by prefsStore.snapshotFlow.collectAsStateWithLifecycle(initialValue = com.example.core.OfflinePrefsSnapshot())
    val language = prefsSnapshot.language

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val layoutDir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        TetouanTourismTheme(isArabic = language.isRtl) {
            val user = currentUser
            if (user == null) {
                AuthScreen(
                    currentLanguage = language,
                    onSelectLanguage = { selected -> scope.launch { prefsStore.setLanguage(selected) } },
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser }
                )
            } else {
                key(user.uid) {
                    AuthenticatedAppShell(
                        currentUserId = user.uid,
                        displayName = user.displayName ?: "Traveler",
                        email = user.email,
                        photoUrl = user.photoUrl?.toString(),
                        prefsStore = prefsStore
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    currentUserId: String,
    displayName: String,
    email: String?,
    photoUrl: String?,
    prefsStore: PreferencesStore
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                val dao = OfflineDatabase.getInstance(app).tetouanDao()
                val repo = TetouanRepository(db, dao)
                val connectivity = ConnectivityMonitor(app)
                val offlineMgr = OfflinePackManager(app, dao, prefsStore)
                MainViewModel(repo, prefsStore, connectivity, offlineMgr, currentUserId)
            }
        }
    )

    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val lang = prefs.language
    val strings = remember(lang) { stringsFor(lang) }
    val places by viewModel.places.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val ratingStats by viewModel.ratingStatsByPlace.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val partnerPlans by viewModel.partnerPlans.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val userLocation by viewModel.userLocation.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val isOfflineEffective by viewModel.isOfflineEffective.collectAsStateWithLifecycle()
    val downloadState by viewModel.offlineDownloadState.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val adminUsers by viewModel.adminUsers.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val appRatings by viewModel.appRatings.collectAsStateWithLifecycle()
    val appRatingStats by viewModel.appRatingStats.collectAsStateWithLifecycle()
    val currentUserAppRating by viewModel.currentUserAppRating.collectAsStateWithLifecycle()
    val appStats by viewModel.appStats.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route?.substringBefore("?")?.substringBefore("/")

    val snackbarHostState = remember { SnackbarHostState() }
    var showLanguagePicker by remember { mutableStateOf(false) }
    var showOfflineSheet by remember { mutableStateOf(false) }
    var appRatingDialogInitialStars by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(statusBanner) {
        statusBanner?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearBanner()
        }
    }

    val topLevelItems = listOf(
        Triple(ROUTE_HOME, strings.navHome, Pair(Icons.Rounded.Explore, Icons.Outlined.Explore)),
        Triple(ROUTE_MEDINA, strings.navMedina, Pair(Icons.Rounded.AccountBalance, Icons.Outlined.AccountBalance)),
        Triple(ROUTE_MAP, strings.navMap, Pair(Icons.Rounded.Map, Icons.Outlined.Map)),
        Triple(ROUTE_PROFILE, strings.navProfile, Pair(Icons.Rounded.Person, Icons.Outlined.Person))
    )
    val showChrome = currentRoute in setOf(ROUTE_HOME, ROUTE_MEDINA, ROUTE_MAP, ROUTE_PROFILE)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showChrome && !useRail) {
                    androidx.compose.foundation.layout.Column {
                        com.example.ui.components.ZelligeDivider(height = 5.dp)
                        NavigationBar(
                            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                        ) {
                            topLevelItems.forEach { (route, label, icons) ->
                                val selected = currentRoute == route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (route == ROUTE_HOME && currentRoute == ROUTE_HOME) {
                                            viewModel.selectCategory(null)
                                            viewModel.updateSearchQuery("")
                                        } else {
                                            navController.navigate(route) {
                                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) icons.first else icons.second,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("nav_$route")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useRail) {
                    NavigationRail(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
                        topLevelItems.forEach { (route, label, icons) ->
                            val selected = currentRoute == route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (route == ROUTE_HOME && currentRoute == ROUTE_HOME) {
                                        viewModel.selectCategory(null)
                                        viewModel.updateSearchQuery("")
                                    } else {
                                        navController.navigate(route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            places = places,
                            ratingStats = ratingStats,
                            favorites = favorites,
                            selectedCategory = selectedCategory,
                            searchQuery = searchQuery,
                            userLocation = userLocation,
                            isOfflineEffective = isOfflineEffective,
                            prefs = prefs,
                            lang = lang,
                            strings = strings,
                            onSelectCategory = viewModel::selectCategory,
                            onSearchChange = viewModel::updateSearchQuery,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onOpenPlace = { id -> navController.navigate("$ROUTE_DETAIL/$id") },
                            onOpenMedina = {
                                navController.navigate(ROUTE_MEDINA) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenLanguagePicker = { showLanguagePicker = true },
                            onOpenOfflineManager = { showOfflineSheet = true },
                            appStats = appStats,
                            appRatingStats = appRatingStats,
                            currentUserAppRating = currentUserAppRating,
                            onOpenAppRating = { stars -> appRatingDialogInitialStars = stars }
                        )
                    }

                    composable(ROUTE_MEDINA) {
                        MedinaScreen(
                            places = places,
                            ratingStats = ratingStats,
                            favorites = favorites,
                            userLocation = userLocation,
                            lang = lang,
                            strings = strings,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onOpenPlace = { id -> navController.navigate("$ROUTE_DETAIL/$id") },
                            onBack = {
                                if (!navController.popBackStack()) {
                                    navController.navigate(ROUTE_HOME) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                    }
                                }
                            }
                        )
                    }

                    composable(
                        route = "$ROUTE_MAP?focusId={focusId}",
                        arguments = listOf(navArgument("focusId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        })
                    ) { entry ->
                        val focusId = entry.arguments?.getString("focusId")
                        MapScreen(
                            places = places,
                            ratingStats = ratingStats,
                            userLocation = userLocation,
                            isOfflineEffective = isOfflineEffective,
                            prefs = prefs,
                            focusPlaceId = focusId,
                            lang = lang,
                            strings = strings,
                            onLocationUpdated = viewModel::updateUserLocation,
                            onOpenPlace = { id -> navController.navigate("$ROUTE_DETAIL/$id") },
                            onOpenOfflineManager = { showOfflineSheet = true },
                            onBack = {
                                if (!navController.popBackStack()) {
                                    navController.navigate(ROUTE_HOME) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                    }
                                }
                            }
                        )
                    }

                    composable(ROUTE_PROFILE) {
                        ProfileScreen(
                            displayName = displayName,
                            email = email,
                            photoUrl = photoUrl,
                            isAdmin = isAdmin,
                            favoritePlaces = places.filter { favorites.contains(it.id) },
                            ratingStats = ratingStats,
                            partnerPlans = partnerPlans,
                            prefs = prefs,
                            downloadState = downloadState,
                            isOnline = isOnline,
                            lang = lang,
                            strings = strings,
                            onOpenPlace = { id -> navController.navigate("$ROUTE_DETAIL/$id") },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onOpenLanguagePicker = { showLanguagePicker = true },
                            onDownloadOffline = viewModel::downloadOfflinePack,
                            onCancelOffline = viewModel::cancelOfflineDownload,
                            onDeleteOffline = viewModel::deleteOfflinePack,
                            onToggleForceOffline = viewModel::setForceOfflineMode,
                            onOpenAdmin = { navController.navigate(ROUTE_ADMIN) },
                            onSignOut = { signOut(credentialManager, scope) },
                            appStats = appStats,
                            appRatingStats = appRatingStats,
                            currentUserAppRating = currentUserAppRating,
                            onOpenAppRating = { stars -> appRatingDialogInitialStars = stars }
                        )
                    }

                    composable(
                        route = "$ROUTE_DETAIL/{placeId}",
                        arguments = listOf(navArgument("placeId") { type = NavType.StringType })
                    ) { entry ->
                        val placeId = entry.arguments?.getString("placeId").orEmpty()
                        val place = places.firstOrNull { it.id == placeId } ?: places.firstOrNull()
                        if (place != null) {
                            PlaceDetailScreen(
                                place = place,
                                allPlaces = places,
                                reviews = reviews.filter { it.placeId == place.id },
                                ratingStats = ratingStats[place.id],
                                ratingStatsMap = ratingStats,
                                currentUserId = currentUserId,
                                isFavorite = favorites.contains(place.id),
                                userLocation = userLocation,
                                isSubmitting = isSubmitting,
                                lang = lang,
                                strings = strings,
                                onBack = {
                                    if (!navController.popBackStack()) {
                                        navController.navigate(ROUTE_HOME) {
                                            launchSingleTop = true
                                        }
                                    }
                                },
                                onToggleFavorite = { viewModel.toggleFavorite(place.id) },
                                onShowOnMap = { id -> navController.navigate("$ROUTE_MAP?focusId=$id") },
                                onOpenPlace = { id -> navController.navigate("$ROUTE_DETAIL/$id") },
                                onSubmitReview = { rating, comment, done ->
                                    viewModel.submitReview(place.id, rating, comment, done)
                                },
                                onDeleteReview = viewModel::deleteReview
                            )
                        }
                    }

                    composable(ROUTE_ADMIN) {
                        AdminScreen(
                            places = places,
                            reviews = reviews,
                            users = adminUsers,
                            isSubmitting = isSubmitting,
                            lang = lang,
                            strings = strings,
                            onBack = {
                                if (!navController.popBackStack()) {
                                    navController.navigate(ROUTE_HOME) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onLoadUsers = viewModel::loadAdminUsers,
                            onSeedCatalog = viewModel::seedVerifiedCatalog,
                            onSavePlace = viewModel::savePlaceAdmin,
                            onDeletePlace = viewModel::deletePlaceAdmin,
                            onDeleteReview = viewModel::deleteReview,
                            appStats = appStats,
                            appRatings = appRatings,
                            appRatingStats = appRatingStats,
                            onDeleteAppRating = { uid -> viewModel.deleteAppRating(uid) }
                        )
                    }
                }
            }
        }
    }

    if (showLanguagePicker) {
        LanguagePickerSheet(
            currentLanguage = lang,
            strings = strings,
            onSelect = viewModel::setLanguage,
            onDismiss = { showLanguagePicker = false }
        )
    }

    if (showOfflineSheet) {
        OfflinePackSheet(
            prefs = prefs,
            downloadState = downloadState,
            isOnline = isOnline,
            strings = strings,
            onDownload = viewModel::downloadOfflinePack,
            onCancel = viewModel::cancelOfflineDownload,
            onDelete = viewModel::deleteOfflinePack,
            onToggleForceOffline = viewModel::setForceOfflineMode,
            onDismiss = { showOfflineSheet = false }
        )
    }

    appRatingDialogInitialStars?.let { initialStars ->
        AppRatingDialog(
            initialRating = initialStars,
            existingRating = currentUserAppRating,
            appRatings = appRatings,
            appRatingStats = appRatingStats,
            isSubmitting = isSubmitting,
            strings = strings,
            onSubmit = { stars, comment ->
                viewModel.submitAppRating(stars, comment) {
                    appRatingDialogInitialStars = null
                }
            },
            onDelete = {
                viewModel.deleteAppRating {
                    appRatingDialogInitialStars = null
                }
            },
            onDismiss = { appRatingDialogInitialStars = null }
        )
    }
}

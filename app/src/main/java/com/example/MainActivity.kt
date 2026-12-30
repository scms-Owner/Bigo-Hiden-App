package com.example

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.RemoveRedEye
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.AppLanguage
import com.example.ui.components.AppBrandLogo
import com.example.ui.components.ObsidianAuroraBackground
import com.example.ui.i18n.BengaliStrings
import com.example.ui.i18n.EnglishStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InAppRoomScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ObserverScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.GlassCardBase
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObserverTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftLavender
import com.example.ui.viewmodel.ObserverUiEvent
import com.example.ui.viewmodel.ObserverViewModel
import kotlinx.coroutines.flow.collectLatest

private object Routes {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val SETTINGS = "settings"
    const val OBSERVER = "observer"
    const val ROOM_PLAYER = "room_player"
}

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

class MainActivity : ComponentActivity() {

    private var pendingSharedText: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )

        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            pendingSharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
        }

        val appContainer = (application as ObserverApplication).container

        setContent {
            val viewModel: ObserverViewModel = viewModel(
                factory = ObserverViewModel.Factory(appContainer.repository),
            )

            LaunchedEffect(Unit) {
                pendingSharedText?.let { shared ->
                    viewModel.applySharedText(shared)
                    pendingSharedText = null
                }
            }

            ObserverTheme {
                SohanObserverRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun SohanObserverRoot(viewModel: ObserverViewModel) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val strings = if (language == AppLanguage.BN) BengaliStrings else EnglishStrings
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val networkStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val context = LocalContext.current

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.HOME
    val showChrome = currentRoute != Routes.OBSERVER && currentRoute != Routes.ROOM_PLAYER

    LaunchedEffect(viewModel, strings) {
        viewModel.events.collectLatest { event ->
            when (event) {
                ObserverUiEvent.OpenObserverScreen -> {
                    navController.navigate(Routes.OBSERVER) {
                        launchSingleTop = true
                    }
                }
                is ObserverUiEvent.ShowMessage -> {
                    if (event.messageKey == "share_received") {
                        Toast.makeText(context, strings.activeShareReceived, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    CompositionLocalProvider(LocalAppStrings provides strings) {
        val destinations = listOf(
            NavDestination(
                route = Routes.HOME,
                label = strings.navObserve,
                selectedIcon = Icons.Rounded.RemoveRedEye,
                unselectedIcon = Icons.Outlined.RemoveRedEye,
                testTag = "nav_home",
            ),
            NavDestination(
                route = Routes.LIBRARY,
                label = strings.navLibrary,
                selectedIcon = Icons.Rounded.Bookmarks,
                unselectedIcon = Icons.Outlined.Bookmarks,
                testTag = "nav_library",
            ),
            NavDestination(
                route = Routes.SETTINGS,
                label = strings.navSettings,
                selectedIcon = Icons.Rounded.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                testTag = "nav_settings",
            ),
        )

        ObsidianAuroraBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 840.dp && showChrome

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = GlassCardBase.copy(alpha = 0.92f),
                            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                            header = {
                                AppBrandLogo(
                                    size = 38.dp,
                                    modifier = Modifier.padding(vertical = 12.dp),
                                )
                            },
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(dest.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = PureWhite,
                                        selectedTextColor = BrightViolet,
                                        indicatorColor = RoyalPurple.copy(alpha = 0.72f),
                                        unselectedIconColor = SoftLavender,
                                        unselectedTextColor = SoftLavender,
                                    ),
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }

                    Scaffold(
                        modifier = Modifier.weight(1f),
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            if (showChrome && !useNavigationRail) {
                                NavigationBar(
                                    containerColor = GlassCardBase.copy(alpha = 0.94f),
                                    tonalElevation = 0.dp,
                                    windowInsets = WindowInsets.navigationBars,
                                    modifier = Modifier.background(GlassCardBase.copy(alpha = 0.94f)),
                                ) {
                                    destinations.forEach { dest ->
                                        val selected = currentRoute == dest.route
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = {
                                                navController.navigate(dest.route) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = dest.label,
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = dest.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1,
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = PureWhite,
                                                selectedTextColor = NeonViolet,
                                                indicatorColor = RoyalPurple.copy(alpha = 0.75f),
                                                unselectedIconColor = SoftLavender,
                                                unselectedTextColor = SoftLavender,
                                            ),
                                            modifier = Modifier.testTag(dest.testTag),
                                        )
                                    }
                                }
                            }
                        },
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = Routes.HOME,
                            enterTransition = { fadeIn() },
                            exitTransition = { fadeOut() },
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            composable(Routes.HOME) {
                                HomeScreen(
                                    uiState = uiState,
                                    networkStatus = networkStatus,
                                    language = language,
                                    history = history,
                                    favorites = favorites,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onModeChange = viewModel::setSearchMode,
                                    onIdChange = viewModel::updateIdInput,
                                    onClearInputs = viewModel::clearInputs,
                                    onSearch = { viewModel.submitSearch(openObserverOnSuccess = true) },
                                    onOpenCurrentSnapshot = viewModel::openCurrentSnapshot,
                                    onOpenHistory = viewModel::openFromHistory,
                                    onOpenFavorite = viewModel::openFromFavorite,
                                    onViewLibrary = {
                                        navController.navigate(Routes.LIBRARY) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    contentPadding = innerPadding,
                                )
                            }

                            composable(Routes.LIBRARY) {
                                LibraryScreen(
                                    favorites = favorites,
                                    history = history,
                                    filterQuery = uiState.libraryFilter,
                                    onFilterChange = viewModel::updateLibraryFilter,
                                    onOpenFavorite = viewModel::openFromFavorite,
                                    onRemoveFavorite = viewModel::removeFavorite,
                                    onOpenHistory = viewModel::openFromHistory,
                                    onDeleteHistory = viewModel::deleteHistoryItem,
                                    onClearHistory = viewModel::clearHistory,
                                    contentPadding = innerPadding,
                                )
                            }

                            composable(Routes.SETTINGS) {
                                SettingsScreen(
                                    language = language,
                                    networkStatus = networkStatus,
                                    onSelectLanguage = viewModel::setLanguage,
                                    contentPadding = innerPadding,
                                )
                            }

                            composable(Routes.OBSERVER) {
                                val snapshot = uiState.currentSnapshot
                                if (snapshot == null) {
                                    LaunchedEffect(Unit) {
                                        navController.popBackStack()
                                    }
                                } else {
                                    val isFav = favorites.any { it.roomKey == snapshot.roomKey }
                                    ObserverScreen(
                                        snapshot = snapshot,
                                        isFavorite = isFav,
                                        isRefreshing = uiState.isRefreshingObserver,
                                        isFullscreenStage = uiState.isFullscreenStage,
                                        networkStatus = networkStatus,
                                        onBack = { navController.popBackStack() },
                                        onRefresh = viewModel::refreshCurrentObserver,
                                        onToggleFavorite = { viewModel.toggleFavorite(snapshot) },
                                        onToggleFullscreen = viewModel::toggleFullscreenStage,
                                        onEnterRoom = {
                                            navController.navigate(Routes.ROOM_PLAYER) {
                                                launchSingleTop = true
                                            }
                                        },
                                        contentPadding = PaddingValues(
                                            top = innerPadding.calculateTopPadding(),
                                            bottom = innerPadding.calculateBottomPadding(),
                                        ),
                                    )
                                }
                            }

                            composable(Routes.ROOM_PLAYER) {
                                val snapshot = uiState.currentSnapshot
                                if (snapshot == null) {
                                    LaunchedEffect(Unit) {
                                        navController.popBackStack()
                                    }
                                } else {
                                    InAppRoomScreen(
                                        snapshot = snapshot,
                                        networkStatus = networkStatus,
                                        onBack = { navController.popBackStack() },
                                        contentPadding = PaddingValues(
                                            top = innerPadding.calculateTopPadding(),
                                            bottom = innerPadding.calculateBottomPadding(),
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.remote.CurrencyApiService
import com.example.data.repository.ApartmentRepository
import com.example.notifications.ViewingNotificationHelper
import com.example.notifications.ViewingReminderScheduler
import com.example.ui.screens.AddListingScreen
import com.example.ui.screens.ApartmentDetailScreen
import com.example.ui.screens.BookViewingScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.FilterScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.UyutDomTheme
import com.example.ui.viewmodel.ApartmentViewModel
import kotlinx.coroutines.launch

object Routes {
    const val CATALOG = "catalog"
    const val FAVORITES = "favorites"
    const val ADD_LISTING = "add_listing"
    const val PROFILE = "profile"
    const val FILTERS = "filters"
    const val DETAIL = "detail/{apartmentId}"
    const val BOOK_VIEWING = "book_viewing/{apartmentId}"

    fun detail(apartmentId: Long) = "detail/$apartmentId"
    fun bookViewing(apartmentId: Long) = "book_viewing/$apartmentId"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ViewingNotificationHelper.ensureChannel(this)

        val db = AppDatabase.getInstance(applicationContext)
        val repository = ApartmentRepository(
            apartmentDao = db.apartmentDao(),
            viewingDao = db.viewingDao(),
            currencyApi = CurrencyApiService.create(),
            preferences = UserPreferencesDataStore(applicationContext)
        )

        setContent {
            val viewModel: ApartmentViewModel = viewModel(
                factory = ApartmentViewModel.Factory(repository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            UyutDomTheme(themeMode = uiState.themeMode) {
                UyutDomApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun UyutDomApp(viewModel: ApartmentViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listingForm by viewModel.listingForm.collectAsStateWithLifecycle()
    val listingValidation by viewModel.listingValidation.collectAsStateWithLifecycle()
    val viewingForm by viewModel.viewingForm.collectAsStateWithLifecycle()
    val viewingValidation by viewModel.viewingValidation.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val topLevelTabs = remember {
        listOf(
            BottomNavTab(
                route = Routes.CATALOG,
                label = "Каталог",
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = "nav_catalog"
            ),
            BottomNavTab(
                route = Routes.FAVORITES,
                label = "Избранное",
                selectedIcon = Icons.Rounded.Favorite,
                unselectedIcon = Icons.Outlined.FavoriteBorder,
                testTag = "nav_favorites"
            ),
            BottomNavTab(
                route = Routes.ADD_LISTING,
                label = "Выложить",
                selectedIcon = Icons.Rounded.AddCircle,
                unselectedIcon = Icons.Outlined.AddCircleOutline,
                testTag = "nav_add"
            ),
            BottomNavTab(
                route = Routes.PROFILE,
                label = "Профиль",
                selectedIcon = Icons.Rounded.Person,
                unselectedIcon = Icons.Outlined.Person,
                testTag = "nav_profile"
            )
        )
    }

    val isTopLevelRoute = currentRoute in topLevelTabs.map { it.route }

    fun navigateToTab(route: String) {
        if (route == Routes.ADD_LISTING && listingForm.editingId != null) {
            viewModel.startNewListingForm()
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 680.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (isTopLevelRoute && !useNavigationRail) {
                    NavigationBar {
                        topLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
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
                if (isTopLevelRoute && useNavigationRail) {
                    NavigationRail {
                        topLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.CATALOG,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.CATALOG) {
                        CatalogScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateSearchQuery,
                            onQuickRoomToggle = viewModel::toggleQuickRoomFilter,
                            onOpenFilters = { navController.navigate(Routes.FILTERS) },
                            onResetFilters = viewModel::resetFilter,
                            onSelectCurrency = viewModel::selectCurrency,
                            onApartmentClick = { id -> navController.navigate(Routes.detail(id)) },
                            onFavoriteClick = viewModel::toggleFavorite
                        )
                    }

                    composable(Routes.FILTERS) {
                        FilterScreen(
                            initialFilter = uiState.filter,
                            allApartments = uiState.allApartments,
                            availableCities = uiState.availableCities,
                            onApply = { newFilter ->
                                viewModel.applyFilter(newFilter)
                                navController.popBackStack()
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Routes.DETAIL,
                        arguments = listOf(navArgument("apartmentId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val apartmentId = backStackEntry.arguments?.getLong("apartmentId") ?: -1L
                        val apartment = uiState.allApartments.find { it.id == apartmentId }

                        ApartmentDetailScreen(
                            apartment = apartment,
                            currency = uiState.selectedCurrency,
                            rates = uiState.currencyRates,
                            onBack = { navController.popBackStack() },
                            onFavoriteToggle = viewModel::toggleFavorite,
                            onBookViewing = { id ->
                                viewModel.resetViewingForm()
                                navController.navigate(Routes.bookViewing(id))
                            },
                            onEditListing = { apt ->
                                viewModel.loadListingForEdit(apt)
                                navController.navigate(Routes.ADD_LISTING)
                            },
                            onDeleteListing = { id ->
                                uiState.viewingRequests
                                    .filter { it.apartmentId == id }
                                    .forEach { ViewingReminderScheduler.cancel(context, it.id) }
                                viewModel.deleteApartment(id)
                                navController.popBackStack()
                                scope.launch {
                                    snackbarHostState.showSnackbar("Объявление удалено")
                                }
                            }
                        )
                    }

                    composable(
                        route = Routes.BOOK_VIEWING,
                        arguments = listOf(navArgument("apartmentId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val apartmentId = backStackEntry.arguments?.getLong("apartmentId") ?: -1L
                        val apartment = uiState.allApartments.find { it.id == apartmentId }

                        BookViewingScreen(
                            apartment = apartment,
                            form = viewingForm,
                            validation = viewingValidation,
                            onFormChange = viewModel::updateViewingForm,
                            onSubmit = viewModel::submitViewing,
                            onBack = { navController.popBackStack() },
                            onBookedSuccess = {
                                navController.popBackStack()
                                scope.launch {
                                    snackbarHostState.showSnackbar("Вы записаны на просмотр!")
                                }
                            }
                        )
                    }

                    composable(Routes.FAVORITES) {
                        FavoritesScreen(
                            uiState = uiState,
                            onApartmentClick = { id -> navController.navigate(Routes.detail(id)) },
                            onFavoriteClick = viewModel::toggleFavorite,
                            onGoToCatalog = { navigateToTab(Routes.CATALOG) }
                        )
                    }

                    composable(Routes.ADD_LISTING) {
                        val isEditing = listingForm.editingId != null
                        AddListingScreen(
                            form = listingForm,
                            validation = listingValidation,
                            onFormChange = viewModel::updateListingForm,
                            onSubmit = {
                                viewModel.submitListing { savedId ->
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (isEditing) "Изменения сохранены" else "Объявление опубликовано!"
                                        )
                                    }
                                    navController.navigate(Routes.detail(savedId)) {
                                        popUpTo(Routes.CATALOG)
                                    }
                                }
                            },
                            onCancelEdit = if (isEditing) {
                                {
                                    viewModel.startNewListingForm()
                                    navController.popBackStack()
                                }
                            } else null
                        )
                    }

                    composable(Routes.PROFILE) {
                        ProfileScreen(
                            uiState = uiState,
                            onSelectTheme = viewModel::setThemeMode,
                            onRefreshRates = {
                                viewModel.refreshRates()
                                scope.launch {
                                    snackbarHostState.showSnackbar("Обновляем курс валют ЦБ РФ...")
                                }
                            },
                            onOpenApartment = { id -> navController.navigate(Routes.detail(id)) },
                            onEditListing = { apt ->
                                viewModel.loadListingForEdit(apt)
                                navController.navigate(Routes.ADD_LISTING)
                            },
                            onDeleteListing = { id ->
                                uiState.viewingRequests
                                    .filter { it.apartmentId == id }
                                    .forEach { ViewingReminderScheduler.cancel(context, it.id) }
                                viewModel.deleteApartment(id)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Объявление удалено")
                                }
                            },
                            onCreateListingClick = {
                                viewModel.startNewListingForm()
                                navigateToTab(Routes.ADD_LISTING)
                            },
                            onToggleViewingReminder = { request, enabled ->
                                viewModel.toggleViewingReminder(request.id, enabled)
                                if (enabled) {
                                    ViewingReminderScheduler.schedule(context, request.copy(reminderEnabled = true))
                                } else {
                                    ViewingReminderScheduler.cancel(context, request.id)
                                }
                            },
                            onDeleteViewing = { id ->
                                ViewingReminderScheduler.cancel(context, id)
                                viewModel.deleteViewing(id)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Запись на просмотр отменена")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

package david.movieapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import david.movieapp.ui.navigation.Screen
import david.movieapp.ui.navigation.bottomNavItems
import david.movieapp.ui.screens.*
import david.movieapp.ui.theme.MovieAppTheme
import david.movieapp.ui.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val app = application as MovieApplication
            val darkMode by app.prefsManager.darkMode.collectAsState(initial = false)

            MovieAppTheme(darkTheme = darkMode) {
                MainScreen(app)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(app: MovieApplication) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // ViewModels
    val moviesViewModel: MoviesViewModel = viewModel(
        factory = MoviesViewModelFactory(app.repository)
    )
    val favoritesViewModel: FavoritesViewModel = viewModel(
        factory = FavoritesViewModelFactory(app.repository)
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModelFactory(app.prefsManager)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentRoute) {
                            Screen.Movies.route -> "Películas"
                            Screen.Favorites.route -> "Favoritos"
                            Screen.Search.route -> "Buscar"
                            Screen.Settings.route -> "Ajustes"
                            else -> "MovieApp"
                        }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = currentRoute == item.route,
                        onClick = {
                            if (currentRoute != item.route) {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { paddingValues ->
        NavigationHost(
            navController = navController,
            modifier = Modifier.padding(paddingValues),
            moviesViewModel = moviesViewModel,
            favoritesViewModel = favoritesViewModel,
            settingsViewModel = settingsViewModel,
            prefsManager = app.prefsManager
        )
    }
}

@Composable
fun NavigationHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    moviesViewModel: MoviesViewModel,
    favoritesViewModel: FavoritesViewModel,
    settingsViewModel: SettingsViewModel,
    prefsManager: david.movieapp.data.preferences.UserPreferencesManager
) {
    // Observar cambios de navegación para resetear la home
    val currentRoute by navController.currentBackStackEntryAsState()

    LaunchedEffect(currentRoute?.destination?.route) {
        if (currentRoute?.destination?.route == Screen.Movies.route) {
            moviesViewModel.resetToHome()
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Movies.route,
        modifier = modifier
    ) {
        composable(Screen.Movies.route) {
            MoviesScreen(
                viewModel = moviesViewModel,
                prefsManager = prefsManager
            )
        }
        composable(Screen.Favorites.route) {
            FavoritesScreen(viewModel = favoritesViewModel)
        }
        composable(Screen.Search.route) {
            SearchScreen(viewModel = moviesViewModel)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(viewModel = settingsViewModel)
        }
    }
}


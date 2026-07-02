package david.movieapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Movies.route, Icons.Default.Movie, "Películas"),
    BottomNavItem(Screen.Favorites.route, Icons.Default.Favorite, "Favoritos"),
    BottomNavItem(Screen.Search.route, Icons.Default.Search, "Buscar"),
    BottomNavItem(Screen.Settings.route, Icons.Default.Settings, "Ajustes")
)

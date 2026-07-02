package david.movieapp.ui.navigation

sealed class Screen(val route: String) {
    object Movies : Screen("movies")
    object Favorites : Screen("favorites")
    object Search : Screen("search")
    object Settings : Screen("settings")
}

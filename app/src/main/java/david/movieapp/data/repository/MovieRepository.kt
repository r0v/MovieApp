package david.movieapp.data.repository

import david.movieapp.data.local.MovieDao
import david.movieapp.data.model.Movie
import david.movieapp.data.remote.TmdbApiService
import david.movieapp.utils.Constants
import kotlinx.coroutines.flow.Flow

class MovieRepository(
    private val api: TmdbApiService,
    private val dao: MovieDao
) {
    suspend fun getPopularMovies(page: Int = 1): List<Movie> {
        println("REPO → llamando API con page=$page")
        return api.getPopularMovies(Constants.TMDB_API_KEY, page).results
    }

    suspend fun getTopRatedMovies(page: Int = 1): List<Movie> {
        return api.getTopRatedMovies(Constants.TMDB_API_KEY, page).results
    }

    suspend fun searchMovies(query: String): List<Movie> {
        return api.searchMovies(Constants.TMDB_API_KEY, query).results
    }

    suspend fun getMovieDetails(movieId: Int): Movie {
        return api.getMovieDetails(movieId, Constants.TMDB_API_KEY)
    }

    fun getAllFavorites(): Flow<List<Movie>> {
        return dao.getAllFavorites()
    }

    suspend fun addFavorite(movie: Movie) {
        dao.insertFavorite(movie.copy(isFavorite = true))
    }

    suspend fun removeFavorite(movieId: Int) {
        dao.deleteFavoriteById(movieId)
    }

    suspend fun isFavorite(movieId: Int): Boolean {
        return dao.getFavoriteById(movieId) != null
    }
}

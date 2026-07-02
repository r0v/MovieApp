package david.movieapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import david.movieapp.data.model.Movie
import david.movieapp.data.repository.MovieRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class UiState {
    object Loading : UiState()
    data class Success(val movies: List<Movie>) : UiState()
    data class Error(val message: String) : UiState()
}

class MoviesViewModel(
    private val repository: MovieRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _favorites = MutableStateFlow<Set<Int>>(emptySet())
    val favorites: StateFlow<Set<Int>> = _favorites.asStateFlow()

    private val _currentMovies = mutableListOf<Movie>()
    private var currentPage = 1
    private var isLoadingMore = false

    init {
        loadPopularMovies()
        loadFavoritesIds()
    }

    private fun loadFavoritesIds() {
        viewModelScope.launch {
            repository.getAllFavorites().collect { favoriteMovies ->
                _favorites.value = favoriteMovies.map { it.id }.toSet()
            }
        }
    }

    fun loadPopularMovies(resetPage: Boolean = true) {
        if (resetPage) {
            currentPage = 1
            _currentMovies.clear()
        } else {
            currentPage++ // <-- avanzar la página antes de llamar al API
        }
        loadMovies(resetPage) { repository.getPopularMovies(currentPage) }
    }

    fun loadTopRatedMovies(resetPage: Boolean = true) {
        if (resetPage) {
            currentPage = 1
            _currentMovies.clear()
        } else {
            currentPage++ // <-- avanzar la página antes de llamar al API
        }
        loadMovies(resetPage) { repository.getTopRatedMovies(currentPage) }
    }


    fun searchMovies(query: String) {
        if (query.isEmpty()) {
            _uiState.value = UiState.Success(emptyList())
            return
        }
        currentPage = 1
        _currentMovies.clear()
        loadMovies(true) { repository.searchMovies(query) }
    }

    private fun loadMovies(resetPage: Boolean, block: suspend () -> List<Movie>) {
        println("VM loadMovies(resetPage=$resetPage, page=$currentPage, isLoadingMore=$isLoadingMore)")

        if (isLoadingMore && !resetPage) return

        viewModelScope.launch {
            if (resetPage) {
                _uiState.value = UiState.Loading
            }
            isLoadingMore = true

            try {
                val newMovies = block()
                println("VM API devolvió ${newMovies.size} películas para page=$currentPage")


                if (resetPage) {
                    _currentMovies.clear()
                }

                // Solo agregar películas nuevas (evitar duplicados)
                val existingIds = _currentMovies.map { it.id }.toSet()
                val moviesToAdd = newMovies.filter { it.id !in existingIds }
                _currentMovies.addAll(moviesToAdd)

                // Marcar películas como favoritas
                val moviesWithFavorites = _currentMovies.map { movie ->
                    movie.copy(isFavorite = _favorites.value.contains(movie.id))
                }
                _uiState.value = UiState.Success(moviesWithFavorites)

                println("VM moviesToAdd=${moviesToAdd.size}")
                if (!resetPage && moviesToAdd.isNotEmpty()) {
                    currentPage++
                }
                println("VM next page será $currentPage")
            } catch (e: Exception) {
                if (resetPage) {
                    _uiState.value = UiState.Error(e.message ?: "Error desconocido")
                }
            } finally {
                isLoadingMore = false
            }
        }
    }

    fun loadMoreMovies() {
        println("VM loadMoreMovies() → selectedTab=${_selectedTab.value} page=$currentPage")
        when (_selectedTab.value) {
            0 -> loadPopularMovies(resetPage = false)
            1 -> loadTopRatedMovies(resetPage = false)
        }
    }

    fun toggleFavorite(movie: Movie) {
        viewModelScope.launch {
            if (repository.isFavorite(movie.id)) {
                repository.removeFavorite(movie.id)
            } else {
                repository.addFavorite(movie)
            }

            val updatedMovies = _currentMovies.map { m ->
                m.copy(isFavorite = repository.isFavorite(m.id))
            }
            _uiState.value = UiState.Success(updatedMovies)
        }
    }


    fun setSelectedTab(index: Int) {
        _selectedTab.value = index
        when (index) {
            0 -> loadPopularMovies()
            1 -> loadTopRatedMovies()
        }
    }

    fun resetToHome() {
        _selectedTab.value = 0
        loadPopularMovies()
    }

    fun resetSearch() {
        _currentMovies.clear()
        _uiState.value = UiState.Success(emptyList())
    }
}

class MoviesViewModelFactory(
    private val repository: MovieRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MoviesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MoviesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

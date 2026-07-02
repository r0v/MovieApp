package david.movieapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import david.movieapp.data.preferences.UserPreferencesManager
import david.movieapp.ui.components.MovieCardGrid
import david.movieapp.ui.components.MovieCardList
import david.movieapp.ui.viewmodel.MoviesViewModel
import david.movieapp.ui.viewmodel.UiState

@Composable
fun MoviesScreen(
    viewModel: MoviesViewModel,
    prefsManager: UserPreferencesManager
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val isGridView by prefsManager.gridView.collectAsState(initial = true)

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { viewModel.setSelectedTab(0) },
                text = { Text("Populares") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { viewModel.setSelectedTab(1) },
                text = { Text("Mejor Valoradas") }
            )
        }

        when (val state = uiState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Success -> {
                if (isGridView) {
                    val gridState = rememberLazyGridState()

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        state = gridState,
                        contentPadding = PaddingValues(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.movies) { movie ->
                            MovieCardGrid(
                                movie = movie,
                                onMovieClick = { /* Navegar a detalles */ },
                                onFavoriteClick = { viewModel.toggleFavorite(movie) }
                            )
                        }
                    }

                    // Detectar cuando llegamos al final
                    LaunchedEffect(gridState) {
                        snapshotFlow {
                            val layoutInfo = gridState.layoutInfo
                            val totalItems = layoutInfo.totalItemsCount
                            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                            lastVisible to totalItems
                        }.collect { (lastVisible, totalItems) ->
                            println("SCROLL lastVisible=$lastVisible / totalItems=$totalItems")

                            if (totalItems > 0 && lastVisible >= totalItems - 6) {
                                viewModel.loadMoreMovies()
                            }
                        }
                    }
                } else {
                    val listState = rememberLazyListState()

                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.movies) { movie ->
                            MovieCardList(
                                movie = movie,
                                onMovieClick = { /* Navegar a detalles */ },
                                onFavoriteClick = { viewModel.toggleFavorite(movie) }
                            )
                        }
                    }

                    // Detectar cuando llegamos al final
                    LaunchedEffect(listState) {
                        snapshotFlow {
                            val layoutInfo = listState.layoutInfo
                            val totalItems = layoutInfo.totalItemsCount
                            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                            lastVisible to totalItems
                        }.collect { (lastVisible, totalItems) ->
                            if (totalItems > 0 && lastVisible >= totalItems - 6) {
                                viewModel.loadMoreMovies()
                            }
                        }
                    }
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
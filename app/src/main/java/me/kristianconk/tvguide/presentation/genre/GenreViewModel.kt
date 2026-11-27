package me.kristianconk.tvguide.presentation.genre

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.kristianconk.tvguide.domain.usecase.GetMoviesByGenreUseCase

class GenreViewModel(
    private val genreId: Int,
    private val genreName: String,
    private val getMoviesByGenreUseCase: GetMoviesByGenreUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(GenreUiState(genreName))
    val uiState: StateFlow<GenreUiState> = _uiState.asStateFlow()

    private val _sideEffects = Channel<GenreSideEffect>(Channel.BUFFERED)
    val sideEffects = _sideEffects.receiveAsFlow()

    init {
        loadMovies()
    }

    fun onAction(action: GenreAction) {
        when (action) {
            GenreAction.Retry -> loadMovies()
            GenreAction.NavigateBack -> {
                viewModelScope.launch {
                    _sideEffects.send(GenreSideEffect.GoBack)
                }
            }

            is GenreAction.ShowDetail -> {
                viewModelScope.launch {
                    _sideEffects.send(GenreSideEffect.NavigateToDetail(action.movieId))
                }
            }
        }
    }

    private fun loadMovies() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true) }
        getMoviesByGenreUseCase(genreId)
            .onSuccess { paged ->
                _uiState.update { it.copy(isLoading = false, movies = paged.items, error = null) }
            }
            .onFailure { error ->
                _uiState.update { it.copy(isLoading = false, error = error.message ?: "Error al cargar peliculas") }
            }
    }
}
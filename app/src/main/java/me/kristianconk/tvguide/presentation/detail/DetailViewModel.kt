package me.kristianconk.tvguide.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.kristianconk.tvguide.domain.usecase.GetMovieDetailUseCase

class DetailViewModel(
    private val movieId: Int,
    private val getMovieDetailUseCase: GetMovieDetailUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(DetailUiState(isLoading = true, detail = null, error = null))
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private val _sideEffects = Channel<DetailSideEffect>(Channel.BUFFERED)
    val sideEffects = _sideEffects.receiveAsFlow()

    init {
        loadDetail()
    }

    fun onAction(action: DetailAction) {
        when (action) {
            DetailAction.Retry -> loadDetail()
            DetailAction.NavigateBack -> {
                viewModelScope.launch {
                    _sideEffects.send(DetailSideEffect.GoBack)
                }
            }

            is DetailAction.ShowSimilarDetail -> viewModelScope.launch {
                _sideEffects.send(DetailSideEffect.NavigateToDetail(action.movieId))
            }

            is DetailAction.WatchTrailer -> viewModelScope.launch {
                _sideEffects.send(DetailSideEffect.OpenYoutubeTrailer(action.youtubeKey))
            }

            is DetailAction.ShareMovie -> {
                val trailerUrl =
                    action.youtubeKey?.let { "\nhttps://www.youtube.com/watch?v=$it" }.orEmpty()
                val shareMessage = "Mira \"${action.title}\" en TVGuide$trailerUrl"
                viewModelScope.launch {
                    _sideEffects.send(DetailSideEffect.ShareText(shareMessage))
                }
            }

            is DetailAction.OpenGenre -> viewModelScope.launch {
                _sideEffects.send(
                    DetailSideEffect.NavigateToGenre(
                        action.genre.id,
                        action.genre.name
                    )
                )
            }
        }
    }

    private fun loadDetail() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, error = null) }
        getMovieDetailUseCase(movieId)
            .onSuccess { detail ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        detail = detail,
                        error = null
                    )
                }
            }
            .onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        detail = null,
                        error = error.message ?: "Error al recuperar datos"
                    )
                }
            }
    }
}
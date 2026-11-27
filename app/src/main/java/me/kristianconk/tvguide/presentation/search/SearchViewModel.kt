package me.kristianconk.tvguide.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.kristianconk.tvguide.domain.usecase.SearchMoviesUseCase
import kotlin.time.Duration.Companion.milliseconds

class SearchViewModel(
    private val searchMoviesUseCase: SearchMoviesUseCase
) : ViewModel() {
    private var searchJob: Job? = null
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState = _uiState.asStateFlow()

    private val _sideEffects = Channel<SearchSideEffect>(Channel.BUFFERED)
    val sideEffects = _sideEffects.receiveAsFlow()


    fun onAction(action: SearchAction) {
        when (action) {
            is SearchAction.QueryChanged -> {
                _uiState.update { it.copy(query = action.query) }
                searchBy(action.query, immediate = false)
            }
            SearchAction.Search -> searchBy(uiState.value.query, immediate = true)
            SearchAction.Retry -> searchBy(uiState.value.query, immediate = true)
            SearchAction.NavigateBack -> viewModelScope.launch {
                _sideEffects.send(SearchSideEffect.GoBack)
            }

            is SearchAction.ShowDetail -> viewModelScope.launch {
                _sideEffects.send(SearchSideEffect.NavigateToDetail(action.movieId))
            }
        }
    }

    private fun searchBy(query: String, immediate: Boolean = false) {
        searchJob?.cancel()
        if (query.isBlank()) {
            _uiState.update {
                it.copy(
                    query = query,
                    isLoading = false,
                    results = emptyList(),
                    error = null
                )
            }
            return
        }
        searchJob = viewModelScope.launch {
            if (!immediate) {
                delay(800.milliseconds)
            }
            _uiState.update { it.copy(isLoading = true, error = null) }
            searchMoviesUseCase(query)
                .onSuccess { paged ->
                    _uiState.update {
                        it.copy(
                            query = query,
                            isLoading = false,
                            results = paged.items,
                            error = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            query = query,
                            isLoading = false,
                            results = emptyList(),
                            error = error.message
                        )
                    }
                }
        }
    }

}
package me.kristianconk.tvguide.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.kristianconk.tvguide.domain.model.HomeContent
import me.kristianconk.tvguide.domain.usecase.GetHomeContentUseCase

class HomeViewModel(
    val getHomeContentUseCase: GetHomeContentUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(HomeUiState(isLoading = true, HomeContent(emptyList()), null))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _sideEffects = Channel<HomeSideEffect>(Channel.BUFFERED)
    val sideEffects = _sideEffects.receiveAsFlow()

    init {
        onAction(HomeAction.LoadAll)
    }

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.LoadAll -> loadAllCatalog()
            HomeAction.Refresh -> refreshCatalog()
            HomeAction.OpenSearch -> {}
            is HomeAction.ShowDetail -> {
                viewModelScope.launch {
                    _sideEffects.send(HomeSideEffect.NavigateToDetail(action.movieId))
                }
            }
            is HomeAction.RetrySection -> {

            }
        }
    }

    private fun loadAllCatalog() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true) }
        val content = getHomeContentUseCase()
        _uiState.update { it.copy(isLoading = false, content = content) }
    }

    private fun refreshCatalog() = viewModelScope.launch {
        _uiState.update { it.copy(isRefreshing = true) }
        val content = getHomeContentUseCase()
        _uiState.update { it.copy(isRefreshing = false, content = content) }
    }
}
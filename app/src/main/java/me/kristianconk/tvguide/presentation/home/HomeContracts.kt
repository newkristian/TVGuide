package me.kristianconk.tvguide.presentation.home

import me.kristianconk.tvguide.domain.model.HomeContent


data class HomeUiState(
    val isLoading: Boolean,
    val content: HomeContent,
    val error: String? = null
)

sealed interface HomeAction {
    data object LoadAll : HomeAction
    data class ShowDetail(val movieId: Int) : HomeAction
}

sealed interface HomeSideEffect {
    data class NavigateToDetail(val movieId: Int): HomeSideEffect
    data class ShowError(val message: String): HomeSideEffect
}
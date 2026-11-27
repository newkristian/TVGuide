package me.kristianconk.tvguide.presentation.detail

import me.kristianconk.tvguide.domain.model.MovieDetail

data class DetailUiState(
    val isLoading: Boolean,
    val detail: MovieDetail?,
    val error: String? = null
)

sealed interface DetailAction {
    data object Retry: DetailAction
    data object NavigateBack: DetailAction
}

sealed interface DetailSideEffect {
    data object GoBack: DetailSideEffect
    data class NavigateToDetail(val movieId: Int): DetailSideEffect
}
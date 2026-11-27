package me.kristianconk.tvguide.presentation.search

import me.kristianconk.tvguide.domain.model.Movie

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val results: List<Movie> = emptyList(),
    val error: String? = null
)

sealed interface SearchAction {
    data class QueryChanged(val query: String): SearchAction
    data object Search: SearchAction
    data object Retry: SearchAction
    data object NavigateBack: SearchAction
    data class ShowDetail(val movieId: Int): SearchAction
}

sealed interface SearchSideEffect {
    data object GoBack: SearchSideEffect
    data class NavigateToDetail(val movieId: Int): SearchSideEffect
}
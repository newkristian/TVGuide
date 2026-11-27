package me.kristianconk.tvguide.presentation.genre

import me.kristianconk.tvguide.domain.model.Movie

data class GenreUiState(
    val genreName: String,
    val isLoading: Boolean = true,
    val movies: List<Movie> = emptyList(),
    val error: String? = null
)

sealed interface GenreAction {
    data object Retry : GenreAction
    data object NavigateBack : GenreAction
    data class ShowDetail(val movieId: Int) : GenreAction
}

sealed interface GenreSideEffect {
    data object GoBack : GenreSideEffect
    data class NavigateToDetail(val movieId: Int) : GenreSideEffect
}
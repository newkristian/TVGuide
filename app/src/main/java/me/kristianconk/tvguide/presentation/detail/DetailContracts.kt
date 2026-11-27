package me.kristianconk.tvguide.presentation.detail

import me.kristianconk.tvguide.domain.model.Genre
import me.kristianconk.tvguide.domain.model.MovieDetail

data class DetailUiState(
    val isLoading: Boolean,
    val detail: MovieDetail?,
    val error: String? = null
)

sealed interface DetailAction {
    data object Retry : DetailAction
    data object NavigateBack : DetailAction
    data class ShowSimilarDetail(val movieId: Int) : DetailAction
    data class WatchTrailer(val youtubeKey: String) : DetailAction
    data class ShareMovie(val title: String, val youtubeKey: String?) : DetailAction
    data class OpenGenre(val genre: Genre) : DetailAction
}

sealed interface DetailSideEffect {
    data object GoBack : DetailSideEffect
    data class NavigateToDetail(val movieId: Int) : DetailSideEffect
    data class OpenYoutubeTrailer(val youtubeKey: String) : DetailSideEffect
    data class ShareText(val text: String) : DetailSideEffect
    data class NavigateToGenre(val genreId: Int, val genreName: String) : DetailSideEffect
}
package me.kristianconk.tvguide.presentation.home

import me.kristianconk.tvguide.domain.model.Genre
import me.kristianconk.tvguide.domain.model.HomeContent
import me.kristianconk.tvguide.domain.model.HomeSectionType


data class HomeUiState(
    val isLoading: Boolean,
    val content: HomeContent,
    val error: String? = null,
    val isRefreshing: Boolean = false
)

sealed interface HomeAction {
    data object LoadAll : HomeAction
    data object Refresh: HomeAction
    data class RetrySection(val sectionType: HomeSectionType): HomeAction
    data class ShowDetail(val movieId: Int) : HomeAction
    data object OpenSearch: HomeAction
    data class OpenGenre(val genre: Genre): HomeAction
}

sealed interface HomeSideEffect {
    data class NavigateToDetail(val movieId: Int): HomeSideEffect
    data class NavigateToGenre(val genreId: Int, val genreName: String): HomeSideEffect
    data object NavigateToSearch: HomeSideEffect
    data class ShowError(val message: String): HomeSideEffect
}
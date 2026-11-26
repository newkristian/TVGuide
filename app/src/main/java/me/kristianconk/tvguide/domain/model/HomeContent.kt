package me.kristianconk.tvguide.domain.model

data class HomeContent(
    val sections: List<HomeSection>
)

data class HomeSection(
    val type: HomeSectionType,
    val result: Result<PagedResult<Movie>>
)

sealed interface HomeSectionType {
    data class Category(val category: MovieCategory): HomeSectionType
    data class ByGenre(val genre: Genre): HomeSectionType
}
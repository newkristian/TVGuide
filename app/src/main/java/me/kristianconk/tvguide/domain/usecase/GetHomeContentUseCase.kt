package me.kristianconk.tvguide.domain.usecase

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import me.kristianconk.tvguide.domain.model.HomeContent
import me.kristianconk.tvguide.domain.model.HomeSection
import me.kristianconk.tvguide.domain.model.HomeSectionType
import me.kristianconk.tvguide.domain.model.MovieCategory

class GetHomeContentUseCase(
    private val getGenresUseCase: GetGenresUseCase,
    private val getMoviesByGenreUseCase: GetMoviesByGenreUseCase,
    private val getMoviesByCategoryUseCase: GetMoviesByCategoryUseCase
) {
    suspend operator fun invoke(
        categories: List<MovieCategory> = DEFAULT_CATEGORIES,
        genreIds: List<Int> = DEFAULT_GENRE_IDS
    ): HomeContent = coroutineScope {
        // 1 obtener lista de generos
        val genresDeferred = async { getGenresUseCase() }
        // 2 para cada categoria obtener peliculas
        val categorySections = categories.map { category ->
            async {
                HomeSection(
                    type = HomeSectionType.Category(category),
                    result = getMoviesByCategoryUseCase(category)
                )
            }
        }
        // 3 obtener peliculas por generos
        // 3.1 verificar primero que existen los ids que estamos pasando por parametro
        val availableGenres = genresDeferred.await().getOrDefault(emptyList()).associateBy { it.id }
        val genreSections = genreIds.mapNotNull { availableGenres[it] }.map { genre ->
            async {
                HomeSection(
                    type = HomeSectionType.ByGenre(genre),
                    result = getMoviesByGenreUseCase(genre.id)
                )
            }
        }
        // 4 esperar y juntar todo en un solo resultado
        HomeContent(sections = categorySections.awaitAll() + genreSections.awaitAll())
    }

    companion object {
        val DEFAULT_CATEGORIES = listOf(
            MovieCategory.TRENDING,
            MovieCategory.POPULAR,
            MovieCategory.NOW_PLAYING,
            MovieCategory.TOP_RATED,
            MovieCategory.UPCOMING
        )

        // Accion, comedia, drama, terror, ciencia ficcion, animacion
        val DEFAULT_GENRE_IDS = listOf(28, 35, 18, 27, 878, 16, 10749)
    }
}
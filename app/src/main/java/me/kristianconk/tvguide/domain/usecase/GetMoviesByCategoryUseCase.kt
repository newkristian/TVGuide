package me.kristianconk.tvguide.domain.usecase

import me.kristianconk.tvguide.domain.model.Movie
import me.kristianconk.tvguide.domain.model.MovieCategory
import me.kristianconk.tvguide.domain.model.PagedResult
import me.kristianconk.tvguide.domain.repository.MovieRepository

/**
 * Obtiene las películas de una categoria (popular, en cartelera, próximamente, ...)
 */
class GetMoviesByCategoryUseCase(
    private val movieRepository: MovieRepository
) {
    suspend operator fun invoke(category: MovieCategory, page: Int = 1): Result<PagedResult<Movie>> {
        return movieRepository.getMovies(category, page)
    }
}
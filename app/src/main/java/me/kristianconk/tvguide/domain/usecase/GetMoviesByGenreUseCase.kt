package me.kristianconk.tvguide.domain.usecase

import me.kristianconk.tvguide.domain.model.Movie
import me.kristianconk.tvguide.domain.model.PagedResult
import me.kristianconk.tvguide.domain.repository.MovieRepository

/**
 * Obtener películas por género
 */
class GetMoviesByGenreUseCase(
    private val movieRepository: MovieRepository
) {
    suspend operator fun invoke(genreId: Int, page: Int = 1): Result<PagedResult<Movie>> =
        movieRepository.getByGenre(genreId, page)
}
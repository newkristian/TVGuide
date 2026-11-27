package me.kristianconk.tvguide.domain.usecase

import me.kristianconk.tvguide.domain.model.Movie
import me.kristianconk.tvguide.domain.model.PagedResult
import me.kristianconk.tvguide.domain.repository.MovieRepository

class SearchMoviesUseCase(
    private val movieRepository: MovieRepository
) {

    suspend operator fun invoke(query: String, page: Int = 1): Result<PagedResult<Movie>> =
        movieRepository.search(query, page)
}
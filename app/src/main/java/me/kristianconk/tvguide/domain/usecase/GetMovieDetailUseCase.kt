package me.kristianconk.tvguide.domain.usecase

import me.kristianconk.tvguide.domain.model.MovieDetail
import me.kristianconk.tvguide.domain.repository.MovieRepository

class GetMovieDetailUseCase(
    private val movieRepository: MovieRepository
) {
    suspend operator fun invoke(movieId: Int): Result<MovieDetail> =
        movieRepository.getDetail(movieId)
}
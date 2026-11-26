package me.kristianconk.tvguide.domain.usecase

import me.kristianconk.tvguide.domain.model.Genre
import me.kristianconk.tvguide.domain.repository.MovieRepository

/**
 * Lista de géneros disponibles
 */
class GetGenresUseCase(
    private val movieRepository: MovieRepository
) {
    suspend operator fun invoke(): Result<List<Genre>> = movieRepository.getGenres()
}
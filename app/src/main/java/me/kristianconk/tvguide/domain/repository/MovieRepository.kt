package me.kristianconk.tvguide.domain.repository

import me.kristianconk.tvguide.domain.model.Genre
import me.kristianconk.tvguide.domain.model.Movie
import me.kristianconk.tvguide.domain.model.MovieCategory
import me.kristianconk.tvguide.domain.model.MovieDetail
import me.kristianconk.tvguide.domain.model.PagedResult

interface MovieRepository {
    // Home
    suspend fun getMovies(category: MovieCategory, page: Int = 1): Result<PagedResult<Movie>>

    // Géneros
    suspend fun getGenres(): Result<List<Genre>>
    suspend fun getByGenre(genreId: Int, page: Int = 1): Result<PagedResult<Movie>>

    // Búsqueda
    suspend fun search(query: String, page: Int = 1): Result<PagedResult<Movie>>

    // Detalle
    suspend fun getDetail(movieId: Int): Result<MovieDetail>
}
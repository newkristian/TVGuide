package me.kristianconk.tvguide.data.repository

import me.kristianconk.tvguide.data.api.TmdbApiService
import me.kristianconk.tvguide.data.mapper.toDomain
import me.kristianconk.tvguide.domain.model.Genre
import me.kristianconk.tvguide.domain.model.Movie
import me.kristianconk.tvguide.domain.model.MovieCategory
import me.kristianconk.tvguide.domain.model.MovieDetail
import me.kristianconk.tvguide.domain.model.PagedResult
import me.kristianconk.tvguide.domain.repository.MovieRepository

class MovieRepositoryImpl(
    private val api: TmdbApiService
) : MovieRepository {
    override suspend fun getMovies(
        category: MovieCategory,
        page: Int
    ): Result<PagedResult<Movie>> = runCatching {
        val result = when (category) {
            MovieCategory.TRENDING -> api.getTrendingMovies(page)
            else -> api.getMoviesByCategory(categoryToNameRequest(category), page)
        }
        result.toDomain { it.toDomain() }
    }

    override suspend fun getGenres(): Result<List<Genre>> = runCatching {
        api.getGenres().genres.map { it.toDomain() }
    }

    override suspend fun getByGenre(
        genreId: Int,
        page: Int
    ): Result<PagedResult<Movie>> = runCatching {
        api.getMoviesByGenre(genreId = genreId, page = page).toDomain { it.toDomain() }
    }

    override suspend fun search(
        query: String,
        page: Int
    ): Result<PagedResult<Movie>> = runCatching {
        api.searchMovies(query = query, page = page).toDomain { it.toDomain() }
    }

    override suspend fun getDetail(movieId: Int): Result<MovieDetail> = runCatching {
        api.getMovieDetail(movieId).toDomain()
    }

    private fun categoryToNameRequest(category: MovieCategory): String {
        return when (category) {
            MovieCategory.POPULAR -> "popular"
            MovieCategory.TRENDING -> "" // aqui no debe entrar
            MovieCategory.NOW_PLAYING -> "now_playing"
            MovieCategory.UPCOMING -> "upcoming"
            MovieCategory.TOP_RATED -> "top_rated"
        }
    }
}
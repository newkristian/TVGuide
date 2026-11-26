package me.kristianconk.tvguide.data.repository

import me.kristianconk.tvguide.domain.model.Genre
import me.kristianconk.tvguide.domain.model.Movie
import me.kristianconk.tvguide.domain.model.MovieCategory
import me.kristianconk.tvguide.domain.model.MovieDetail
import me.kristianconk.tvguide.domain.model.PagedResult
import me.kristianconk.tvguide.domain.repository.MovieRepository

class MovieRepositoryImpl(): MovieRepository {
    override suspend fun getMovies(
        category: MovieCategory,
        page: Int
    ): Result<PagedResult<Movie>> {
        return Result.success(PagedResult(emptyList(), 1, false))
    }

    override suspend fun getGenres(): Result<List<Genre>> {
        return Result.success(emptyList())
    }

    override suspend fun getByGenre(
        genreId: Int,
        page: Int
    ): Result<PagedResult<Movie>> {
        return Result.success(PagedResult(emptyList(), 1, false))
    }

    override suspend fun search(
        query: String,
        page: Int
    ): Result<PagedResult<Movie>> {
        return Result.success(PagedResult(emptyList(), 1, false))
    }

    override suspend fun getDetail(movieId: Int): Result<MovieDetail> {
        return Result.failure(NotImplementedError())
    }
}
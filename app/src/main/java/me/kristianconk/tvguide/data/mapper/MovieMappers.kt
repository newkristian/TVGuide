package me.kristianconk.tvguide.data.mapper

import me.kristianconk.tvguide.data.dto.GenreDto
import me.kristianconk.tvguide.data.dto.MovieDetailDto
import me.kristianconk.tvguide.data.dto.MovieDto
import me.kristianconk.tvguide.data.dto.PagedResponseDto
import me.kristianconk.tvguide.domain.model.Genre
import me.kristianconk.tvguide.domain.model.Movie
import me.kristianconk.tvguide.domain.model.MovieDetail
import me.kristianconk.tvguide.domain.model.PagedResult
import me.kristianconk.tvguide.utils.tmdbImageUrl

fun MovieDto.toDomain() = Movie(
    id = id,
    title = title,
    shortDescription = overview,
    imageUrl = posterPath?.let { "https://image.tmdb.org/t/p/w500$it" },
    rating = voteAverage,
    genres = genreIds,
    releaseDate = releaseDate,
    popularity = popularity
)

fun <T, R> PagedResponseDto<T>.toDomain(mapper: (T) -> R): PagedResult<R> {
    return PagedResult(
        items = results.map(mapper),
        page = page,
        hasMore = page < totalPages
    )
}

fun GenreDto.toDomain() = Genre(
    id = id,
    name = name
)

fun MovieDetailDto.toDomain() = MovieDetail(
    movie = Movie(
        id = id,
        title = title,
        shortDescription = overview,
        imageUrl = tmdbImageUrl(posterPath),
        rating = voteAverage,
        genres = genres.map { it.id },
        releaseDate = releaseDate,
        popularity = popularity
    ),
    runtimeMinutes = runtime,
    genres = genres.map { it.toDomain() },
    trailerKey = videos?.results?.firstOrNull({ v -> v.site == "YouTube" })?.key,
    similar = similar?.results?.map { it.toDomain() }.orEmpty()
)
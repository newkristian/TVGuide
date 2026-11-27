package me.kristianconk.tvguide.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import me.kristianconk.tvguide.domain.model.Movie

@Serializable
data class PagedResponseDto<T>(
    val page: Int,
    val results: List<T>,
    @SerialName("totalPages") val totalPages: Int,
    @SerialName("totalResults") val totalResults: Int
)

@Serializable
data class MovieDto(
    val id: Int,
    val title: String,
    @SerialName("overview") val overview: String = "",
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("vote_average") val voteAverage: Double? = null,
    @SerialName("genre_ids") val genreIds: List<Int> = emptyList(),
    @SerialName("release_date") val releaseDate: String? = null,
    val popularity: Double = 0.0

)

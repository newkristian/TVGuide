package me.kristianconk.tvguide.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieDetailDto(
    val id: Int,
    val title: String,
    @SerialName("overview") val overview: String = "",
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("vote_average") val voteAverage: Double? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    val popularity: Double = 0.0,
    val runtime: Int? = null,
    val genres: List<GenreDto> = emptyList(),
    val videos: VideoListResponseDto? = null,
    val similar: PagedResponseDto<MovieDto>? = null
)

@Serializable
data class VideoListResponseDto(
    val results: List<VideoDto> = emptyList()
)

@Serializable
data class VideoDto(
    val key: String,
    val site: String,
    val type: String,
    val official: Boolean = false
)
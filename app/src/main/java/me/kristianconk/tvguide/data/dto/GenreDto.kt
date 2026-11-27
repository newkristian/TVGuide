package me.kristianconk.tvguide.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class GenreDto(
    val id: Int,
    val name: String
)

@Serializable
data class GenreListResponseDto(
    val genres: List<GenreDto>
)
package me.kristianconk.tvguide.domain.model

/**
 * Modelo principal de un programa de television
 */
data class Movie(
    val id: Int,
    val title: String,
    val shortDescription: String,
    val imageUrl: String?,
    val rating: Double?, // calificacion
    val genres: List<Int>, // lista de generos, (revisar en el futuro usar enum)
    val releaseDate: String?, // fecha de estreno (cambiar a date de kotlinx)
    val popularity: Double // popularidad
)

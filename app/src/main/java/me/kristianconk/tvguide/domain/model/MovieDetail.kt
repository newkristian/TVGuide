package me.kristianconk.tvguide.domain.model

data class MovieDetail(
    val movie: Movie,
    val runtimeMinutes: Int?,
    val genres: List<Genre>,

    val trailerKey: String?,      // clave de YouTube
    val similar: List<Movie>
)

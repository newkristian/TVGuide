package me.kristianconk.tvguide.utils

private const val TMDB_IMAGE_BASE = "https://image.tmdb.org/t/p/"

fun tmdbImageUrl(path: String?, size: String = "w342"): String? =
    path?.let { TMDB_IMAGE_BASE + size + it }
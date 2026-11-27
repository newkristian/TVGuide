package me.kristianconk.tvguide.presentation.components

import me.kristianconk.tvguide.domain.model.Genre
import me.kristianconk.tvguide.domain.model.HomeContent
import me.kristianconk.tvguide.domain.model.HomeSection
import me.kristianconk.tvguide.domain.model.HomeSectionType
import me.kristianconk.tvguide.domain.model.Movie
import me.kristianconk.tvguide.domain.model.MovieCategory
import me.kristianconk.tvguide.domain.model.MovieDetail
import me.kristianconk.tvguide.domain.model.PagedResult

val sampleMovie = Movie(
    id = 640146,
    title = "Ant-Man and the Wasp: Quantumania",
    shortDescription = "Super-Hero partners Scott Lang and Hope van Dyne, along with with Hope's parents Janet van Dyne and Hank Pym, and Scott's daughter Cassie Lang, find themselves exploring the Quantum Realm, interacting with strange new creatures and embarking on an adventure that will push them beyond the limits of what they thought possible.",
    imageUrl = "https://image.tmdb.org/t/p/w342/gMJngTNfaqCSCqGD4y8lVMZXKDn.jpg",
    rating = 6.5,
    genres = listOf(28, 12, 878),
    releaseDate = "2023-02-15",
    popularity = 8567.865
)

val sampleMovie2 = Movie(
    id = 502356,
    title = "The Super Mario Bros. Movie",
    shortDescription = "\"While working underground to fix a water main, Brooklyn plumbers—and brothers—Mario and Luigi are transported down a mysterious pipe and wander into a magical new world. But when the brothers are separated, Mario embarks on an epic quest to find Luigi.",
    imageUrl = "https://image.tmdb.org/t/p/w342/iJQIbOPm81fPEGKt5BPuZmfnA54.jpg",
    rating = 7.5,
    genres = listOf(16, 12, 10751, 14, 35),
    releaseDate = "2023-04-05",
    popularity = 6572.614
)

val sampleMovies = listOf<Movie>(
    sampleMovie,
    sampleMovie2
)

val sampleGenres = listOf<Genre>(
    Genre(28, "Action"),
    Genre(16, "Animation"),
    Genre(18, "Drama"),
    Genre(14, "Fantasy"),
    Genre(36, "Historia"),
    Genre(878, "Science Fiction"),
    Genre(53, "Thriller"),
    Genre(37, "Western")
)

val homeContentSuccess = HomeSection(
    HomeSectionType.Category(MovieCategory.TRENDING),
    Result.success(PagedResult(sampleMovies, 1, false))
)

val homeContentError = HomeSection(
    type = HomeSectionType.ByGenre(Genre(16, "Animation")),
    result = Result.failure(Exception("Error"))
)

val sampleHomeContent = HomeContent(
    listOf(
        homeContentSuccess,
        homeContentError
    )
)

val sampleMovieDetail = MovieDetail(
    movie = sampleMovie,
    runtimeMinutes = 125,
    genres = sampleGenres.take(3),
    trailerKey = "ZlNFpri-Y40",
    similar = sampleMovies
)
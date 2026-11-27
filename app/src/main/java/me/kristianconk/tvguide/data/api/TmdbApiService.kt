package me.kristianconk.tvguide.data.api

import me.kristianconk.tvguide.data.dto.GenreListResponseDto
import me.kristianconk.tvguide.data.dto.MovieDetailDto
import me.kristianconk.tvguide.data.dto.MovieDto
import me.kristianconk.tvguide.data.dto.PagedResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApiService {
    // trending
    @GET("trending/movie/week")
    suspend fun getTrendingMovies(@Query("page") page: Int = 1): PagedResponseDto<MovieDto>

    // por categoria
    @GET("movie/{category}")
    suspend fun getMoviesByCategory(
        @Path("category") category: String,
        @Query("page") page: Int = 1
    ): PagedResponseDto<MovieDto>

    // lista de generos
    @GET("genre/movie/list")
    suspend fun getGenres(): GenreListResponseDto

    // peliculas por genero
    @GET("discover/movie")
    suspend fun getMoviesByGenre(
        @Query("with_genres") genreId: Int,
        @Query("page") page: Int = 1,
        @Query("sort_by") sortBy: String = "popularity.desc"
    ): PagedResponseDto<MovieDto>

    // busqueda
    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int = 1
    ): PagedResponseDto<MovieDto>

    // detalle
    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(
        @Path("movie_id") movieId: Int,
        @Query("append_to_response") appendToResponse: String = "videos,similar"
    ): MovieDetailDto
}
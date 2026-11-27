package me.kristianconk.tvguide.di

import me.kristianconk.tvguide.BuildConfig
import me.kristianconk.tvguide.data.api.RetrofitFactory
import me.kristianconk.tvguide.data.api.TmdbApiService
import me.kristianconk.tvguide.data.middleware.TmdbAuthInterceptor
import me.kristianconk.tvguide.data.repository.MovieRepositoryImpl
import me.kristianconk.tvguide.domain.repository.MovieRepository
import me.kristianconk.tvguide.domain.usecase.GetGenresUseCase
import me.kristianconk.tvguide.domain.usecase.GetHomeContentUseCase
import me.kristianconk.tvguide.domain.usecase.GetMovieDetailUseCase
import me.kristianconk.tvguide.domain.usecase.GetMoviesByCategoryUseCase
import me.kristianconk.tvguide.domain.usecase.GetMoviesByGenreUseCase
import me.kristianconk.tvguide.domain.usecase.SearchMoviesUseCase
import me.kristianconk.tvguide.presentation.detail.DetailViewModel
import me.kristianconk.tvguide.presentation.genre.GenreViewModel
import me.kristianconk.tvguide.presentation.home.HomeViewModel
import me.kristianconk.tvguide.presentation.search.SearchViewModel
import okhttp3.OkHttpClient
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit

val dataModule = module {
    single<TmdbAuthInterceptor> { TmdbAuthInterceptor(bearerToken = BuildConfig.TMDB_BEARER_TOKEN) }
    single<OkHttpClient> {
        RetrofitFactory.provideOkHttpClient {
            addInterceptor(get<TmdbAuthInterceptor>())
        }
    }
    single<Retrofit> { RetrofitFactory.provideMainRetrofit(get()) }
    single<TmdbApiService> { RetrofitFactory.getTmdbApiService(get()) }
    single<MovieRepository> { MovieRepositoryImpl(get()) }
}

val domainModule = module {
    factory<GetGenresUseCase> { GetGenresUseCase(get()) }
    factory<GetMovieDetailUseCase> { GetMovieDetailUseCase(get()) }
    factory<GetMoviesByCategoryUseCase> { GetMoviesByCategoryUseCase(get()) }
    factory<GetMoviesByGenreUseCase> { GetMoviesByGenreUseCase(get()) }
    factory<GetHomeContentUseCase> { GetHomeContentUseCase(get(), get(), get()) }
    factory<SearchMoviesUseCase> { SearchMoviesUseCase(get()) }
}

val presentationModule = module {
    viewModel { HomeViewModel(get(), get(), get()) }
    viewModel { (movieId: Int) -> DetailViewModel(movieId, get()) }
    viewModel { (genreId: Int, genreName: String) -> GenreViewModel(genreId, genreName, get()) }
    viewModel { SearchViewModel(get()) }
}

val applicationModule: List<Module> = listOf(dataModule, domainModule, presentationModule)
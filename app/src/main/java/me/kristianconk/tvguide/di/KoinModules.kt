package me.kristianconk.tvguide.di

import me.kristianconk.tvguide.data.repository.MovieRepositoryImpl
import me.kristianconk.tvguide.domain.repository.MovieRepository
import me.kristianconk.tvguide.domain.usecase.GetGenresUseCase
import me.kristianconk.tvguide.domain.usecase.GetHomeContentUseCase
import me.kristianconk.tvguide.domain.usecase.GetMovieDetailUseCase
import me.kristianconk.tvguide.domain.usecase.GetMoviesByCategoryUseCase
import me.kristianconk.tvguide.domain.usecase.GetMoviesByGenreUseCase
import me.kristianconk.tvguide.presentation.detail.DetailViewModel
import me.kristianconk.tvguide.presentation.home.HomeViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val dataModule = module {
    single<MovieRepository> { MovieRepositoryImpl() }
}

val domainModule = module {
    factory<GetGenresUseCase> { GetGenresUseCase(get()) }
    factory<GetMovieDetailUseCase> { GetMovieDetailUseCase(get()) }
    factory<GetMoviesByCategoryUseCase> { GetMoviesByCategoryUseCase(get()) }
    factory<GetMoviesByGenreUseCase> { GetMoviesByGenreUseCase(get()) }
    factory<GetHomeContentUseCase> { GetHomeContentUseCase(get(), get(), get()) }
}

val presentationModule = module {
    viewModel { HomeViewModel(get()) }
    viewModel { (movieId: Int) -> DetailViewModel(movieId, get()) }
}

val applicationModule: List<Module> = listOf(dataModule, domainModule, presentationModule)
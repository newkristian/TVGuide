package me.kristianconk.tvguide.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import me.kristianconk.tvguide.presentation.detail.DetailScreen
import me.kristianconk.tvguide.presentation.detail.DetailSideEffect
import me.kristianconk.tvguide.presentation.detail.DetailViewModel
import me.kristianconk.tvguide.presentation.genre.GenreScreen
import me.kristianconk.tvguide.presentation.genre.GenreSideEffect
import me.kristianconk.tvguide.presentation.genre.GenreViewModel
import me.kristianconk.tvguide.presentation.home.HomeScreen
import me.kristianconk.tvguide.presentation.home.HomeSideEffect
import me.kristianconk.tvguide.presentation.home.HomeViewModel
import me.kristianconk.tvguide.presentation.search.SearchScreen
import me.kristianconk.tvguide.presentation.search.SearchSideEffect
import me.kristianconk.tvguide.presentation.search.SearchViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
data object HomeRoute

@Serializable
data class DetailRoute(val showId: Int)

@Serializable
data class GenreRoute(val genreId: Int, val genreName: String)

@Serializable
data object SearchRoute


@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute
    ) {
        composable<HomeRoute> {
            val viewModel: HomeViewModel = koinViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(viewModel.sideEffects) {
                viewModel.sideEffects.collect { effect ->
                    when (effect) {
                        is HomeSideEffect.NavigateToDetail -> {
                            navController.navigate(DetailRoute(showId = effect.movieId))
                        }

                        is HomeSideEffect.ShowError -> {
                            // Mostrar Snackbar en HomeScreen
                        }

                        is HomeSideEffect.NavigateToGenre -> {
                            navController.navigate(GenreRoute(effect.genreId, effect.genreName))
                        }
                        HomeSideEffect.NavigateToSearch -> navController.navigate(SearchRoute)
                    }
                }
            }
            HomeScreen(uiState = uiState, onAction = viewModel::onAction)
        }
        composable<DetailRoute> { backStackEntry ->
            val route: DetailRoute = backStackEntry.toRoute()
            val viewModel: DetailViewModel = koinViewModel(
                parameters = { parametersOf(route.showId) }
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel.sideEffects) {
                viewModel.sideEffects.collect { effect ->
                    when (effect) {
                        DetailSideEffect.GoBack -> navController.navigateUp()
                        is DetailSideEffect.NavigateToDetail -> navController.navigate(
                            DetailRoute(
                                effect.movieId
                            )
                        )
                    }
                }
            }

            DetailScreen(
                uiState = uiState,
                onAction = viewModel::onAction
            )
        }
        composable<GenreRoute> { backStackEntry ->
            val route: GenreRoute = backStackEntry.toRoute()
            val viewModel: GenreViewModel = koinViewModel(
                parameters = { parametersOf(route.genreId, route.genreName) }
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel.sideEffects) {
                viewModel.sideEffects.collect { effect ->
                    when (effect) {
                        GenreSideEffect.GoBack -> navController.navigateUp()
                        is GenreSideEffect.NavigateToDetail -> navController.navigate(
                            DetailRoute(
                                showId = effect.movieId
                            )
                        )
                    }
                }
            }

            GenreScreen(uiState, viewModel::onAction)
        }
        composable<SearchRoute> {
            val viewModel: SearchViewModel = koinViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(viewModel.sideEffects) {
                viewModel.sideEffects.collect { effect ->
                    when (effect) {
                        SearchSideEffect.GoBack -> navController.navigateUp()
                        is SearchSideEffect.NavigateToDetail -> navController.navigate(
                            DetailRoute( effect.movieId)
                        )
                    }
                }
            }
            SearchScreen(uiState = uiState, onAction = viewModel::onAction)
        }
    }
}

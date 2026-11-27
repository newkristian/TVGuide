package me.kristianconk.tvguide.presentation.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import me.kristianconk.tvguide.domain.model.Genre
import me.kristianconk.tvguide.domain.model.HomeContent
import me.kristianconk.tvguide.domain.model.HomeSectionType
import me.kristianconk.tvguide.domain.model.Movie
import me.kristianconk.tvguide.domain.model.MovieCategory
import me.kristianconk.tvguide.presentation.components.GenreChips
import me.kristianconk.tvguide.presentation.components.HeroCarousel
import me.kristianconk.tvguide.presentation.components.HomeTopBar
import me.kristianconk.tvguide.presentation.components.MovieSection
import me.kristianconk.tvguide.presentation.components.sampleHomeContent
import me.kristianconk.tvguide.presentation.theme.TVGuideTheme

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier
) {
    HomeScreenContent(
        uiState.isLoading,
        uiState.isRefreshing,
        uiState.content,
        onMovieClick = { id -> onAction(HomeAction.ShowDetail(id)) },
        onSearchClick = { onAction(HomeAction.OpenSearch) },
        onRetrySection = { type -> onAction(HomeAction.RetrySection(type)) },
        onRefresh = { onAction(HomeAction.Refresh) },
        onGenreClick = { genre -> onAction(HomeAction.OpenGenre(genre))},
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    isLoading: Boolean,
    isRefreshing: Boolean,
    content: HomeContent,
    onMovieClick: (Int) -> Unit,
    onSearchClick: () -> Unit,
    onRetrySection: (HomeSectionType) -> Unit,
    onRefresh: () -> Unit,
    onGenreClick: (Genre) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val listState = rememberLazyListState()

    val genres = content.sections
        .mapNotNull { (it.type as? HomeSectionType.ByGenre)?.genre }
    val trendingSection = content.sections.firstOrNull {
        it.type == HomeSectionType.Category(MovieCategory.TRENDING)
    }
    // tomar las primeras 5 peliculas en tendencia
    val heroMovies: List<Movie> = trendingSection?.result?.getOrNull()?.items?.take(5).orEmpty()
    // eliminar tendencia de las secciones inferiores
    val visibleSections = content.sections.filterNot {
        it.type == HomeSectionType.Category(
            MovieCategory.TRENDING
        ) && heroMovies.isNotEmpty()
    }
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = { HomeTopBar(onSearchClick = onSearchClick, scrollBehavior) }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding), contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        if (heroMovies.isNotEmpty()) {
                            HeroCarousel(movies = heroMovies, onDetailsClick = onMovieClick)
                        }
                    }
                    item {
                        GenreChips(
                            genres = genres,
                            onGenreClick = onGenreClick,
                            modifier = Modifier
                        )
                    }

                    items(visibleSections, key = { it.type.toString() }) { section ->
                        val seeMoreCallback: (() -> Unit)? =
                            (section.type as? HomeSectionType.ByGenre)?.let { byGenre ->
                                { onGenreClick(byGenre.genre) }
                            }
                        MovieSection(
                            section = section,
                            onMovieClick = onMovieClick,
                            onRetry = { onRetrySection(section.type) },
                            onSeeMoreClick = seeMoreCallback
                        )
                    }

                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Preview
@Composable
private fun HomeScreenPrev() {
    TVGuideTheme() {
        HomeScreen(uiState = HomeUiState(false, sampleHomeContent, null), onAction = {})
    }
}

@Preview
@Composable
private fun HomeScreenLoadingPrev() {
    TVGuideTheme() {
        HomeScreen(
            uiState = HomeUiState(true, HomeContent(emptyList())),
            onAction = {}
        )
    }

}
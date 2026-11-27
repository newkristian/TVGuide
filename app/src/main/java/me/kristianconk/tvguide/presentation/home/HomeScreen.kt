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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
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

// Hero + chips van antes de las secciones en la LazyColumn
private const val SECTIONS_OFFSET = 2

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
    modifier: Modifier = Modifier
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var selectedGenreId by rememberSaveable { mutableStateOf<Int?>(null) }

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
                            selectedId = selectedGenreId,
                            onSelect = { genreId ->
                                selectedGenreId = genreId
                                val target: Int? = if (genreId == null) {
                                    0
                                } else {
                                    val index = visibleSections.indexOfFirst {
                                        (it.type as? HomeSectionType.ByGenre)?.genre?.id == genreId
                                    }
                                    if (index >= 0) index + SECTIONS_OFFSET else null
                                }
                                target?.let { scope.launch { listState.animateScrollToItem(it) } }
                            }
                        )
                    }

                    items(visibleSections, key = { it.type.toString() }) { section ->
                        MovieSection(
                            section = section,
                            onMovieClick = onMovieClick,
                            onRetry = { onRetrySection(section.type) }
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
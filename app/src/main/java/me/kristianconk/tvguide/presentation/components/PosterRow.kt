package me.kristianconk.tvguide.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import me.kristianconk.tvguide.domain.model.Movie
import me.kristianconk.tvguide.presentation.theme.TVGuideTheme

@Composable
fun PosterRow(
    movies: List<Movie>,
    onMovieClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onSeeMoreClick: (() -> Unit)? = null
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(movies, key = { it.id }) { movie ->
            PosterCard(movie = movie, onClick = { onMovieClick(movie.id) })
        }
        if (onSeeMoreClick != null) {
            item(key = "see_more") {
                SeeMoreCard(onSeeMoreClick)
            }
        }
    }
}

@Preview
@Composable
private fun PosterRowPrev() {
    TVGuideTheme() {
        Surface() {
            PosterRow(sampleMovies, { })
        }
    }
}
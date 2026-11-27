package me.kristianconk.tvguide.presentation.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.magnifier
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import me.kristianconk.tvguide.domain.model.Genre
import me.kristianconk.tvguide.domain.model.MovieDetail
import me.kristianconk.tvguide.presentation.components.DetailHeader
import me.kristianconk.tvguide.presentation.components.ErrorRow
import me.kristianconk.tvguide.presentation.components.MetaPill
import me.kristianconk.tvguide.presentation.components.PosterRow
import me.kristianconk.tvguide.presentation.components.RatingPill
import me.kristianconk.tvguide.presentation.components.sampleMovieDetail
import me.kristianconk.tvguide.presentation.theme.TVGuideTheme

@Composable
fun DetailScreen(
    uiState: DetailUiState,
    onAction: (DetailAction) -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else if (uiState.error != null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            ErrorRow { onAction(DetailAction.Retry) }
        }
    } else {
        uiState.detail?.let { detail ->
            DetailScreenContent(
                detail = detail,
                onBackClick = { onAction(DetailAction.NavigateBack) },
                onShareClick = {
                    onAction(
                        DetailAction.ShareMovie(
                            detail.movie.title,
                            detail.trailerKey
                        )
                    )
                },
                onWatchTrailer = { key -> onAction(DetailAction.WatchTrailer(key)) },
                onMovieClick = { id -> onAction(DetailAction.ShowSimilarDetail(id)) },
                onGenreClick = { genre -> onAction(DetailAction.OpenGenre(genre)) },
                modifier = modifier
            )
        }
    }
}

@Composable
fun DetailScreenContent(
    detail: MovieDetail,
    onBackClick: () -> Unit,
    onShareClick: () -> Unit,
    onWatchTrailer: (youtubeKey: String) -> Unit,
    onMovieClick: (Int) -> Unit,
    onGenreClick: (Genre) -> Unit,
    modifier: Modifier = Modifier
) {
    val movie = detail.movie

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            DetailHeader(
                imageUrl = movie.imageUrl,
                onBackClick = onBackClick,
                onShareClick = onShareClick
            )
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(12.dp))

                MetaRow(detail = detail, onGenreClick)

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = { detail.trailerKey?.let(onWatchTrailer) },
                    enabled = detail.trailerKey != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (detail.trailerKey != null) "Ver tráiler oficial"
                        else "Tráiler no disponible"
                    )
                }

                Spacer(Modifier.height(24.dp))

                SectionTitle(
                    text = "Sinopsis",
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp)
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = movie.shortDescription.ifBlank { "Sin sinopsis disponible." },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }


        if (detail.similar.isNotEmpty()) {
            item {
                SectionTitle(
                    text = "Películas similares y recomendadas",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item {
                PosterRow(
                    movies = detail.similar,
                    onMovieClick = onMovieClick,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
    }
}


// Metadatos: rating, año, duración y géneros
@Composable
private fun MetaRow(detail: MovieDetail, onGenreClick: (Genre) -> Unit) {
    val colors = MaterialTheme.colorScheme

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item { RatingPill(voteAverage = detail.movie.rating ?: 0.0) }

        detail.movie.releaseDate?.let { year ->
            item {
                MetaPill(
                    text = year.take(4),
                    containerColor = colors.surfaceContainerHigh,
                    contentColor = colors.onSurface
                )
            }
        }

        formatRuntime(detail.runtimeMinutes)?.let { runtime ->
            item {
                MetaPill(
                    text = runtime,
                    containerColor = colors.surfaceContainerHigh,
                    contentColor = colors.onSurfaceVariant
                )
            }
        }

        items(detail.genres, key = { it.id }) { genre ->
            MetaPill(
                text = genre.name,
                containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
                modifier = Modifier.clickable(enabled = true, onClick = { onGenreClick(genre)})
            )
        }
    }
}


// ---------------------------------------------------------------------------
// Utilidades
// ---------------------------------------------------------------------------

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
    )
}

private fun formatRuntime(minutes: Int?): String? =
    minutes?.takeIf { it > 0 }?.let { "${it / 60}h ${it % 60}m" }

@Preview
@Composable
private fun DetailScreenSuccessPrev() {
    TVGuideTheme() {
        DetailScreen(DetailUiState(false, sampleMovieDetail), {})
    }
}

@Preview
@Composable
private fun DetailScreenErrorPrev() {
    TVGuideTheme() {
        DetailScreen(DetailUiState(false, null, "Error al cargar datos"), {})
    }

}
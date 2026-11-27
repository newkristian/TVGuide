package me.kristianconk.tvguide.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import me.kristianconk.tvguide.domain.model.Genre
import me.kristianconk.tvguide.presentation.theme.TVGuideTheme


@Composable
fun GenreChips(
    genres: List<Genre>,
    onGenreClick: (Genre) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.padding(vertical = 8.dp)
    ) {
        items(genres, key = { it.id }) { genre ->
            FilterChip(
                selected = false,
                onClick = { onGenreClick(genre) },
                label = { Text(genre.name) }
            )
        }
    }
}

@Preview
@Composable
private fun GenreChipsPrev() {
    TVGuideTheme() {
        Surface(color = MaterialTheme.colorScheme.background) { }
        GenreChips(
            genres = listOf(Genre(2, "Drama")),
            {}
        )
    }

}
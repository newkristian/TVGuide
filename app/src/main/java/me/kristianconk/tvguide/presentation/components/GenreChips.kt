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
    selectedId: Int?,
    onSelect: (Int?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedId == null,
                onClick = { onSelect(null) },
                label = { Text("Todos") }
            )
        }
        items(genres, key = { it.id }) { genre ->
            FilterChip(
                selected = selectedId == genre.id,
                onClick = { onSelect(genre.id) },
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
            selectedId = null
        ) { }
    }

}
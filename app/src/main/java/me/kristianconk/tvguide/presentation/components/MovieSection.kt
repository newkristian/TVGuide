package me.kristianconk.tvguide.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import me.kristianconk.tvguide.domain.model.HomeSection
import me.kristianconk.tvguide.domain.model.HomeSectionType
import me.kristianconk.tvguide.domain.model.MovieCategory
import me.kristianconk.tvguide.presentation.theme.TVGuideTheme

@Composable
fun MovieSection(
    section: HomeSection,
    onMovieClick: (Int) -> Unit,
    onRetry: () -> Unit,
    onSeeMoreClick: (() -> Unit)? = null
) {
    Column(modifier = Modifier.padding(top = 16.dp)) {
        SectionHeader(type = section.type)
        Spacer(Modifier.height(8.dp))
        section.result.fold(
            onSuccess = { page ->
                PosterRow(
                    movies = if (onSeeMoreClick != null) page.items.take(4) else page.items,
                    onMovieClick = onMovieClick,
                    onSeeMoreClick = onSeeMoreClick
                )
            },
            onFailure = { ErrorRow(onRetry = onRetry) }
        )
    }
}

@Composable
private fun SectionHeader(type: HomeSectionType) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = type.icon(),
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = type.title(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun HomeSectionType.title(): String = when (this) {
    is HomeSectionType.ByGenre -> genre.name
    is HomeSectionType.Category -> when (category) {
        MovieCategory.TRENDING -> "En tendencia"
        MovieCategory.POPULAR -> "Populares"
        MovieCategory.NOW_PLAYING -> "En cartelera"
        MovieCategory.UPCOMING -> "Próximamente"
        MovieCategory.TOP_RATED -> "Mejor valoradas"
    }
}

private fun HomeSectionType.icon(): ImageVector = when (this) {
    is HomeSectionType.ByGenre -> Icons.Filled.Movie
    is HomeSectionType.Category -> when (category) {
        MovieCategory.TRENDING -> Icons.Filled.Whatshot
        MovieCategory.POPULAR -> Icons.Filled.TrendingUp
        MovieCategory.NOW_PLAYING -> Icons.Filled.Theaters
        MovieCategory.UPCOMING -> Icons.Filled.CalendarMonth
        MovieCategory.TOP_RATED -> Icons.Filled.EmojiEvents
    }
}

@Preview
@Composable
private fun MovieSectionSuccessPrev() {
    TVGuideTheme() {
        MovieSection(
            section = homeContentSuccess,
            onMovieClick = {},
            {}
        ) { }
    }
}

@Preview
@Composable
private fun MovieSectionErrorPrev() {
    TVGuideTheme() {
        MovieSection(
            section = homeContentError,
            onMovieClick = {},
            {}
        ) { }
    }

}
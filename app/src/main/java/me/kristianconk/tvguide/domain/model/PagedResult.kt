package me.kristianconk.tvguide.domain.model

data class PagedResult<T>(
    val items: List<T>,
    val page: Int,
    val hasMore: Boolean
)
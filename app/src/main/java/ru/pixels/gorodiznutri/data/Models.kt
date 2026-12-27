package ru.pixels.gorodiznutri.data

import androidx.annotation.DrawableRes

/** Точка маршрута: «1. Мозаичный двор / Свободный вход / ★ 4,9». */
data class RoutePoint(
    val order: Int,
    val name: String,
    val access: String,
    val rating: Double,
)

data class Walk(
    val id: String,
    val title: String,
    val duration: String,
    val distanceKm: Double,
    val rating: Double,
    val reviewsCount: Int,
    val visitedDate: String?,
    val interest: String,
    val description: String,
    @DrawableRes val imageRes: Int,
    val points: List<RoutePoint>,
) {
    val locationsCount: Int get() = points.size
}

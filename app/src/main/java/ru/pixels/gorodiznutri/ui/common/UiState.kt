package ru.pixels.gorodiznutri.ui.common

import ru.pixels.gorodiznutri.data.Walk
import java.util.Locale

/** Три состояния загрузки данных: индикатор, ошибка, готовые данные. */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Error(val message: String) : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
}

fun formatDecimal(value: Double): String = String.format(Locale("ru", "RU"), "%.1f", value)

fun locationsLabel(count: Int): String {
    val mod100 = count % 100
    val mod10 = count % 10
    val word = when {
        mod100 in 11..14 -> "локаций"
        mod10 == 1 -> "локация"
        mod10 in 2..4 -> "локации"
        else -> "локаций"
    }
    return "$count $word"
}

fun Walk.metaLine(): String = "$duration · ${formatDecimal(distanceKm)} км · ${locationsLabel(locationsCount)}"

fun Walk.ratingLine(): String = "${formatDecimal(rating)} ($reviewsCount)"

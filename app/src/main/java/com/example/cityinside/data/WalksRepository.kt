package com.example.cityinside.data

import kotlinx.coroutines.delay
import com.example.cityinside.R
import java.io.IOException

/**
 * Переключатели для демонстрации состояний на защите.
 * SIMULATE_ERROR = true  -> на обоих экранах покажется ошибка с кнопкой «Повторить»
 * SIMULATE_EMPTY = true  -> главный экран покажет «Пока нет прогулок», у прогулки не будет точек
 */
object DemoConfig {
    const val SIMULATE_ERROR = false
    const val SIMULATE_EMPTY = false
}

/** Имитация загрузки с сервера: задержка + возможная ошибка. Данные демонстрационные. */
object WalksRepository {

    suspend fun getWalks(): List<Walk> {
        delay(1200)
        if (DemoConfig.SIMULATE_ERROR) throw IOException("Нет соединения с сервером")
        return if (DemoConfig.SIMULATE_EMPTY) emptyList() else walks
    }

    suspend fun getWalk(id: String): Walk {
        delay(800)
        if (DemoConfig.SIMULATE_ERROR) throw IOException("Нет соединения с сервером")
        val walk = walks.firstOrNull { it.id == id } ?: throw NoSuchElementException("Прогулка не найдена")
        return if (DemoConfig.SIMULATE_EMPTY) walk.copy(points = emptyList()) else walk
    }

    val interests = listOf("Дворы", "Архитектура", "Крыши", "Парки", "Места для фото")

    private val walks = listOf(
        Walk(
            id = "dvoriki",
            title = "Тайные дворики Петербурга",
            duration = "2 часа",
            distanceKm = 4.3,
            rating = 4.8,
            reviewsCount = 24,
            visitedDate = "18 декабря 2026",
            interest = "Дворы",
            description = "Прогулка по историческому центру Петербурга познакомит вас с красивыми мозаиками, необычными дворами и архитектурой старинных доходных домов.",
            imageRes = R.drawable.walk_dvoriki,
            points = listOf(
                RoutePoint(1, "Мозаичный дворик", "Свободный вход", 4.9),
                RoutePoint(2, "Дом Бака", "Осмотр снаружи", 4.9),
                RoutePoint(3, "Толстовский дом", "Ограниченный доступ", 4.5),
            ),
        ),
        Walk(
            id = "architecture",
            title = "Архитектура старого Петербурга",
            duration = "2 часа",
            distanceKm = 3.5,
            rating = 4.7,
            reviewsCount = 18,
            visitedDate = "18 декабря 2026",
            interest = "Архитектура",
            description = "Фасады старых доходных домов центра: лепнина, эркеры, башенки и необычные парадные.",
            imageRes = R.drawable.walk_architecture,
            points = listOf(
                RoutePoint(1, "Дом Зингера", "Осмотр снаружи", 4.9),
                RoutePoint(2, "Дом Лидваля", "Осмотр снаружи", 4.7),
                RoutePoint(3, "Елисеевский магазин", "Свободный вход", 4.8),
                RoutePoint(4, "Дом Бенуа", "Осмотр снаружи", 4.6),
            ),
        ),
        Walk(
            id = "parks",
            title = "Зелёные аллеи центра",
            duration = "2 часа",
            distanceKm = 3.8,
            rating = 4.6,
            reviewsCount = 21,
            visitedDate = null,
            interest = "Парки",
            description = "Тенистые аллеи, старинные сады и площади в самом центре города. Хороший маршрут для спокойной прогулки.",
            imageRes = R.drawable.walk_parks,
            points = listOf(
                RoutePoint(1, "Летний сад", "Свободный вход", 4.8),
                RoutePoint(2, "Михайловский сад", "Свободный вход", 4.7),
                RoutePoint(3, "Марсово поле", "Свободный вход", 4.5),
            ),
        ),
        Walk(
            id = "roofs",
            title = "Крыши и панорамы",
            duration = "1,5 часа",
            distanceKm = 2.4,
            rating = 4.5,
            reviewsCount = 12,
            visitedDate = null,
            interest = "Крыши",
            description = "Видовые места над городом: колоннады и площадки, откуда виден весь центр.",
            imageRes = R.drawable.walk_roofs,
            points = listOf(
                RoutePoint(1, "Колоннада Исаакиевского собора", "Платный вход", 4.8),
                RoutePoint(2, "Крыша на Думской", "Ограниченный доступ", 4.4),
                RoutePoint(3, "Смотровая на Итальянской", "Свободный вход", 4.6),
            ),
        ),
        Walk(
            id = "photo",
            title = "Фотопрогулка по каналам",
            duration = "1,5 часа",
            distanceKm = 3.0,
            rating = 4.7,
            reviewsCount = 15,
            visitedDate = null,
            interest = "Места для фото",
            description = "Мосты, набережные и атмосферные уголки, где получаются лучшие кадры.",
            imageRes = R.drawable.walk_photo,
            points = listOf(
                RoutePoint(1, "Львиный мостик", "Свободный вход", 4.8),
                RoutePoint(2, "Банковский мостик", "Свободный вход", 4.7),
                RoutePoint(3, "Набережная канала Грибоедова", "Свободный вход", 4.6),
                RoutePoint(4, "Спас на Крови", "Осмотр снаружи", 4.9),
            ),
        ),
    )
}

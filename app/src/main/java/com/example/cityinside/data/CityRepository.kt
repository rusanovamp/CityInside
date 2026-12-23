package com.example.cityinside.data

import android.content.Context
import com.example.cityinside.data.model.Place
import com.example.cityinside.data.model.Walk
import com.example.cityinside.data.model.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class CityRepository private constructor(context: Context) {

    private val reader = JsonReader(context)
    private val mutex = Mutex()

    private var data: CityData? = null

    private data class CityData(
        var walks: List<Walk>,
        val places: List<Place>,
        var user: User,
        val ratings: MutableMap<Int, Int> = mutableMapOf()
    )

    private suspend fun <T> withData(
        action: (CityData) -> T
    ): T {
        delay(2000)

        return mutex.withLock {
            val current = data ?: CityData(
                walks = reader.readWalks(),
                places = reader.readPlaces(),
                user = reader.readUser()
            ).also { data = it }

            action(current)
        }
    }

    suspend fun getWalks(): List<Walk> = withData {
        it.walks
    }

    suspend fun getWalk(id: Int): Walk? = withData {
        it.walks.find { walk -> walk.id == id }
    }

    suspend fun getPlaces(): List<Place> = withData {
        it.places
    }

    suspend fun getPlace(id: Int): Place? = withData {
        it.places.find { place -> place.id == id }
    }

    suspend fun getWalkPlaces(walkId: Int): List<Place> = withData { current ->
        val walk = current.walks.find { it.id == walkId }

        walk?.placeIds?.mapNotNull { id ->
            current.places.find { it.id == id }
        } ?: emptyList()
    }

    suspend fun getUser(): User = withData {
        it.user
    }

    suspend fun getHistory(): List<Walk> = withData { current ->
        current.user.completedWalkIds.mapNotNull { id ->
            current.walks.find { it.id == id }
        }
    }

    suspend fun getMyPlaces(): List<Place> = withData { current ->
        current.user.myPlaceIds.mapNotNull { id ->
            current.places.find { it.id == id }
        }
    }

    suspend fun createWalk(walk: Walk): Walk = withData { current ->
        val newId = (current.walks.maxOfOrNull { it.id } ?: 0) + 1
        val newWalk = walk.copy(id = newId)

        current.walks = current.walks + newWalk
        newWalk
    }

    suspend fun ratePlace(placeId: Int, rating: Int) = withData {
        require(rating in 1..5)
        it.ratings[placeId] = rating
    }

    suspend fun getRating(placeId: Int): Int? = withData {
        it.ratings[placeId]
    }

    suspend fun completeWalk(walkId: Int): User = withData { current ->
        current.user = current.user.copy(
            completedWalkIds =
                (current.user.completedWalkIds + walkId).distinct()
        )

        current.user
    }

    suspend fun toggleFavorite(walkId: Int): User = withData { current ->
        val favorites = current.user.favoriteWalkIds

        val updated = if (walkId in favorites) {
            favorites - walkId
        } else {
            favorites + walkId
        }

        current.user = current.user.copy(
            favoriteWalkIds = updated
        )

        current.user
    }

    companion object {

        @Volatile
        private var instance: CityRepository? = null

        fun get(context: Context): CityRepository =
            instance ?: synchronized(this) {
                instance ?: CityRepository(
                    context.applicationContext
                ).also { instance = it }
            }
    }
}
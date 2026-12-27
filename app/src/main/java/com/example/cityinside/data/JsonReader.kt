package com.example.cityinside.data

import android.content.Context
import com.example.cityinside.data.model.Place
import com.example.cityinside.data.model.Walk
import com.example.cityinside.data.model.User
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class JsonReader(context: Context) {

    private val context = context.applicationContext
    private val gson = Gson()

    private suspend fun <T> readJson(
        fileName: String,
        type: Class<T>
    ): T = withContext(Dispatchers.IO) {
        context.assets.open(fileName).bufferedReader().use { reader ->
            requireNotNull(gson.fromJson(reader, type))
        }
    }

    suspend fun readPlaces(): List<Place> {
        return readJson("places.json", Array<Place>::class.java).toList()
    }

    suspend fun readWalks(): List<Walk> {
        return readJson("walks.json", Array<Walk>::class.java).toList()
    }

    suspend fun readUser(): User {
        return readJson("user.json", User::class.java)
    }
}
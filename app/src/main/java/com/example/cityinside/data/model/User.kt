package com.example.cityinside.data.model
data class User(
    val id: Int,
    val name: String,
    val avatar: String,
    val favoriteWalkIds: List<Int>,
    val completedWalkIds: List<Int>,
    val myPlaceIds: List<Int>
)
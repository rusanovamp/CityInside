package com.example.cityinside.data.model
data class Walk(
    val id: Int,
    val title: String,
    val description: String,
    val image: String,
    val mapImage: String,
    val duration: Int,
    val distance: Double,
    val categories: List<String>,
    val placeIds: List<Int>
)
package com.example.cityinside.navigation

object Routes {

    const val HOME = "home"
    const val PROFILE = "profile"
    const val HISTORY = "history"
    const val MY_PLACES = "my_places"
    const val CREATE_ROUTE = "create_route"

    const val WALK_DETAIL = "walk_detail/{walkId}"
    const val NAVIGATION = "navigation/{walkId}/{pointIndex}"
    const val PLACE = "place/{walkId}/{pointIndex}"

    fun walkDetail(walkId: Int): String {
        return "walk_detail/$walkId"
    }

    fun navigation(walkId: Int, pointIndex: Int): String {
        return "navigation/$walkId/$pointIndex"
    }

    fun place(walkId: Int, pointIndex: Int): String {
        return "place/$walkId/$pointIndex"
    }
}
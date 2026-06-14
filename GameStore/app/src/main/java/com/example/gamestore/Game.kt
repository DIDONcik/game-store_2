package com.example.gamestore

data class Game(
    val id: Int = 0,
    val name: String,
    val genre: String,
    val price: Int,
    val description: String = "",
    val rating: Double = 4.0,
    var iconResId: Int = R.drawable.game_placeholder  // Изменено с val на var
)
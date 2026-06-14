package com.example.gamestore

data class Review(
    val author: String,
    val date: String,
    val rating: Float,
    val text: String,
    val likes: Int = 0
)
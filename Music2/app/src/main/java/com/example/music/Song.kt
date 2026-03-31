package com.example.music.models

data class Song(
    val id: Int,
    val title: String,
    val artist: String,
    val url: String,
    val image: String,
    var isFavorite: Int,
    val genre: String = "",
    val lyrics: String = "" // Trường lưu tên file lyric tự động
)
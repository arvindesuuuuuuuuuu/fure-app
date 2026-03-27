package com.example.fure.model

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Long,
    val dateAdded: Long = 0L,
    val contentUri: String,
    val albumArtUri: String? = null,
    val trackNumber: Int = 0,
    val mimeType: String? = null
)

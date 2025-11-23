package com.example.onlinemusem.domain.model

data class Artwork(
    val id: Int,
    val title: String,
    val artist: String?,
    val department: String,
    val date: String,
    val medium: String?,
    val isHighlight: Boolean,
    val imageUrl: String?,
    val objectUrl: String?,
    val isPublicDomain: Boolean,
    val isOnView: Boolean = false
)
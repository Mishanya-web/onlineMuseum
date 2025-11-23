package com.example.onlinemusem.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "artworks")
data class ArtworkEntity(
    @PrimaryKey val objectID: Int,
    val title: String,
    val artistDisplayName: String?,
    val department: String,
    val objectDate: String,
    val medium: String?,
    val isHighlight: Boolean,
    val primaryImage: String?,
    val objectURL: String?,
    val isPublicDomain: Boolean,
    val isOnView: Boolean = false
)
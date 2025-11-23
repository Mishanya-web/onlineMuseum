package com.example.onlinemusem.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ArtworkDto(
    @SerializedName("objectID")
    val objectID: Int,
    val title: String,
    @SerializedName("artistDisplayName")
    val artistDisplayName: String? = null,
    val department: String,
    @SerializedName("objectDate")
    val objectDate: String,
    val medium: String? = null,
    @SerializedName("isHighlight")
    val isHighlight: Boolean,
    @SerializedName("primaryImage")
    val primaryImage: String? = null,
    @SerializedName("objectURL")
    val objectURL: String? = null,
    @SerializedName("isPublicDomain")
    val isPublicDomain: Boolean,
    @SerializedName("isOnView")
    val isOnView: Boolean = false
)
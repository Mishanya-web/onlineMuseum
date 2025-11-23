package com.example.onlinemusem.data.remote.api

import com.example.onlinemusem.data.remote.dto.ArtworkDto
import com.example.onlinemusem.data.remote.dto.ObjectsResponseDto
import com.example.onlinemusem.data.remote.dto.SearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MetApi {
    @GET("/public/collection/v1/objects")
    suspend fun getAllObjects(): ObjectsResponseDto

    @GET("/public/collection/v1/search")
    suspend fun searchArtworks(
        @Query("q") searchQuery: String? = null,
        @Query("hasImages") hasImages: Boolean? = null,
        @Query("isOnView") isOnView: Boolean? = null
    ): SearchResponseDto

    @GET("/public/collection/v1/objects/{objectId}")
    suspend fun getArtworkDetails(@Path("objectId") objectId: Int): ArtworkDto
}
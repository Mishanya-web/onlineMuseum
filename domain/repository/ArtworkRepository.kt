package com.example.onlinemusem.domain.repository

import com.example.onlinemusem.domain.model.Artwork
import kotlinx.coroutines.flow.Flow

interface ArtworkRepository {
    // Основные методы
    suspend fun getArtworkIds(): List<Int>
    suspend fun getArtworksDetails(ids: List<Int>): List<Artwork>
    suspend fun getArtworkDetails(id: Int): Artwork?

    // Поиск и фильтры
    suspend fun searchArtworks(query: String): List<Artwork>
    suspend fun getArtworksWithFilter(hasImages: Boolean?, isOnView: Boolean?): List<Artwork>

    suspend fun getArtworkIdsWithFilter(hasImages: Boolean?, isOnView: Boolean?): List<Int>

    // Избранное
    suspend fun toggleFavorite(artworkId: Int)
    fun getFavorites(): Flow<List<Artwork>>
    suspend fun isFavorite(artworkId: Int): Boolean

    // Кэш
    suspend fun clearCache()
}
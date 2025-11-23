package com.example.onlinemusem.domain.usecase

import com.example.onlinemusem.domain.model.Artwork
import com.example.onlinemusem.domain.repository.ArtworkRepository
import javax.inject.Inject

class GetArtworksUseCase @Inject constructor(
    private val repository: ArtworkRepository
) {
    // Для ленты: получаем ID всех artworks
    suspend fun getArtworkIds(): List<Int> {
        return repository.getArtworkIds()
    }

    // Для фильтров: получаем ID с фильтрами
    suspend fun getArtworkIdsWithFilter(hasImages: Boolean?, isOnView: Boolean?): List<Int> {
        return repository.getArtworkIdsWithFilter(hasImages, isOnView)
    }

    // Для пагинации: грузим детали для конкретных ID
    suspend fun getArtworksDetails(ids: List<Int>): List<Artwork> {
        return repository.getArtworksDetails(ids)
    }

    // Поиск (без пагинации)
    suspend fun searchArtworks(query: String): List<Artwork> {
        return repository.searchArtworks(query)
    }

    // Фильтры (без пагинации - старая версия)
    suspend fun getArtworksWithFilter(hasImages: Boolean?, isOnView: Boolean?): List<Artwork> {
        return repository.getArtworksWithFilter(hasImages, isOnView)
    }
}
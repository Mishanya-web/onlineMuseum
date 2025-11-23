package com.example.onlinemusem.domain.usecase

import com.example.onlinemusem.domain.model.Artwork
import com.example.onlinemusem.domain.repository.ArtworkRepository
import javax.inject.Inject

class GetArtworksUseCase @Inject constructor(
    private val repository: ArtworkRepository
) {
    suspend fun getArtworkIds(): List<Int> {
        return repository.getArtworkIds()
    }

    suspend fun getArtworkIdsWithFilter(hasImages: Boolean?, isOnView: Boolean?): List<Int> {
        return repository.getArtworkIdsWithFilter(hasImages, isOnView)
    }

    suspend fun getArtworksDetails(ids: List<Int>): List<Artwork> {
        return repository.getArtworksDetails(ids)
    }

    suspend fun searchArtworks(query: String): List<Artwork> {
        return repository.searchArtworks(query)
    }

    suspend fun getArtworksWithFilter(hasImages: Boolean?, isOnView: Boolean?): List<Artwork> {
        return repository.getArtworksWithFilter(hasImages, isOnView)
    }

    suspend fun clearCache() {
        repository.clearCache()
    }
}
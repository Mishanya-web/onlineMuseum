package com.example.onlinemusem.domain.usecase

import com.example.onlinemusem.domain.repository.ArtworkRepository
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: ArtworkRepository
) {
    suspend operator fun invoke(artworkId: Int) {
        repository.toggleFavorite(artworkId)
    }
}
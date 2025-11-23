package com.example.onlinemusem.domain.usecase

import com.example.onlinemusem.domain.model.Artwork
import com.example.onlinemusem.domain.repository.ArtworkRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavoritesUseCase @Inject constructor(
    private val repository: ArtworkRepository
) {
    operator fun invoke(): Flow<List<Artwork>> {
        return repository.getFavorites()
    }
}
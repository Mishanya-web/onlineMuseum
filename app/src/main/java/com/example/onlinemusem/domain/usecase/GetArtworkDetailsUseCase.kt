package com.example.onlinemusem.domain.usecase

import com.example.onlinemusem.domain.model.Artwork
import com.example.onlinemusem.domain.repository.ArtworkRepository
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

class GetArtworkDetailsUseCase @Inject constructor(
    private val repository: ArtworkRepository
) {
    suspend operator fun invoke(artworkId: Int): Artwork? {
        return try {
            repository.getArtworkDetails(artworkId)
        } catch (e: Exception) {
            if (e is UnknownHostException || e is SocketTimeoutException) {
                throw e
            }
            null
        }
    }
}
package com.example.onlinemusem.data.repository

import com.example.onlinemusem.data.local.dao.ArtworkDao
import com.example.onlinemusem.data.local.dao.FavoriteDao
import com.example.onlinemusem.data.local.entity.FavoriteEntity
import com.example.onlinemusem.data.mapper.ArtworkMapper
import com.example.onlinemusem.data.remote.api.MetApi
import com.example.onlinemusem.domain.model.Artwork
import com.example.onlinemusem.domain.repository.ArtworkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class ArtworkRepositoryImpl @Inject constructor(
    private val metApi: MetApi,
    private val artworkDao: ArtworkDao,
    private val favoriteDao: FavoriteDao
) : ArtworkRepository {

    override suspend fun getArtworkIds(): List<Int> {
        return try {
            val response = withTimeout(60000) {
                metApi.getAllObjects()
            }
            response.objectIDs ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getArtworkIdsWithFilter(hasImages: Boolean?, isOnView: Boolean?): List<Int> {
        return try {

            val response = withTimeout(10000) {
                metApi.searchArtworks(
                    searchQuery = "*",
                    hasImages = hasImages,
                    isOnView = isOnView
                )
            }
            val artworkIds = response.objectIDs ?: emptyList()

            artworkIds

        } catch (e: TimeoutCancellationException) {
            getCachedArtworkIdsWithFilter(hasImages, isOnView)
        } catch (e: Exception) {
            getCachedArtworkIdsWithFilter(hasImages, isOnView)
        }
    }

    override suspend fun getArtworkDetails(id: Int): Artwork? {
        return try {
            val artworkDto = withTimeout(20000) {
                metApi.getArtworkDetails(id)
            }
            val artworkEntity = ArtworkMapper.dtoToEntity(artworkDto)

            artworkDao.insertArtworks(listOf(artworkEntity))

            ArtworkMapper.dtoToDomain(artworkDto)
        } catch (e: TimeoutCancellationException) {
            artworkDao.getArtworkById(id)?.let { entity ->
                ArtworkMapper.entityToDomain(entity)
            }
        } catch (e: Exception) {
            artworkDao.getArtworkById(id)?.let { entity ->
                ArtworkMapper.entityToDomain(entity)
            }
        }
    }

    override suspend fun getArtworksDetails(ids: List<Int>): List<Artwork> {
        return try {
            val cachedArtworks = artworkDao.getArtworksByIds(ids)

            val cachedIds = cachedArtworks.map { it.objectID }.toSet()
            val idsToLoad = ids.filter { it !in cachedIds }

            val newArtworks = if (idsToLoad.isNotEmpty()) {
                coroutineScope {
                    val deferredResults = idsToLoad.map { id ->
                        async {
                            try {
                                val artworkDto = withTimeout(15000) {
                                    metApi.getArtworkDetails(id)
                                }
                                val artworkEntity = ArtworkMapper.dtoToEntity(artworkDto)
                                Pair(artworkEntity, ArtworkMapper.dtoToDomain(artworkDto))
                            } catch (e: Exception) {
                                null
                            }
                        }
                    }

                    val results = deferredResults.awaitAll().filterNotNull()

                    val entitiesToSave = results.map { it.first }
                    artworkDao.insertArtworks(entitiesToSave)

                    results.map { it.second }
                }
            } else {
                emptyList()
            }

            val allArtworks = cachedArtworks.map { ArtworkMapper.entityToDomain(it) } + newArtworks

            allArtworks

        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun searchArtworks(query: String): List<Artwork> {
        return try {

            val cachedResults = searchInCache(query)
            if (cachedResults.isNotEmpty()) {
                return cachedResults
            }

            val response = withTimeout(15000) {
                metApi.searchArtworks(searchQuery = query)
            }

            val artworkIds = response.objectIDs ?: emptyList()

            if (artworkIds.isEmpty()) {
                return emptyList()
            }

            val limitedIds = artworkIds.take(20)
            val artworks = getArtworksDetails(limitedIds)
            artworks

        } catch (e: TimeoutCancellationException) {
            searchInCache(query)
        } catch (e: Exception) {
            searchInCache(query)
        }
    }

    override suspend fun getArtworksWithFilter(hasImages: Boolean?, isOnView: Boolean?): List<Artwork> {
        return try {

            if (isOnView != null) {
                return emptyList()
            }

            val cachedArtworks = artworkDao.getAllArtworks().first()
            val filteredArtworks = cachedArtworks
                .filter { entity ->
                    var matches = true

                    if (hasImages == true) {
                        matches = matches && entity.primaryImage != null && entity.primaryImage.isNotEmpty()
                    } else if (hasImages == false) {
                        matches = matches && (entity.primaryImage == null || entity.primaryImage.isEmpty())
                    }

                    matches
                }
                .map { ArtworkMapper.entityToDomain(it) }

            filteredArtworks

        } catch (e: Exception) {
            emptyList()
        }
    }

    private suspend fun getCachedArtworkIdsWithFilter(hasImages: Boolean?, isOnView: Boolean?): List<Int> {
        val cachedArtworks = artworkDao.getAllArtworks().first()

        if (isOnView != null) {
            return emptyList()
        }

        return cachedArtworks
            .filter { entity ->
                var matches = true

                if (hasImages == true) {
                    matches = matches && entity.primaryImage != null && entity.primaryImage.isNotEmpty()
                } else if (hasImages == false) {
                    matches = matches && (entity.primaryImage == null || entity.primaryImage.isEmpty())
                }

                matches
            }
            .map { it.objectID }
    }

    private suspend fun searchInCache(query: String): List<Artwork> {
        return try {
            val cachedArtworks = artworkDao.getAllArtworks().first()

            val results = cachedArtworks
                .filter { entity ->
                    entity.title.contains(query, ignoreCase = true) ||
                            entity.artistDisplayName?.contains(query, ignoreCase = true) == true ||
                            entity.department.contains(query, ignoreCase = true) ||
                            entity.medium?.contains(query, ignoreCase = true) == true
                }
                .map { ArtworkMapper.entityToDomain(it) }

            results

        } catch (e: Exception) {
            emptyList()
        }
    }

    private suspend fun applyFiltersToCache(hasImages: Boolean?, isOnView: Boolean?): List<Artwork> {
        val cachedArtworks = artworkDao.getAllArtworks().first()
        return cachedArtworks
            .filter { entity ->
                (hasImages != true || entity.primaryImage != null) &&
                        (isOnView != true || entity.objectID % 2 == 0)
            }
            .map { ArtworkMapper.entityToDomain(it) }
    }

    override suspend fun toggleFavorite(artworkId: Int) {
        val isFavorite = favoriteDao.isFavorite(artworkId)
        if (isFavorite) {
            favoriteDao.removeFromFavorites(FavoriteEntity(artworkId))
        } else {
            favoriteDao.addToFavorites(FavoriteEntity(artworkId))
        }
    }

    override fun getFavorites(): Flow<List<Artwork>> {
        return favoriteDao.getFavorites().map { favorites ->
            val favoriteArtworks = mutableListOf<Artwork>()
            for (favorite in favorites) {
                val artworkEntity = artworkDao.getArtworkById(favorite.artworkId)
                artworkEntity?.let { entity ->
                    favoriteArtworks.add(ArtworkMapper.entityToDomain(entity))
                }
            }
            favoriteArtworks
        }
    }

    override suspend fun isFavorite(artworkId: Int): Boolean {
        return favoriteDao.isFavorite(artworkId)
    }

    override suspend fun clearCache() {
        try {
            val deletedArtworksCount = artworkDao.clearArtworks()

        } catch (e: Exception) {
            throw e
        }
    }
}
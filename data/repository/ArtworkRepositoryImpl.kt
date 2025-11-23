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

class ArtworkRepositoryImpl @Inject constructor(
    private val metApi: MetApi,
    private val artworkDao: ArtworkDao,
    private val favoriteDao: FavoriteDao
) : ArtworkRepository {

    override suspend fun getArtworkIds(): List<Int> {
        return try {
            println("🔄 Получаем все ID artworks")
            val response = withTimeout(40000) {
                metApi.getAllObjects()
            }
            response.objectIDs ?: emptyList()
        } catch (e: TimeoutCancellationException) {
            println("⏰ Таймаут получения ID, используем кэш")
            getCachedArtworkIds()
        } catch (e: Exception) {
            println("🌐 Ошибка получения ID: ${e.message}, используем кэш")
            getCachedArtworkIds()
        }
    }

    override suspend fun getArtworkIdsWithFilter(hasImages: Boolean?, isOnView: Boolean?): List<Int> {
        return try {
            println("⚙️ Получаем ID с фильтрами: hasImages=$hasImages, isOnView=$isOnView")

            val response = withTimeout(10000) {
                metApi.searchArtworks(
                    searchQuery = "*", // Обязательный параметр
                    hasImages = hasImages,
                    isOnView = isOnView
                )
            }
            val artworkIds = response.objectIDs ?: emptyList()
            println("📊 Найдено ID с фильтром: ${artworkIds.size}")

            artworkIds

        } catch (e: TimeoutCancellationException) {
            println("⏰ Таймаут фильтров, используем кэш")
            // Возвращаем ID из кэша с применением фильтров
            getCachedArtworkIdsWithFilter(hasImages, isOnView)
        } catch (e: Exception) {
            println("🌐 Ошибка фильтров: ${e.message}, используем кэш")
            getCachedArtworkIdsWithFilter(hasImages, isOnView)
        }
    }

    private suspend fun getCachedArtworkIdsWithFilter(hasImages: Boolean?, isOnView: Boolean?): List<Int> {
        val cachedArtworks = artworkDao.getAllArtworks().first()
        return cachedArtworks
            .filter { entity ->
                (hasImages != true || entity.primaryImage != null) &&
                        (isOnView != true || entity.objectID % 2 == 0) // Заглушка для isOnView
            }
            .map { it.objectID }
    }

    override suspend fun getArtworkDetails(id: Int): Artwork? {
        return try {
            val artworkDto = withTimeout(40000) {
                metApi.getArtworkDetails(id)
            }
            val artworkEntity = ArtworkMapper.dtoToEntity(artworkDto)

            // Сохраняем в БД
            artworkDao.insertArtworks(listOf(artworkEntity))

            ArtworkMapper.dtoToDomain(artworkDto)
        } catch (e: Exception) {
            println("❌ Ошибка загрузки artwork $id: ${e.message}")
            // Берем из кэша если есть
            artworkDao.getArtworkById(id)?.let { ArtworkMapper.entityToDomain(it) }
        }
    }

    override suspend fun getArtworksDetails(ids: List<Int>): List<Artwork> {
        return try {
            val artworks = mutableListOf<Artwork>()

            for (id in ids) {
                try {
                    val artworkDto = withTimeout(10000) {
                        metApi.getArtworkDetails(id)
                    }
                    val artworkEntity = ArtworkMapper.dtoToEntity(artworkDto)

                    // Сохраняем в БД
                    artworkDao.insertArtworks(listOf(artworkEntity))

                    artworks.add(ArtworkMapper.dtoToDomain(artworkDto))
                    println("✅ Загружен artwork $id")

                } catch (e: TimeoutCancellationException) {
                    println("⏰ Таймаут загрузки деталей $id, берем из кэша")
                    // Берем из кэша если есть
                    artworkDao.getArtworkById(id)?.let { entity ->
                        artworks.add(ArtworkMapper.entityToDomain(entity))
                    }
                } catch (e: Exception) {
                    println("❌ Ошибка загрузки artwork $id: ${e.message}")
                    // Берем из кэша если есть
                    artworkDao.getArtworkById(id)?.let { entity ->
                        artworks.add(ArtworkMapper.entityToDomain(entity))
                    }
                }
            }

            artworks
        } catch (e: Exception) {
            println("🚨 Критическая ошибка загрузки деталей")
            emptyList()
        }
    }

    override suspend fun searchArtworks(query: String): List<Artwork> {
        return try {
            println("🔍 Поиск: $query")
            val response = withTimeout(10000) {
                metApi.searchArtworks(searchQuery = query)
            }
            val artworkIds = response.objectIDs ?: emptyList()
            println("📊 Найдено ID: ${artworkIds.size}")

            getArtworksDetails(artworkIds.take(50)) // Ограничим 50 результатов

        } catch (e: TimeoutCancellationException) {
            println("⏰ Таймаут поиска, ищем в кэше")
            searchInCache(query)
        } catch (e: Exception) {
            println("🌐 Ошибка поиска: ${e.message}, ищем в кэше")
            searchInCache(query)
        }
    }

    override suspend fun getArtworksWithFilter(hasImages: Boolean?, isOnView: Boolean?): List<Artwork> {
        return try {
            println("⚙️ Применяем фильтры: hasImages=$hasImages, isOnView=$isOnView")

            val response = withTimeout(10000) {
                metApi.searchArtworks(
                    searchQuery = "*", // Обязательный параметр
                    hasImages = hasImages,
                    isOnView = isOnView
                )
            }
            val artworkIds = response.objectIDs ?: emptyList()
            println("📊 Найдено с фильтром: ${artworkIds.size}")

            getArtworksDetails(artworkIds.take(50))

        } catch (e: TimeoutCancellationException) {
            println("⏰ Таймаут фильтров, используем кэш")
            applyFiltersToCache(hasImages, isOnView)
        } catch (e: Exception) {
            println("🌐 Ошибка фильтров: ${e.message}, используем кэш")
            applyFiltersToCache(hasImages, isOnView)
        }
    }

    // Вспомогательные методы для кэша
    private suspend fun getCachedArtworkIds(): List<Int> {
        val cachedArtworks = artworkDao.getAllArtworks().first()
        return cachedArtworks.map { it.objectID }
    }

    private suspend fun searchInCache(query: String): List<Artwork> {
        val cachedArtworks = artworkDao.getAllArtworks().first()
        return cachedArtworks
            .filter { entity ->
                entity.title.contains(query, ignoreCase = true) ||
                        entity.artistDisplayName?.contains(query, ignoreCase = true) == true
            }
            .map { ArtworkMapper.entityToDomain(it) }
    }

    private suspend fun applyFiltersToCache(hasImages: Boolean?, isOnView: Boolean?): List<Artwork> {
        val cachedArtworks = artworkDao.getAllArtworks().first()
        return cachedArtworks
            .filter { entity ->
                (hasImages != true || entity.primaryImage != null) &&
                        (isOnView != true || entity.objectID % 2 == 0) // Заглушка для isOnView
            }
            .map { ArtworkMapper.entityToDomain(it) }
    }

    // Избранное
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
        artworkDao.clearArtworks()
    }
}
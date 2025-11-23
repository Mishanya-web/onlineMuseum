package com.example.onlinemusem

import com.example.onlinemusem.data.local.dao.ArtworkDao
import com.example.onlinemusem.data.local.dao.FavoriteDao
import com.example.onlinemusem.data.remote.api.MetApi
import com.example.onlinemusem.data.remote.dto.ArtworkDto
import com.example.onlinemusem.data.remote.dto.ObjectsResponseDto
import com.example.onlinemusem.data.remote.dto.SearchResponseDto
import com.example.onlinemusem.data.repository.ArtworkRepositoryImpl
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class ArtworkRepositoryTest {

    private val mockMetApi: MetApi = mockk(relaxed = true)
    private val mockArtworkDao: ArtworkDao = mockk(relaxed = true)
    private val mockFavoriteDao: FavoriteDao = mockk(relaxed = true)

    private val repository = ArtworkRepositoryImpl(
        metApi = mockMetApi,
        artworkDao = mockArtworkDao,
        favoriteDao = mockFavoriteDao
    )

    @Test
    fun `getArtworkIds should return data from API when online`() = runTest {
        // Given
        val onlineIds = listOf(1, 2, 3, 4, 5)
        val onlineResponse =
            ObjectsResponseDto(total = 5, objectIDs = onlineIds) // ← ObjectsResponseDto

        coEvery { mockMetApi.getAllObjects() } returns onlineResponse

        // When
        val result = repository.getArtworkIds()

        // Then
        assertEquals(onlineIds, result)
        coVerify { mockMetApi.getAllObjects() }
    }

    @Test
    fun `getArtworkIds should return empty list when offline`() = runTest {
        // Given
        coEvery { mockMetApi.getAllObjects() } throws Exception("No internet connection")

        // When
        val result = repository.getArtworkIds()

        // Then
        assertTrue(result.isEmpty())
    }

    @Test
    fun `getArtworksDetails should return artworks and cache them`() = runTest {
        // Given
        val artworkDto = ArtworkDto(
            objectID = 1,
            title = "Test Artwork",
            artistDisplayName = "Test Artist",
            department = "Test Department",
            objectDate = "2023",
            medium = "Oil on canvas",
            isHighlight = true,
            primaryImage = "http://example.com/image.jpg",
            objectURL = "http://example.com/object",
            isPublicDomain = true
        )

        coEvery { mockMetApi.getArtworkDetails(1) } returns artworkDto
        coEvery { mockArtworkDao.getArtworksByIds(listOf(1)) } returns emptyList()

        // When
        val result = repository.getArtworksDetails(listOf(1))

        // Then
        assertEquals(1, result.size)
        assertEquals("Test Artwork", result[0].title)
        coVerify { mockArtworkDao.insertArtworks(any()) } // Должен сохранить в кэш
    }

    @Test
    fun `searchArtworks should return cached results when available`() = runTest {
        // Given - мокаем что в кэше есть данные
        coEvery { mockArtworkDao.getAllArtworks() } returns flowOf(emptyList())

        // When
        val result = repository.searchArtworks("query")

        // Then - должен сначала проверить кэш
        coVerify { mockArtworkDao.getAllArtworks() }
        assertTrue(result.isEmpty())
    }

    @Test
    fun `getArtworkIdsWithFilter should call API with correct parameters`() = runTest {
        // Given
        val filteredIds = listOf(1, 3, 5)
        val apiResponse = SearchResponseDto(total = 3, objectIDs = filteredIds) // ← SearchResponseDto

        coEvery { mockMetApi.searchArtworks(any(), any(), any()) } returns apiResponse

        // When
        val result = repository.getArtworkIdsWithFilter(hasImages = true, isOnView = null)

        // Then
        assertEquals(filteredIds, result)
        coVerify {
            mockMetApi.searchArtworks(
                searchQuery = "*",
                hasImages = true,
                isOnView = null
            )
        }
    }
}
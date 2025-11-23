package com.example.onlinemusem

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.onlinemusem.domain.model.Artwork
import com.example.onlinemusem.domain.usecase.GetArtworksUseCase
import com.example.onlinemusem.presentation.screen.feed.FeedViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: FeedViewModel
    private lateinit var mockUseCase: GetArtworksUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockUseCase = mockk(relaxed = true) // relaxed = true для избежания MissingMockKException
        // Мокаем базовые вызовы
        coEvery { mockUseCase.getArtworkIds() } returns emptyList()
        coEvery { mockUseCase.getArtworksDetails(any()) } returns emptyList()
        coEvery { mockUseCase.searchArtworks(any()) } returns emptyList()
        coEvery { mockUseCase.getArtworkIdsWithFilter(any(), any()) } returns emptyList()

        viewModel = FeedViewModel(mockUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadFirstPage should call getArtworkIds`() = runTest {
        // Given
        val mockIds = listOf(1, 2, 3)
        coEvery { mockUseCase.getArtworkIds() } returns mockIds

        // When
        viewModel.loadFirstPage()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockUseCase.getArtworkIds() }
    }

    @Test
    fun `applyFilters should call getArtworkIdsWithFilter`() = runTest {
        // Given
        val mockFilteredIds = listOf(1, 2, 3)
        coEvery { mockUseCase.getArtworkIdsWithFilter(hasImages = true, isOnView = null) } returns mockFilteredIds

        // When
        viewModel.applyFilters(hasImages = true, isOnView = null)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockUseCase.getArtworkIdsWithFilter(hasImages = true, isOnView = null) }
    }

    @Test
    fun `searchArtworks should call searchArtworks usecase`() = runTest {
        // Given
        val searchResults = listOf(
            Artwork(
                id = 1,
                title = "Sunflowers",
                artist = "Van Gogh",
                department = "Paintings",
                date = "1888",
                medium = "Oil",
                isHighlight = true,
                imageUrl = null,
                objectUrl = null,
                isPublicDomain = true
            )
        )
        coEvery { mockUseCase.searchArtworks("sunflowers") } returns searchResults

        // When
        viewModel.searchArtworks("sunflowers")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockUseCase.searchArtworks("sunflowers") }
        assertEquals(1, viewModel.artworks.value.size)
        assertEquals("Sunflowers", viewModel.artworks.value[0].title)
    }

    @Test
    fun `clearSearchAndFilters should reset state`() = runTest {
        // Given
        val mockIds = listOf(1, 2, 3)
        coEvery { mockUseCase.getArtworkIds() } returns mockIds

        // When - сначала поиск, потом очистка
        viewModel.searchArtworks("test")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.clearSearchAndFilters()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then - должен вызвать загрузку обычной ленты
        coVerify { mockUseCase.getArtworkIds() }
    }
}
package com.example.onlinemusem.presentation.screen.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onlinemusem.domain.model.Artwork
import com.example.onlinemusem.domain.usecase.GetArtworksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val getArtworksUseCase: GetArtworksUseCase
) : ViewModel() {

    private val _artworks = MutableStateFlow<List<Artwork>>(emptyList())
    val artworks: StateFlow<List<Artwork>> = _artworks.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _canLoadMore = MutableStateFlow(true)
    val canLoadMore: StateFlow<Boolean> = _canLoadMore.asStateFlow()

    private var allArtworkIds = emptyList<Int>()
    private var currentPage = 0
    private val pageSize = 20

    private var currentHasImages: Boolean? = null
    private var currentIsOnView: Boolean? = null
    private var currentQuery: String? = null

    private var isOperationInProgress = false

    init {
        loadFirstPage()
    }

    fun loadFirstPage() {
        if (isOperationInProgress) {
            return
        }

        currentPage = 0
        _artworks.value = emptyList()
        loadArtworkIds()
    }

    private fun loadArtworkIds() {
        if (isOperationInProgress) {
            return
        }

        isOperationInProgress = true
        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            try {

                if (currentQuery != null) {
                    val searchResults = getArtworksUseCase.searchArtworks(currentQuery!!)
                    _artworks.value = searchResults
                    _canLoadMore.value = false

                }else if (currentHasImages != null || currentIsOnView != null) {
                    try {
                        val filteredIds = getArtworksUseCase.getArtworkIdsWithFilter(
                            hasImages = currentHasImages,
                            isOnView = currentIsOnView
                        )
                        allArtworkIds = filteredIds

                        if (allArtworkIds.isNotEmpty()) {
                            isOperationInProgress = false
                            loadNextPage()
                        } else {
                            loadFromCacheWithFilters()
                        }
                    } catch (e: Exception) {
                        loadFromCacheWithFilters()
                    }
                } else {
                    try {
                        allArtworkIds = getArtworksUseCase.getArtworkIds()

                        if (allArtworkIds.isNotEmpty()) {
                            isOperationInProgress = false
                            loadNextPage()
                        } else {
                            _error.value = "Не удалось загрузить artworks"
                            loadFromCache()
                        }
                    } catch (e: Exception) {
                        loadFromCache()
                    }
                }

            } catch (e: Exception) {
                _error.value = "Ошибка загрузки: ${e.message}"
                loadFromCache()
            } finally {
                _isLoading.value = false
                isOperationInProgress = false
            }
        }
    }

    fun loadNextPage() {
        if (!_canLoadMore.value) {
            return
        }

        if (allArtworkIds.isEmpty()) {
            return
        }

        if (isOperationInProgress) {
            return
        }

        isOperationInProgress = true
        _isLoading.value = true

        viewModelScope.launch {

            try {
                val startIndex = currentPage * pageSize
                val endIndex = minOf(startIndex + pageSize, allArtworkIds.size)

                if (startIndex >= allArtworkIds.size) {
                    _canLoadMore.value = false
                    return@launch
                }

                val pageIds = allArtworkIds.subList(startIndex, endIndex)

                val newArtworks = getArtworksUseCase.getArtworksDetails(pageIds)

                _artworks.value = _artworks.value + newArtworks
                currentPage++

                val hasMoreData = (currentPage * pageSize) < allArtworkIds.size
                _canLoadMore.value = hasMoreData

            } catch (e: Exception) {
                _error.value = "Ошибка пагинации: ${e.message}"
            } finally {
                _isLoading.value = false
                isOperationInProgress = false
            }
        }
    }

    fun clearSearchAndFilters() {
        currentQuery = null
        currentHasImages = null
        currentIsOnView = null
        _canLoadMore.value = true
        loadFirstPage()
    }

    fun searchArtworks(query: String) {
        val trimmedQuery = query.trim()

        if (trimmedQuery.isEmpty()) {
            clearSearchAndFilters()
            return
        }

        currentQuery = trimmedQuery
        currentHasImages = null
        currentIsOnView = null
        _canLoadMore.value = false

        loadFirstPage()
    }

    fun applyFilters(hasImages: Boolean?, isOnView: Boolean?) {
        currentQuery = null
        currentHasImages = hasImages
        currentIsOnView = isOnView
        _canLoadMore.value = true
        loadFirstPage()
    }

    private suspend fun loadFromCache() {
        try {
            val cachedArtworks = getArtworksUseCase.getArtworksWithFilter(null, null)
            if (cachedArtworks.isNotEmpty()) {
                _artworks.value = cachedArtworks
                _canLoadMore.value = false
                _error.value = "Используем кэшированные данные (нет интернета)"
            } else {
                _error.value = "Нет интернета и кэш пуст"
            }
        } catch (e: Exception) {
            _error.value = "Ошибка загрузки кэша: ${e.message}"
        }
    }

    private suspend fun loadFromCacheWithFilters() {
        try {
            if (currentIsOnView != null) {
                _error.value = "Фильтр 'Экспонируемые сейчас' не работает в офлайн режиме"
                _artworks.value = emptyList()
                return
            }

            val cachedArtworks = getArtworksUseCase.getArtworksWithFilter(currentHasImages, currentIsOnView)
            if (cachedArtworks.isNotEmpty()) {
                _artworks.value = cachedArtworks
                _canLoadMore.value = false
                _error.value = "Используем кэшированные данные"
            } else {
                _error.value = "С выбранными фильтрами ничего не найдено"
            }
        } catch (e: Exception) {
            _error.value = "Ошибка загрузки кэша: ${e.message}"
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null

                getArtworksUseCase.clearCache()

                _error.value = "Кэш успешно очищен"

                loadFirstPage()

            } catch (e: Exception) {
                _error.value = "Ошибка очистки кэша: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refresh() {
        loadFirstPage()
    }

    fun isSearchActive(): Boolean = currentQuery != null
}
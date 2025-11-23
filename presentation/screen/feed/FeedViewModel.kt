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

    // Для пагинации
    private var allArtworkIds = emptyList<Int>()
    private var currentPage = 0
    private val pageSize = 20

    // Фильтры
    private var currentHasImages: Boolean? = null
    private var currentIsOnView: Boolean? = null
    private var currentQuery: String? = null

    init {
        loadFirstPage()
    }

    fun loadFirstPage() {
        currentPage = 0
        _artworks.value = emptyList()
        loadArtworkIds()
    }

    private fun loadArtworkIds() {
        if (_isLoading.value) return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                if (currentQuery != null) {
                    // Поиск - без пагинации (показываем все результаты)
                    val searchResults = getArtworksUseCase.searchArtworks(currentQuery!!)
                    _artworks.value = searchResults
                    _canLoadMore.value = false

                } else if (currentHasImages != null || currentIsOnView != null) {
                    // Фильтры - С пагинацией!
                    val filteredIds = getArtworksUseCase.getArtworkIdsWithFilter(
                        hasImages = currentHasImages,
                        isOnView = currentIsOnView
                    )
                    allArtworkIds = filteredIds
                    println("📊 Найдено с фильтром ID: ${allArtworkIds.size}")

                    // ВОТ ОШИБКА - не вызываем loadNextPage()!
                    if (allArtworkIds.isNotEmpty()) {
                        loadNextPage() // ДОБАВИЛИ ЭТУ СТРОКУ!
                    } else {
                        _error.value = "С выбранными фильтрами ничего не найдено"
                    }

                } else {
                    // Обычная лента - с пагинацией
                    allArtworkIds = getArtworksUseCase.getArtworkIds()
                    println("📊 Получено ID: ${allArtworkIds.size}")

                    if (allArtworkIds.isNotEmpty()) {
                        loadNextPage()
                    } else {
                        _error.value = "Не удалось загрузить artworks"
                    }
                }

            } catch (e: Exception) {
                _error.value = "Ошибка загрузки: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadNextPage() {
        if (_isLoading.value || !_canLoadMore.value) {
            println("⏸️ Пропускаем загрузку: isLoading=${_isLoading.value}, canLoadMore=${_canLoadMore.value}")
            return
        }

        viewModelScope.launch {
            _isLoading.value = true

            try {
                val startIndex = currentPage * pageSize
                val endIndex = minOf(startIndex + pageSize, allArtworkIds.size)

                println("🔍 Проверяем диапазон: start=$startIndex, end=$endIndex, total=${allArtworkIds.size}")

                if (startIndex >= allArtworkIds.size) {
                    println("⏹️ Достигнут конец списка")
                    _canLoadMore.value = false
                    return@launch
                }

                val pageIds = allArtworkIds.subList(startIndex, endIndex)
                println("📄 Страница $currentPage: загружаем ID $startIndex-$endIndex")

                val newArtworks = getArtworksUseCase.getArtworksDetails(pageIds)
                _artworks.value = _artworks.value + newArtworks
                currentPage++

                _canLoadMore.value = (currentPage * pageSize) < allArtworkIds.size
                println("✅ Загружено: ${newArtworks.size}, всего: ${_artworks.value.size}, canLoadMore=${_canLoadMore.value}")

            } catch (e: Exception) {
                _error.value = "Ошибка пагинации: ${e.message}"
                println("❌ Ошибка в loadNextPage: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun searchArtworks(query: String) {
        currentQuery = query.ifEmpty { null }
        currentHasImages = null
        currentIsOnView = null
        _canLoadMore.value = false // Поиск без пагинации
        loadFirstPage()
    }

    fun applyFilters(hasImages: Boolean?, isOnView: Boolean?) {
        currentHasImages = hasImages
        currentIsOnView = isOnView
        currentQuery = null
        _canLoadMore.value = true // Фильтры с пагинацией
        loadFirstPage()
    }

    fun refresh() {
        loadFirstPage()
    }
}
package com.example.onlinemusem.presentation.screen.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onlinemusem.domain.model.Artwork
import com.example.onlinemusem.domain.usecase.GetArtworkDetailsUseCase
import com.example.onlinemusem.domain.usecase.ToggleFavoriteUseCase
import com.example.onlinemusem.domain.repository.ArtworkRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val getArtworkDetailsUseCase: GetArtworkDetailsUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val artworkRepository: ArtworkRepository
) : ViewModel() {

    private val _artwork = MutableStateFlow<Artwork?>(null)
    val artwork: StateFlow<Artwork?> = _artwork.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    fun loadArtworkDetails(artworkId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val artwork = getArtworkDetailsUseCase(artworkId)
                _artwork.value = artwork

                if (artwork != null) {
                    _isFavorite.value = artworkRepository.isFavorite(artworkId)
                }
            } catch (e: Exception) {
                _error.value = "Ошибка загрузки: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val currentArtwork = _artwork.value
            if (currentArtwork != null) {
                toggleFavoriteUseCase(currentArtwork.id)
                _isFavorite.value = !_isFavorite.value
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
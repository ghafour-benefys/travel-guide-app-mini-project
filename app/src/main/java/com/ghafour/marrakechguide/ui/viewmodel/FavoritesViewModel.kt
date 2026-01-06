package com.ghafour.marrakechguide.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ghafour.marrakechguide.data.model.Place
import com.ghafour.marrakechguide.data.repository.FavoriteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val favorites: List<Place> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class FavoritesViewModel(
    private val favoriteRepository: FavoriteRepository,
    private val userId: String?
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        loadFavorites()
    }

    private fun loadFavorites() {
        if (userId == null) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                favoriteRepository.getFavoritePlaces(userId).collect { places ->
                    _uiState.value = _uiState.value.copy(
                        favorites = places,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message
                )
            }
        }
    }

    fun removeFavorite(placeId: String) {
        if (userId == null) return

        viewModelScope.launch {
            favoriteRepository.removeFavorite(userId, placeId)
        }
    }
}


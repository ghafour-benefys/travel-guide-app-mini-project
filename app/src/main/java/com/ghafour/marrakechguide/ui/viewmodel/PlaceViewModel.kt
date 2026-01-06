package com.ghafour.marrakechguide.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ghafour.marrakechguide.data.model.Place
import com.ghafour.marrakechguide.data.model.Review
import com.ghafour.marrakechguide.data.repository.FavoriteRepository
import com.ghafour.marrakechguide.data.repository.PlaceRepository
import com.ghafour.marrakechguide.data.repository.ReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlaceUiState(
    val place: Place? = null,
    val reviews: List<Review> = emptyList(),
    val isFavorite: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class PlaceViewModel(
    private val placeRepository: PlaceRepository,
    private val reviewRepository: ReviewRepository,
    private val favoriteRepository: FavoriteRepository,
    private val currentUserId: String?
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlaceUiState())
    val uiState: StateFlow<PlaceUiState> = _uiState.asStateFlow()

    fun loadPlace(placeId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val place = placeRepository.getPlaceById(placeId)
                _uiState.value = _uiState.value.copy(place = place)

                // Load reviews in a separate coroutine to avoid blocking
                launch {
                    reviewRepository.getReviewsByPlace(placeId).collect { reviews ->
                        _uiState.value = _uiState.value.copy(reviews = reviews)
                    }
                }

                // Check if favorite
                if (currentUserId != null) {
                    val isFav = favoriteRepository.isFavorite(currentUserId, placeId)
                    _uiState.value = _uiState.value.copy(isFavorite = isFav)
                }

                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message
                )
            }
        }
    }

    fun toggleFavorite(placeId: String) {
        if (currentUserId == null) return

        viewModelScope.launch {
            val currentState = _uiState.value.isFavorite
            val result = if (currentState) {
                favoriteRepository.removeFavorite(currentUserId, placeId)
            } else {
                favoriteRepository.addFavorite(currentUserId, placeId)
            }

            result.onSuccess {
                _uiState.value = _uiState.value.copy(isFavorite = !currentState)
            }
        }
    }

    fun addReview(placeId: String, rating: Int, text: String, userName: String) {
        if (currentUserId == null) return

        viewModelScope.launch {
            val result = reviewRepository.createReview(placeId, currentUserId, userName, rating, text)
            result.onSuccess {
                // Reload place to update rating
                loadPlace(placeId)
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    errorMessage = error.message
                )
            }
        }
    }
}


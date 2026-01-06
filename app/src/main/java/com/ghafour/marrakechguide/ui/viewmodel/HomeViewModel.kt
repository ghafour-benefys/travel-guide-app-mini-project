package com.ghafour.marrakechguide.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ghafour.marrakechguide.data.model.Category
import com.ghafour.marrakechguide.data.model.Experience
import com.ghafour.marrakechguide.data.model.Place
import com.ghafour.marrakechguide.data.model.Video
import com.ghafour.marrakechguide.data.repository.CategoryRepository
import com.ghafour.marrakechguide.data.repository.ExperienceRepository
import com.ghafour.marrakechguide.data.repository.PlaceRepository
import com.ghafour.marrakechguide.data.repository.VideoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val trendingPlaces: List<Place> = emptyList(),
    val categories: List<Category> = emptyList(),
    val placesByCategory: Map<String, List<Place>> = emptyMap(), // categoryId -> places
    val videosByCategory: Map<String, List<Video>> = emptyMap(), // categoryId -> videos
    val recommendedPlaces: List<Place> = emptyList(),
    val experiences: List<Experience> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class HomeViewModel(
    private val placeRepository: PlaceRepository,
    private val categoryRepository: CategoryRepository,
    private val experienceRepository: ExperienceRepository,
    private val videoRepository: VideoRepository,
    private val authViewModel: AuthViewModel
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                // Load categories and places by category
                launch {
                    categoryRepository.getAllCategories().collect { categories ->
                        _uiState.value = _uiState.value.copy(categories = categories)
                        
                        // Load places for each category
                        val placesMap = mutableMapOf<String, List<Place>>()
                        val videosMap = mutableMapOf<String, List<Video>>()
                        categories.forEach { category ->
                            launch {
                                placeRepository.getPlacesByCategory(category.id).collect { places ->
                                    placesMap[category.id] = places.take(5) // Limit to 5 per category
                                    _uiState.value = _uiState.value.copy(
                                        placesByCategory = placesMap.toMap()
                                    )
                                }
                            }
                            // Load videos for each category
                            launch {
                                videoRepository.getVideosByCategory(category.id).collect { videos ->
                                    videosMap[category.id] = videos.take(5) // Limit to 5 per category
                                    _uiState.value = _uiState.value.copy(
                                        videosByCategory = videosMap.toMap()
                                    )
                                }
                            }
                        }
                    }
                }

                // Load trending places
                launch {
                    placeRepository.getTrendingPlaces(10).collect { places ->
                        _uiState.value = _uiState.value.copy(trendingPlaces = places)
                    }
                }

                // Load experiences
                launch {
                    experienceRepository.getTrendingExperiences(10).collect { experiences ->
                        _uiState.value = _uiState.value.copy(experiences = experiences)
                    }
                }

                // Load recommended places based on user interests
                val user = authViewModel.uiState.value.currentUser
                if (user != null && user.interests.isNotEmpty()) {
                    launch {
                        val recommended = mutableListOf<Place>()
                        user.interests.forEach { interest ->
                            val categoryId = when (interest.lowercase()) {
                                "culture" -> "cat_culture"
                                "food" -> "cat_food"
                                "shopping" -> "cat_shopping"
                                "nature" -> "cat_nature"
                                else -> null
                            }
                            categoryId?.let {
                                placeRepository.getPlacesByCategory(it).collect { places ->
                                    recommended.addAll(places.take(3))
                                    _uiState.value = _uiState.value.copy(
                                        recommendedPlaces = recommended.distinct()
                                    )
                                }
                            }
                        }
                    }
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

    fun refresh() {
        loadData()
    }
}


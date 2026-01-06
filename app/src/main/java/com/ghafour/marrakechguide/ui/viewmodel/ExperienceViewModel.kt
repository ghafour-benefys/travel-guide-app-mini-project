package com.ghafour.marrakechguide.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ghafour.marrakechguide.data.model.Experience
import com.ghafour.marrakechguide.data.repository.ExperienceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExperienceUiState(
    val experience: Experience? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ExperienceViewModel(
    private val experienceRepository: ExperienceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExperienceUiState())
    val uiState: StateFlow<ExperienceUiState> = _uiState.asStateFlow()

    fun loadExperience(experienceId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val experience = experienceRepository.getExperienceById(experienceId)
                _uiState.value = _uiState.value.copy(
                    experience = experience,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message
                )
            }
        }
    }
}


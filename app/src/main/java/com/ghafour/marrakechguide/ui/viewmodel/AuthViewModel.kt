package com.ghafour.marrakechguide.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ghafour.marrakechguide.data.local.SessionManager
import com.ghafour.marrakechguide.data.model.User
import com.ghafour.marrakechguide.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false, // Always starts as false - requires explicit login
    val currentUser: User? = null,
    val errorMessage: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        viewModelScope.launch {
            try {
                val userId = sessionManager.getCurrentUserId()
                if (userId != null) {
                    val user = authRepository.getUserById(userId)
                    // Only set authenticated if user actually exists
                    if (user != null) {
                        _uiState.value = _uiState.value.copy(
                            isAuthenticated = true,
                            currentUser = user
                        )
                    } else {
                        // User doesn't exist, clear invalid session
                        sessionManager.clearSession()
                        _uiState.value = _uiState.value.copy(
                            isAuthenticated = false,
                            currentUser = null
                        )
                    }
                } else {
                    // No session, ensure not authenticated
                    _uiState.value = _uiState.value.copy(
                        isAuthenticated = false,
                        currentUser = null
                    )
                }
            } catch (e: Exception) {
                // If there's any error, ensure not authenticated
                _uiState.value = _uiState.value.copy(
                    isAuthenticated = false,
                    currentUser = null
                )
            }
        }
    }

    fun signUp(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
        country: String? = null,
        language: String = "en",
        interests: List<String> = emptyList()
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            // Validation
            if (name.isBlank()) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Name cannot be empty"
                )
                return@launch
            }

            if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Please enter a valid email address"
                )
                return@launch
            }

            if (password.length < 6) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Password must be at least 6 characters"
                )
                return@launch
            }

            if (password != confirmPassword) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Passwords do not match"
                )
                return@launch
            }

            val result = authRepository.signUp(name, email, password, country, language, interests)
            result.onSuccess { user ->
                sessionManager.saveSession(user.id, user.email)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isAuthenticated = true,
                    currentUser = user,
                    errorMessage = null
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = error.message ?: "Sign up failed"
                )
            }
        }
    }

    fun login(email: String, password: String) {
        android.util.Log.d("AuthViewModel", "Login called with email: $email")
        viewModelScope.launch {
            try {
                android.util.Log.d("AuthViewModel", "Setting loading state to true")
                _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

                if (email.isBlank() || password.isBlank()) {
                    android.util.Log.w("AuthViewModel", "Email or password is blank")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Please enter email and password"
                    )
                    return@launch
                }

                android.util.Log.d("AuthViewModel", "Calling authRepository.login")
                val result = authRepository.login(email.trim(), password)
                android.util.Log.d("AuthViewModel", "Login result received: ${result.isSuccess}")
                result.onSuccess { user ->
                    try {
                        sessionManager.saveSession(user.id, user.email)
                        // Update state on main thread
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            currentUser = user,
                            errorMessage = null
                        )
                        android.util.Log.d("AuthViewModel", "Login successful for user: ${user.email}")
                    } catch (e: Exception) {
                        android.util.Log.e("AuthViewModel", "Failed to save session: ${e.message}")
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Failed to save session: ${e.message}"
                        )
                    }
                }.onFailure { error ->
                    android.util.Log.e("AuthViewModel", "Login failed: ${error.message}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Login failed"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Login error: ${e.message}"
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            sessionManager.clearSession()
            _uiState.value = AuthUiState()
        }
    }

    fun resetPassword(email: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Please enter a valid email address"
                )
                return@launch
            }

            val result = authRepository.resetPassword(email)
            result.onSuccess {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Password reset email sent. Please check your inbox."
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = error.message ?: "Failed to send reset email"
                )
            }
        }
    }

    fun updateProfile(user: User) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = authRepository.updateUser(user)
            result.onSuccess {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    currentUser = user,
                    errorMessage = null
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = error.message ?: "Failed to update profile"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}


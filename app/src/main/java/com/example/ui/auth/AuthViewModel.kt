package com.example.ui.auth

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ParkBuddyRepository
import com.example.data.auth.AuthRepository
import com.example.data.auth.AuthResult
import com.example.data.auth.UserEntity
import com.example.model.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Loading : AuthState()
    object LoggedOut : AuthState()
    data class LoggedIn(
        val user: UserEntity,
        val welcomeMessage: String? = null
    ) : AuthState()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository.getInstance(application)

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        checkSavedSession()
    }

    fun checkSavedSession() {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            // Ensure demo accounts exist
            authRepository.seedDemoAccountsIfEmpty()

            // Small delay for clean splash branding experience
            delay(500)

            val savedUser = authRepository.currentUser()
            if (savedUser != null) {
                // Apply role to ParkBuddyRepository
                val userRole = try {
                    UserRole.valueOf(savedUser.role)
                } catch (e: Exception) {
                    UserRole.DRIVER
                }
                ParkBuddyRepository.setUserRole(userRole)

                val firstName = savedUser.fullName.split(" ").firstOrNull() ?: savedUser.fullName
                _authState.value = AuthState.LoggedIn(
                    user = savedUser,
                    welcomeMessage = "Welcome back, $firstName"
                )
            } else {
                _authState.value = AuthState.LoggedOut
            }
        }
    }

    fun login(
        email: String,
        password: String,
        role: UserRole,
        rememberMe: Boolean
    ) {
        _errorMessage.value = null

        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _errorMessage.value = "Please enter a valid email address"
            return
        }

        if (password.isEmpty()) {
            _errorMessage.value = "Password cannot be empty"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val result = authRepository.login(cleanEmail, password, role, rememberMe)
            _isLoading.value = false

            when (result) {
                is AuthResult.Success -> {
                    val user = result.user
                    ParkBuddyRepository.setUserRole(role)
                    val firstName = user.fullName.split(" ").firstOrNull() ?: user.fullName
                    _authState.value = AuthState.LoggedIn(
                        user = user,
                        welcomeMessage = "Welcome back, $firstName"
                    )
                }
                is AuthResult.RoleMismatch -> {
                    _errorMessage.value = "This account is registered as a ${result.actualRole}. Please select the correct role."
                }
                is AuthResult.Error -> {
                    _errorMessage.value = result.message
                }
            }
        }
    }

    fun signUp(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String,
        role: UserRole,
        agreedToTerms: Boolean
    ) {
        _errorMessage.value = null

        val cleanName = fullName.trim()
        if (cleanName.isEmpty()) {
            _errorMessage.value = "Full name is required"
            return
        }

        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _errorMessage.value = "Please enter a valid email address"
            return
        }

        val cleanPhone = phone.trim()
        if (cleanPhone.isNotEmpty()) {
            val digitsOnly = cleanPhone.filter { it.isDigit() }
            if (digitsOnly.length != 10) {
                _errorMessage.value = "Phone number must be 10 digits"
                return
            }
        }

        if (password.length < 8) {
            _errorMessage.value = "Password must be at least 8 characters long"
            return
        }

        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        if (!hasLetter || !hasDigit) {
            _errorMessage.value = "Password must contain at least one letter and one number"
            return
        }

        if (password != confirmPassword) {
            _errorMessage.value = "Passwords do not match"
            return
        }

        if (!agreedToTerms) {
            _errorMessage.value = "You must agree to the Terms & Privacy Policy"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val result = authRepository.signUp(
                fullName = cleanName,
                email = cleanEmail,
                phone = cleanPhone.ifBlank { null },
                password = password,
                role = role
            )
            _isLoading.value = false

            when (result) {
                is AuthResult.Success -> {
                    val user = result.user
                    ParkBuddyRepository.setUserRole(role)
                    _authState.value = AuthState.LoggedIn(
                        user = user,
                        welcomeMessage = "Account created successfully"
                    )
                }
                is AuthResult.Error -> {
                    _errorMessage.value = result.message
                }
                is AuthResult.RoleMismatch -> {
                    // Won't happen on signup
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _authState.value = AuthState.LoggedOut
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearWelcomeMessage() {
        val current = _authState.value
        if (current is AuthState.LoggedIn && current.welcomeMessage != null) {
            _authState.value = current.copy(welcomeMessage = null)
        }
    }
}

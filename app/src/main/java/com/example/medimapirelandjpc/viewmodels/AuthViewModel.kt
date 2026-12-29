package com.example.medimapirelandjpc.viewmodels

import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.example.medimapirelandjpc.repositories.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Manages authentication and UI state
class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    // Current authenticated user
    private val _currentUser =
        MutableStateFlow<FirebaseUser?>(
            repository.getCurrentUser()
        )

    val currentUser: StateFlow<FirebaseUser?> =
        _currentUser.asStateFlow()

    // Loading indicator
    private val _isLoading = MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()

    // Authentication messages
    private val _message = MutableStateFlow<String?>(null)

    val message: StateFlow<String?> =
        _message.asStateFlow()

    // Register a new user
    fun registerUser(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ) {
        if (_isLoading.value) return

        when {
            name.isBlank() -> {
                _message.value = "Please enter your name."
                return
            }

            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> {
                _message.value = "Please enter a valid email address."
                return
            }

            password.length < 6 -> {
                _message.value = "Password must contain at least 6 characters."
                return
            }

            password != confirmPassword -> {
                _message.value = "Passwords do not match."
                return
            }
        }

        _isLoading.value = true
        _message.value = null

        repository.registerUser(
            name,
            email,
            password
        ) { success, message ->

            _isLoading.value = false

            if (success) {
                _currentUser.value = repository.getCurrentUser()
            }

            _message.value = message
        }
    }

    // Sign in an existing user
    fun loginUser(
        email: String,
        password: String
    ) {
        if (_isLoading.value) return

        if (email.isBlank() || password.isBlank()) {
            _message.value = "Please enter your email and password."
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _message.value = "Please enter a valid email address."
            return
        }

        _isLoading.value = true
        _message.value = null

        repository.loginUser(email, password) { success, message ->

            _isLoading.value = false

            if (success) {
                _currentUser.value = repository.getCurrentUser()
            }

            _message.value = message
        }
    }

    // Sign in using Google
    fun signInWithGoogle(idToken: String) {
        if (_isLoading.value) return

        _isLoading.value = true
        _message.value = null

        repository.signInWithGoogle(idToken) { success, message ->

            _isLoading.value = false

            if (success) {
                _currentUser.value = repository.getCurrentUser()
            }

            _message.value = message
        }
    }

    // Request password reset
    fun resetPassword(email: String) {
        if (_isLoading.value) return

        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _message.value = "Enter a valid email address first."
            return
        }

        _isLoading.value = true
        _message.value = null

        repository.resetPassword(email) { success, message ->

            _isLoading.value = false

            _message.value = if (success) {
                "If an account exists, check your email for reset instructions."
            } else {
                message
            }
        }
    }

    // Sign out
    fun logout() {
        repository.logout()
        _currentUser.value = null
        _message.value = null
    }

    // Clear previous messages
    fun clearMessage() {
        _message.value = null
    }
}
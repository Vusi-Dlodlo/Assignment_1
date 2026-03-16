package com.ebook.reader.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ebook.reader.models.User
import com.ebook.reader.models.UserStats
import com.ebook.reader.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val userId = authRepository.currentUser?.uid ?: ""

    val user: StateFlow<User?> = authRepository.getUserById(userId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val userStats: StateFlow<UserStats?> = authRepository.getUserStats(userId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun updateProfile(displayName: String, bio: String, favoriteGenres: List<String>) {
        viewModelScope.launch {
            user.value?.let { currentUser ->
                val updatedUser = currentUser.copy(
                    displayName = displayName,
                    bio = bio,
                    favoriteGenres = favoriteGenres
                )
                authRepository.updateUser(updatedUser)
            }
        }
    }

    fun toggleProfileVisibility() {
        viewModelScope.launch {
            user.value?.let { currentUser ->
                val updatedUser = currentUser.copy(
                    isPublicProfile = !currentUser.isPublicProfile
                )
                authRepository.updateUser(updatedUser)
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }
}

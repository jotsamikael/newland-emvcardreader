package com.example.reademv.ui.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reademv.data.session.SessionStore
import com.example.reademv.data.manager.ConnectionStatusManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val sessionStore: SessionStore,
    private val connectionStatusManager: ConnectionStatusManager
) : ViewModel() {

    var state by mutableStateOf(UserProfileState())
        private set

    private val _logoutEvent = Channel<Unit>()
    val logoutEvent = _logoutEvent.receiveAsFlow()

    init {
        loadUserProfile()
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            state = state.copy(
                email = sessionStore.getUserEmail() ?: "",
                firstName = sessionStore.getUserFirstName() ?: "",
                lastName = sessionStore.getUserLastName() ?: "",
                phone = sessionStore.getUserPhone() ?: "",
                username = sessionStore.getUserUsername() ?: "",
                role = sessionStore.getUserRole() ?: "",
                createdAt = sessionStore.getUserCreatedAt() ?: "",
                profilePictureUrl = sessionStore.getUserProfilePicture() ?: ""
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            // Clear all stored data
            sessionStore.clearAllUserData()
            
            // Update connection status
            connectionStatusManager.handleLogout()
            
            // Send logout event to trigger navigation
            _logoutEvent.send(Unit)
        }
    }
}

data class UserProfileState(
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val username: String = "",
    val role: String = "",
    val createdAt: String = "",
    val profilePictureUrl: String = ""
)
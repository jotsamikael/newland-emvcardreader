package com.example.reademv.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reademv.data.manager.ConnectionStatusManager
import com.example.reademv.data.remote.request.LoginRequest
import com.example.reademv.data.repository.UserRepository
import com.example.reademv.data.session.SessionStore
import com.example.reademv.domain.model.ConnectionStatus
import com.example.reademv.ui.login.use_case.ValidateEmail
import com.example.reademv.ui.login.use_case.ValidatePassword
import com.example.utilities.ResourceState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginFormViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val sessionStore: SessionStore,
    private val connectionStatusManager: ConnectionStatusManager
) : ViewModel() {

    var state by mutableStateOf(LoginFormState())

    private val _eventFlow = Channel<UiEvent>()
    val eventFlow = _eventFlow.receiveAsFlow()

    sealed class ValidationEvent {
        object Success : ValidationEvent()
    }

    private val validationEventChannel = Channel<ValidationEvent>()
    val validationEvent = validationEventChannel.receiveAsFlow()

    fun onEvent(event: LoginFormEvent) {
        when (event) {
            is LoginFormEvent.emailChanged -> {
                state = state.copy(email = event.email)
            }

            is LoginFormEvent.passwordChanged -> {
                state = state.copy(password = event.password)
            }

            is LoginFormEvent.Submit -> {
                submitData()
            }

            else -> {}
        }
    }

    private fun submitData() {
        val emailResult = ValidateEmail().execute(state.email)
        val passwordResult = ValidatePassword().execute(state.password)
        val hasError = listOf(
            emailResult,
            passwordResult,
        ).any {
            !it!!.successful
        }

        if (hasError) {
            state = state.copy(
                emailError = emailResult.errorMessage,
                passwordError = passwordResult.errorMessage,
            )
        } else {
            viewModelScope.launch {
                try {
                    // Create login request
                    val loginReq = LoginRequest(
                        email = state.email.trim(),
                        password = state.password.trim(),
                    )

                    // Call login API
                    userRepository.login(loginReq).collect { resourceState ->
                        when (resourceState) {
                            is ResourceState.Loading -> {
                                // Handle loading state if needed
                            }
                            is ResourceState.Success -> {
                                // Save both tokens to DataStore
                                val accessToken = resourceState.data.accessToken
                                val refreshToken = resourceState.data.refreshToken
                                sessionStore.setToken(accessToken)
                                sessionStore.setRefreshToken(refreshToken)

                                // Save user information
                                sessionStore.setUserInfo(resourceState.data.user)

                                // Update connection status to authenticated
                                connectionStatusManager.updateStatus(ConnectionStatus.AUTHENTICATED)

                                // Send success event with navigation
                                _eventFlow.send(UiEvent.NavigateToHome)

                                // Clear form errors
                                state = state.copy(
                                    emailError = null,
                                    passwordError = null
                                )
                            }
                            is ResourceState.Error -> {
                                _eventFlow.send(UiEvent.ShowToast(resourceState.data))
                            }
                        }
                    }
                } catch (e: Exception) {
                    _eventFlow.send(UiEvent.ShowToast("Error logging in: ${e.message}"))
                }
            }
        }
    }

    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
        object NavigateToHome : UiEvent()
    }
}
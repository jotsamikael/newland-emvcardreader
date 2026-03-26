package com.example.reademv.data.manager

import com.example.reademv.data.remote.DynamicRetrofit
import com.example.reademv.data.remote.HealthApi
import com.example.reademv.data.session.SessionStore
import com.example.reademv.domain.model.ConnectionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConnectionStatusManager @Inject constructor(
    private val dynamicRetrofit: DynamicRetrofit,
    private val sessionStore: SessionStore
) {
    private val _connectionStatus = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    suspend fun checkConnectionStatus() {
        try {
            // First check if server is reachable (regardless of authentication)
            val isServerReachable = try {
                val healthApi = dynamicRetrofit.create<HealthApi>()
                val response = healthApi.checkHealth()
                response.isSuccessful
            } catch (e: Exception) {
                false // Server is not reachable
            }

            if (!isServerReachable) {
                // Server is down - show disconnected regardless of login status
                _connectionStatus.value = ConnectionStatus.DISCONNECTED
                return
            }

            // Server is reachable, now check authentication status
            val token = sessionStore.token()
            
            if (token != null) {
                // User is logged in and server is reachable
                _connectionStatus.value = ConnectionStatus.AUTHENTICATED
            } else {
                // User is not logged in but server is reachable
                _connectionStatus.value = ConnectionStatus.CONNECTED
            }
        } catch (e: Exception) {
            // No remote config or other issues
            _connectionStatus.value = ConnectionStatus.DISCONNECTED
        }
    }

    fun updateStatus(status: ConnectionStatus) {
        _connectionStatus.value = status
    }

    // Add a method to handle logout
    fun handleLogout() {
        _connectionStatus.value = ConnectionStatus.DISCONNECTED
    }
}

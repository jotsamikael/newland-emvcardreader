package com.example.reademv.utils.connectionStatus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reademv.data.manager.ConnectionStatusManager
import com.example.reademv.domain.model.ConnectionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.delay

//view model for connection status
//check if the connection status is not authenticated
//check the connection status periodically
//update the connection status
@HiltViewModel
class ConnectionStatusViewModel @Inject constructor(
    private val connectionStatusManager: ConnectionStatusManager
) : ViewModel() {

    val connectionStatus: StateFlow<ConnectionStatus> = connectionStatusManager.connectionStatus

    init {
        checkConnectionStatus()
        startPeriodicHealthCheck()
    }

    private fun startPeriodicHealthCheck() {
        viewModelScope.launch {
            while (true) {
                delay(5000) // Check every 5 seconds
                checkConnectionStatus()
            }
        }
    }

    fun checkConnectionStatus() {
        viewModelScope.launch {
            connectionStatusManager.checkConnectionStatus()
        }
    }

    fun updateStatus(status: ConnectionStatus) {
        connectionStatusManager.updateStatus(status)
    }
}

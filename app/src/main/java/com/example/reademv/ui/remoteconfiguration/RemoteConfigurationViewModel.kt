package com.example.reademv.ui.remoteconfiguration

import RemoteConfigurationFormEvent
import RemoteConfigurationFormState
import ValidateServerPort
import ValidateSecurityKey
import ValidateServerIp
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reademv.data.local.remoteConfig.RemoteConfigDao
import com.example.reademv.data.local.remoteConfig.RemoteConfigEntity
import com.example.reademv.data.repository.RemoteConfigurationRepository
import com.example.reademv.deviceService.DeviceIdProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RemoteConfigurationViewModel @Inject constructor(
    private val deviceIdProvider: DeviceIdProvider,
    private val remoteConfigurationRepo: RemoteConfigurationRepository,
    private val remoteConfigDao: RemoteConfigDao  // Add this injection
) : ViewModel() {

    private val _showSaveBtn = MutableStateFlow(false)
    val showSaveBtn = _showSaveBtn.asStateFlow()

    private val _successfulSubmit = MutableStateFlow(false)
    val successfulSubmit = _successfulSubmit.asStateFlow()

    private val _uiEvents = Channel<UiEvent>(Channel.BUFFERED)
    val uiEvents = _uiEvents.receiveAsFlow()

    var state by mutableStateOf(RemoteConfigurationFormState())

    // Add this function to load existing config
    private fun loadExistingConfig() {
        viewModelScope.launch {
            try {
                val existingConfig = remoteConfigDao.getRemoteConfigById(1)
                existingConfig?.let { config ->
                    state = state.copy(
                        serverIp = config.serverIp,
                        serverPort = config.serverPort.toString(),
                        securityKey = config.securityKey
                    )
                }
            } catch (e: Exception) {
                // Handle error if needed
                Log.e("RemoteConfig", "Error loading existing config: ${e.message}")
            }
        }
    }

    // Add init block to load config when ViewModel is created
    init {
        loadExistingConfig()
    }

    sealed class ValidationEvent {
        object Success : ValidationEvent()
    }

    private val validationEventChannel = Channel<ValidationEvent>()
    val validationEvent = validationEventChannel.receiveAsFlow()

    fun onEvent(event: RemoteConfigurationFormEvent) {
        when (event) {
            is RemoteConfigurationFormEvent.ServerIpChanged -> {
                state = state.copy(serverIp = event.serverIp)
            }

            is RemoteConfigurationFormEvent.ServerPortChanged -> {
                state = state.copy(serverPort = event.serverPort)
            }

            is RemoteConfigurationFormEvent.SercurityKeyChanged -> {
                state = state.copy(securityKey = event.securityKey)
            }

            is RemoteConfigurationFormEvent.Submit -> {
                //sumit data
                submitData()
            }

            else -> {}
        }
    }

    private fun submitData() {
        Log.i("SUBMIT DATA CALLED","submit")
        val serverIpResult = ValidateServerIp().execute(state.serverIp)
        val serverPortResult = ValidateServerPort().execute(state.serverPort)
        val securityKeyResult = ValidateSecurityKey().execute(state.securityKey)
        val hasError = listOf(
            serverIpResult,
            serverPortResult,
            securityKeyResult
        ).any {
            !it!!.successful
        }
        if (hasError) {
            state = state.copy(
                serverIpError =  serverIpResult.errorMessage,
                serverPortError = serverPortResult.errorMessage,
                securityKeyError = securityKeyResult.errorMessage,

            )
        } else {
            viewModelScope.launch {
                val deviceId = deviceIdProvider.get()

                // 1) Create entity
                val cfg = RemoteConfigEntity(
                    id = 1,
                    serverIp = state.serverIp.trim(),
                    serverPort = state.serverPort.trim().toInt(),
                    deviceSerialNumber = deviceId,
                    securityKey = state.securityKey.trim()
                )
                //send to repo for saving
                try {
                    remoteConfigurationRepo.insertRemoteConfigToDB(cfg);
                    //After successfull
                    _successfulSubmit.value = true
                }catch (e:Exception){
                    _successfulSubmit.value = false
                    //TODO add toast in case of exception
                    UiEvent.ShowToast(e.message ?: "Saving remote config failed")

                }

            }

        }
    }

}

sealed class UiEvent {
    data class ShowToast(val message: String) : UiEvent()
}
package com.example.reademv.domain.model

/**
 * RemoteConfig is a data class that represents the remote configuration of the app.
 * It is used to store the server IP, server port, security key, and device serial number.
 * It is also used to retrieve the remote configuration from the data store.
 * It is also used to clear the remote configuration from the data store.
 * It is also used to refresh the remote configuration.
 */
data class RemoteConfig(
    val serverIp: String,
    val serverPort: String,
    val securityKey: String,
    val deviceSerialNumber: String,
)
package com.example.reademv.data.remote.request

data class RemoteConfigRequest(
    val serverIp: String,
    val serverPort: String,
    val securityKey: String,
    val deviceSerialNumber: String,
)
package com.example.reademv.data.local.remoteConfig

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * @author JOTSA MIKAEL
 * Represents the remote config table that will be stored in db
 */
@Entity
data class RemoteConfigEntity(
    @PrimaryKey
    val id: Int = 1,
    val serverIp: String,
    val serverPort: Int,
    val securityKey: String,
    val deviceSerialNumber: String,
)
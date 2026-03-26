package com.example.reademv.data.mapper

import com.example.reademv.data.local.remoteConfig.RemoteConfigEntity
import com.example.reademv.domain.model.RemoteConfig

fun RemoteConfigEntity.toRemoteConfig(): RemoteConfig {
 return RemoteConfig(
  serverIp = serverIp,
  serverPort = serverPort.toString(),
  securityKey = securityKey,
  deviceSerialNumber = deviceSerialNumber
 )
}
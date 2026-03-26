package com.example.reademv.data.datasource.remoteConfig

import com.example.reademv.data.local.remoteConfig.RemoteConfigEntity

/**
 * @author JOTSA MIKAEL
 * Interface that defines the functions associated
 */
interface RemoteConfigDataSource {

    /*suspend fun postRemoteConfigDataSource(remoteConfigRequest: RemoteConfigRequest): Response<EmptyResponseDto>*/
    suspend fun insertRemoteConfigToDB(remoteConfigEntity: RemoteConfigEntity)
    suspend fun getRemoteConfigFromDB(): RemoteConfigEntity
}
package com.example.reademv.data.repository

import com.example.reademv.data.datasource.remoteConfig.RemoteConfigDataSource
import com.example.reademv.data.local.remoteConfig.RemoteConfigEntity
import javax.inject.Inject

/**
 * @author JOTSA MIKAEL
 * This class provides api and database functions related to remoteconfig
 * to viewModels
 */
class RemoteConfigurationRepository @Inject
constructor(private val remoteConfigDataSource: RemoteConfigDataSource) {

    /*suspend fun postRemoteConfig(remoteConfigRequest: RemoteConfigRequest): Flow<ResourceState<EmptyResponseDto>>{
        return flow{
            emit(ResourceState.Loading())
            val response = remoteConfigDataSource.postRemoteConfigDataSource(remoteConfigRequest)

            if(response.isSuccessful && response.body() != null){
                emit(ResourceState.Success(response.body()!!))

            } else{
                emit(ResourceState.Error("Error connecting to server"))
            }
        }.catch { e->
            emit(ResourceState.Error(e?.localizedMessage?:"Some error in flow"))
        }
    }*/

    suspend fun insertRemoteConfigToDB(remoteConfigEntity: RemoteConfigEntity){
        remoteConfigDataSource.insertRemoteConfigToDB(remoteConfigEntity)
    }

    suspend fun getRemoteConfigFromDB() : RemoteConfigEntity{
      return  remoteConfigDataSource.getRemoteConfigFromDB()
    }

}
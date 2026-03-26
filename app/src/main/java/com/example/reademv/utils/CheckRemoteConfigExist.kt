package com.example.reademv.utils

import com.example.reademv.data.repository.RemoteConfigurationRepository
import kotlinx.coroutines.runBlocking

//check if the remote config exists in the database
fun checkRemoteConfigExist(repository: RemoteConfigurationRepository):Boolean{
    var configExists = false
    runBlocking {
        val remoteConfig = repository.getRemoteConfigFromDB()
        //Log.i("ISREMOTECONFIG", "device serial number is: ${remoteConfig}")
        if(remoteConfig!=null){
            configExists = true
        }
    }
    return configExists
}
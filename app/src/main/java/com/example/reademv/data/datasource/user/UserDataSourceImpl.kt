package com.example.reademv.data.datasource.user

import com.example.reademv.data.local.BribankDatabase
import com.example.reademv.data.remote.DynamicRetrofit
import com.example.reademv.data.remote.UserApi
import com.example.reademv.data.remote.request.LoginRequest
import com.example.reademv.data.remote.response.LoginResponse
import retrofit2.Response
import javax.inject.Inject

class UserDataSourceImpl @Inject constructor(
    private val dynRetrofit: DynamicRetrofit,
    private val bribankdb: BribankDatabase): UserDataSource {

    override suspend fun login(loginRequest: LoginRequest): Response<LoginResponse> {
        val api = dynRetrofit.create<UserApi>()   // build from current DB host/port
        return api.login(loginRequest);
    }

}
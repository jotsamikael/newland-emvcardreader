package com.example.reademv.data.datasource.user

import com.example.reademv.data.remote.request.LoginRequest
import com.example.reademv.data.remote.response.LoginResponse
import retrofit2.Response

/**
 * @author JOTSA MIKAEL
 * Interface that defines the functions associated
 */
interface UserDataSource {

    //login
    suspend fun login(loginRequest: LoginRequest): Response<LoginResponse>

}
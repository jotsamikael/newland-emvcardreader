package com.example.reademv.data.remote

import retrofit2.Response
import retrofit2.http.GET

/**
 * @author JOTSA MIKAEL
 * Check the health of the server
 */
interface HealthApi {
    @GET("auth-device/health")
    suspend fun checkHealth(): Response<Unit>
}

package com.example.reademv.data.remote


import com.example.reademv.data.remote.response.EnrolmentResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
/**
 * @author JOTSA MIKAEL
 * Handle enrolment interactions between server and app
 */
interface EnrolmentApi {

    //Enrolment sync endpoint
    @POST("enrolments/batch-sync")
    suspend fun batchSyncEnrolments(
        @Body requestBody: MultipartBody
    ): Response<EnrolmentResponse>
}
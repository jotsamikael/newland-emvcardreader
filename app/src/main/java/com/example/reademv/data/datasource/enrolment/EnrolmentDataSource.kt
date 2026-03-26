package com.example.reademv.data.datasource.enrolment

import com.example.reademv.data.local.remoteConfig.enrolment.EnrolmentEntity
import com.example.reademv.data.remote.response.EnrolmentResponse
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

/**
 * @author JOTSA MIKAEL
 * Interface that defines the functions associated
 */
interface EnrolmentDataSource {
    //insert an enrolment
    suspend fun insertEnrolment(enrolment: EnrolmentEntity)

    //manually push enrolments to server
    suspend fun batchSyncPendingEnrolments(
        pendingEnrolments: List<EnrolmentEntity>
    ): Response<EnrolmentResponse>

    //get enrolments in PENDING status
    suspend fun getPendingEnrolments(): List<EnrolmentEntity>

    //update enrolment status after sync
    suspend fun deleteEnrolment(enrolment: EnrolmentEntity)

    //list all enrolments
    fun getAllEnrolments(): Flow<List<EnrolmentEntity>>

    //retry a single failed enrolment
    suspend fun retrySingleEnrolment(enrolment: EnrolmentEntity): Response<EnrolmentResponse>

    //get retry count for an enrolment
    suspend fun getEnrolmentRetryCount(id: Int): Int

    //update enrolment status with detailed information
    suspend fun updateEnrolmentStatus(
        id: Int, 
        status: String, 
        syncedAt: Long?,
        failureReason: String?, 
        canRetry: Boolean, 
        retryCount: Int
    )

}
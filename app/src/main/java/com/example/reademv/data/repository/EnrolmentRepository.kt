package com.example.reademv.data.repository

import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.reademv.data.datasource.enrolment.EnrolmentDataSource
import com.example.reademv.data.local.enrolment.EnrolmentStatus
import com.example.reademv.data.local.remoteConfig.enrolment.EnrolmentEntity
import com.example.reademv.data.remote.response.EnrolmentSyncResult
import com.example.reademv.data.remote.response.SyncFailureReason
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * @author JOTSA MIKAEL
 * This class provides api and database functions related to users
 * to viewModels
 */
class EnrolmentRepository @Inject
constructor(private val enrolmentDataSource: EnrolmentDataSource,
private val workManager: WorkManager
) {

    /**
     * Saves enrolment to local database
     */
    suspend fun saveEnrolment(enrolment: EnrolmentEntity) {
        enrolmentDataSource.insertEnrolment(enrolment)
    }

    /**
     * Triggers background sync of pending enrolments using WorkManager
     */
    /*fun triggerBackgroundSync() {
      val syncWorkRequest = OneTimeWorkRequestBuilder<EnrolmentSyncWorker>()
          .build()
      
      workManager.enqueue(syncWorkRequest)
  }*/

    /**
     * Get all erolments from db
     */
    fun getAllEnrolments(): Flow<List<EnrolmentEntity>> {
        return enrolmentDataSource.getAllEnrolments()
    }

    /**
     * Manually sync enrolments to server
     */
    suspend fun manualSyncPendingEnrolments(): SyncResult {
        return try {
            // Get all pending enrolments
            val pendingEnrolments = enrolmentDataSource.getPendingEnrolments()
            
            if (pendingEnrolments.isEmpty()) {
                return SyncResult.Success(
                    syncedCount = 0,
                    failedCount = 0,
                    message = "No pending enrolments to sync"
                )
            }

            // Attempt to sync with server
            val response = enrolmentDataSource.batchSyncPendingEnrolments(pendingEnrolments)
            
            if (response.isSuccessful && response.body() != null) {
                val syncResponse = response.body()!!
                
                if (syncResponse.success && syncResponse.data != null) {
                    val syncData = syncResponse.data
                    
                    // Update local database based on server response
                    updateEnrolmentStatuses(syncData.results)
                    
                    return SyncResult.Success(
                        syncedCount = syncData.syncedCount,
                        failedCount = syncData.failedCount,
                        message = syncResponse.message
                    )
                } else {
                    return SyncResult.Error(syncResponse.message)
                }
            } else {
                val errorBody = response.errorBody()?.string() ?: "Unknown error"
                return SyncResult.Error("Server error: ${response.code()} - $errorBody")
            }
        } catch (e: Exception) {
            return SyncResult.Error("Network error: ${e.message}")
        }
    }

    /**
     * Update enrolment statuses based on server response
     */
    private suspend fun updateEnrolmentStatuses(results: List<EnrolmentSyncResult>) {
        results.forEach { result ->
            when (result.status.uppercase()) {
                "SYNCED" -> {
                    enrolmentDataSource.updateEnrolmentStatus(
                        result.localId, 
                        EnrolmentStatus.SYNCED.toString(),
                        System.currentTimeMillis(),
                        null, // Clear failure reason
                        false, // Can not retry
                        0 // Reset retry count
                    )
                }
                "FAILED" -> {
                    val failureReason = SyncFailureReason.fromString(result.failureReason)
                    val canRetry = result.canRetry ?: (failureReason?.canRetry ?: true)
                    
                    // Increment retry count if it's a retryable failure
                    val currentRetryCount = enrolmentDataSource.getEnrolmentRetryCount(result.localId)
                    val newRetryCount = if (canRetry) currentRetryCount + 1 else currentRetryCount
                    
                    enrolmentDataSource.updateEnrolmentStatus(
                        result.localId, 
                        EnrolmentStatus.FAILED.toString(),
                        null,
                        result.failureReason,
                        canRetry,
                        newRetryCount
                    )
                }
            }
        }
    }

    /**
     * Retry a single failed enrolment
     */
    suspend fun retrySingleEnrolment(enrolment: EnrolmentEntity): SyncResult {
        return try {
            // Check if enrolment can be retried
            if (!enrolment.canRetry) {
                return SyncResult.Error("This enrolment cannot be retried")
            }

            // Attempt to sync with server
            val response = enrolmentDataSource.retrySingleEnrolment(enrolment)
            
            if (response.isSuccessful && response.body() != null) {
                val syncResponse = response.body()!!
                
                if (syncResponse.success && syncResponse.data != null) {
                    val syncData = syncResponse.data
                    
                    // Update local database based on server response
                    if (syncData.results.isNotEmpty()) {
                        updateEnrolmentStatuses(syncData.results)
                        
                        val result = syncData.results.first()
                        return when (result.status.uppercase()) {
                            "SYNCED" -> SyncResult.Success(
                                syncedCount = 1,
                                failedCount = 0,
                                message = "Enrolment synced successfully"
                            )
                            "FAILED" -> SyncResult.Error(result.failureReason ?: "Sync failed")
                            else -> SyncResult.Error("Unknown status: ${result.status}")
                        }
                    } else {
                        return SyncResult.Error("No result data received")
                    }
                } else {
                    return SyncResult.Error(syncResponse.message)
                }
            } else {
                val errorBody = response.errorBody()?.string() ?: "Unknown error"
                return SyncResult.Error("Server error: ${response.code()} - $errorBody")
            }
        } catch (e: Exception) {
            return SyncResult.Error("Network error: ${e.message}")
        }
    }

    /**
     * Delete an enrolment
     */
    suspend fun deleteEnrolment(enrolment: EnrolmentEntity){
        enrolmentDataSource.deleteEnrolment(enrolment);
    }
}

sealed class SyncResult {
    data class Success(
        val syncedCount: Int,
        val failedCount: Int,
        val message: String
    ) : SyncResult()

    data class Error(val message: String) : SyncResult()
}
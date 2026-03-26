package com.example.reademv.data.local.remoteConfig.enrolment

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert

/**
 * @author JOTSA MIKAEL
 * Interface that defines functions to perform actions on the db
 */
@Dao
interface EnrolmentDao {
    //Combination of insert and update will insert record if not present in db otherwise will update
    @Upsert
    suspend fun upsertEnrolement(enrolmentEntity: EnrolmentEntity)

    @Upsert
    suspend fun upsertAll(enrolments: List<EnrolmentEntity>)

    @Query("SELECT * FROM enrolments WHERE id = :id")
    suspend fun getById(id: Int): EnrolmentEntity?

    @Query("SELECT * FROM enrolments ORDER BY createdAt DESC")
    fun observeAll(): kotlinx.coroutines.flow.Flow<List<EnrolmentEntity>>

    @Query("UPDATE enrolments SET status = :status,  syncedAt = :syncedAt WHERE id = :id")
    suspend fun markSynced(id: Int, status: String, syncedAt: Long?)

    @Delete
    suspend fun delete(enrolment: EnrolmentEntity)

    @Query("SELECT * FROM enrolments WHERE status = 'PENDING'")
    suspend fun getPendingEnrolments(): List<EnrolmentEntity>

    @Query("UPDATE enrolments SET status = :status,  syncedAt = :syncedAt WHERE id = :id")
    suspend fun updateEnrolmentStatus(id: Int, status: String, syncedAt: Long?)

    @Query("UPDATE enrolments SET status = :status,  syncedAt = :syncedAt, failureReason = :failureReason, canRetry = :canRetry, retryCount = :retryCount WHERE id = :id")
    suspend fun updateEnrolmentStatus(id: Int, status: String,  syncedAt: Long?, failureReason: String?, canRetry: Boolean, retryCount: Int)

    @Query("SELECT retryCount FROM enrolments WHERE id = :id")
    suspend fun getEnrolmentRetryCount(id: Int): Int

    //retry a single failed enrolment
   // suspend fun retrySingleEnrolment(enrolment: EnrolmentEntity): Response<EnrolmentResponse>


}
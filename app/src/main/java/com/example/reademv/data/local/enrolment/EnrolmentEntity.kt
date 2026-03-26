package com.example.reademv.data.local.remoteConfig.enrolment

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.reademv.data.local.enrolment.EnrolmentStatus

/**
 * @author JOTSA MIKAEL
 * Represents the Enrolment table that will be stored in db
 */
@Entity(
    tableName = "enrolments",
    indices = [
        Index(value = ["uniqueIdentifierNumber"], unique = false),
        Index(value = ["phone"], unique = false),
    ]
)
class EnrolmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int?,
    val firstName: String,
    val lastName: String,
    val gender: String,
    val phone: String,
    val uniqueIdentifierNumber: String,
    val dateOfBirth: Long,
    val residentialAddress: String,
    val governmentIdType: String,
    val selfiePath: String,
    val idFrontPath: String,
    val idBackPath: String,
    val signedContractPath: String,
    val status: EnrolmentStatus = EnrolmentStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val syncedAt: Long? = null,
    val failureReason: String? = null, // Add failure reason
    val canRetry: Boolean = true, // Add retry capability
    val retryCount: Int = 0 // Add retry count
)
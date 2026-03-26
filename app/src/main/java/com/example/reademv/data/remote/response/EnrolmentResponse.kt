package com.example.reademv.data.remote.response

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class EnrolmentResponse(
    @Json(name = "success")
    val success: Boolean,
    
    @Json(name = "message")
    val message: String,
    
    @Json(name = "data")
    val data: SyncData? = null
)

@JsonClass(generateAdapter = true)
data class SyncData(
    @Json(name = "syncedCount")
    val syncedCount: Int,
    
    @Json(name = "failedCount")
    val failedCount: Int,
    
    @Json(name = "results")
    val results: List<EnrolmentSyncResult>
)

@JsonClass(generateAdapter = true)
data class EnrolmentSyncResult(
    @Json(name = "localId")
    val localId: Int,
    
    @Json(name = "serverId")
    val serverId: String? = null,
    
    @Json(name = "status")
    val status: String, // "SYNCED" or "FAILED"
    
    @Json(name = "message")
    val message: String,
    
    @Json(name = "failureReason")
    val failureReason: String? = null,
    
    @Json(name = "canRetry")
    val canRetry: Boolean? = false,
    
    @Json(name = "fileUrls")
    val fileUrls: FileUrls? = null
)

// Add enum for failure reasons
enum class SyncFailureReason(val canRetry: Boolean) {
    // System/Network errors (can be retried)
    NETWORK_ERROR(true),
    FILE_UPLOAD_FAILED(true),
    SERVER_ERROR(true),
    TIMEOUT_ERROR(true),
    
    // Data validation errors (cannot be retried)
    DUPLICATE_PHONE(false),
    DUPLICATE_UIN(false),
    INVALID_DATA(false),
    MISSING_REQUIRED_FIELDS(false),
    
    // Authentication errors (can be retried after login)
    UNAUTHORIZED(true),
    TOKEN_EXPIRED(true);
    
    companion object {
        fun fromString(value: String?): SyncFailureReason? {
            return values().find { it.name == value }
        }
    }
}

@JsonClass(generateAdapter = true)
data class FileUrls(
    @Json(name = "selfie")
    val selfie: String? = null,
    
    @Json(name = "idFront")
    val idFront: String? = null,
    
    @Json(name = "idBack")
    val idBack: String? = null,
    
    @Json(name = "signedContract")
    val signedContract: String? = null
)

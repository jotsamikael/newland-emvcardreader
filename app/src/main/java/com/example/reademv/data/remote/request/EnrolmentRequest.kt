package com.example.reademv.data.remote.request

data class EnrolmentRequest(
    val firstName: String,
    val lastName: String,
    val gender: String,
    val email: String,
    val phone: String,
    val uniqueIdentifierNumber: String,
    val dateOfBirth: String,
    val residentialAddress: String,
    val governmentIdType: String,
    val selfie: String,
    val idFront: String,
    val idBack: String,
    val signedContract: String,
    val deviceId: String, // Add this field
    // sync/audit (optional but very useful)
    val status: String = "PENDING",     // PENDING | SYNCED | FAILED
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)


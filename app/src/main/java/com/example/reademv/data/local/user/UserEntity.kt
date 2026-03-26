package com.example.reademv.data.local.user

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * @author JOTSA MIKAEL
 * Represents the user table that will be stored in db
 */
@Entity
data class UserEntity (
    @PrimaryKey
    val id: Int?,
    val email: String,
    val password: String,
)
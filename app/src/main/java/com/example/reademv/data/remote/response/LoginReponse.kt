package com.example.reademv.data.remote.response

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginResponse(
    val user: User,
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "refresh_token") val refreshToken: String
)

@JsonClass(generateAdapter = true)
data class User(
    @Json(name = "createdAt") val createdAt: String,
    val email: String,
    val phone: String,
    @Json(name = "firstName") val firstName: String,
    @Json(name = "lastName") val lastName: String,
    val username: String,
    @Json(name = "profilePictureUrl") val profilePictureUrl: String?,
    val role: Role
)

@JsonClass(generateAdapter = true)
data class Role(
    val name: String
)

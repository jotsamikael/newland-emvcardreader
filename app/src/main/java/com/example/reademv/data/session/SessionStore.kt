package com.example.reademv.data.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.reademv.data.remote.response.User
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
/**
 * SessionStore is a singleton class that stores the user's session data in the data store.
 * It is used to store the user's token, refresh token, and user information.
 * It is also used to retrieve the user's information from the data store.
 * It is also used to clear the user's data from the data store.
 * It is also used to refresh the user's token.
 */
private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

@Singleton
class SessionStore @Inject constructor(@ApplicationContext private val ctx: Context) {

    val tokenFlow: Flow<String?> = ctx.sessionDataStore.data.map { prefs ->
        prefs[PreferencesKeys.TOKEN]
    }
    //set token
    suspend fun setToken(token: String) {
        ctx.sessionDataStore.edit { preferences ->
            preferences[PreferencesKeys.TOKEN] = token
        }
    }

    /** Small helper for interceptors (blocking read). */
    suspend fun token(): String? = tokenFlow.firstOrNull()

    // Add methods to store user information
    suspend fun setUserInfo(user: User) {
        ctx.sessionDataStore.edit { preferences ->
            preferences[PreferencesKeys.USER_EMAIL] = user.email
            preferences[PreferencesKeys.USER_FIRST_NAME] = user.firstName
            preferences[PreferencesKeys.USER_LAST_NAME] = user.lastName
            preferences[PreferencesKeys.USER_PHONE] = user.phone
            preferences[PreferencesKeys.USER_USERNAME] = user.username
            preferences[PreferencesKeys.USER_ROLE] = user.role.name
            preferences[PreferencesKeys.USER_CREATED_AT] = user.createdAt
            preferences[PreferencesKeys.USER_PROFILE_PICTURE] = user.profilePictureUrl ?: ""
        }
    }

    // Add methods to retrieve user information
    suspend fun getUserEmail(): String? = ctx.sessionDataStore.data.first()[PreferencesKeys.USER_EMAIL]
    suspend fun getUserFirstName(): String? = ctx.sessionDataStore.data.first()[PreferencesKeys.USER_FIRST_NAME]
    suspend fun getUserLastName(): String? = ctx.sessionDataStore.data.first()[PreferencesKeys.USER_LAST_NAME]
    suspend fun getUserPhone(): String? = ctx.sessionDataStore.data.first()[PreferencesKeys.USER_PHONE]
    suspend fun getUserUsername(): String? = ctx.sessionDataStore.data.first()[PreferencesKeys.USER_USERNAME]
    suspend fun getUserRole(): String? = ctx.sessionDataStore.data.first()[PreferencesKeys.USER_ROLE]
    suspend fun getUserCreatedAt(): String? = ctx.sessionDataStore.data.first()[PreferencesKeys.USER_CREATED_AT]
    suspend fun getUserProfilePicture(): String? = ctx.sessionDataStore.data.first()[PreferencesKeys.USER_PROFILE_PICTURE]

    // Add a method to store refresh token
    suspend fun setRefreshToken(token: String) {
        ctx.sessionDataStore.edit { preferences ->
            preferences[PreferencesKeys.REFRESH_TOKEN] = token
        }
    }

    //get refresh token
    suspend fun refreshToken(): String? {
        return ctx.sessionDataStore.data.first()[PreferencesKeys.REFRESH_TOKEN]
    }

    //clear all user data
    suspend fun clearAllUserData() {
        ctx.sessionDataStore.edit { preferences ->
            preferences.remove(PreferencesKeys.TOKEN)
            preferences.remove(PreferencesKeys.REFRESH_TOKEN)
            preferences.remove(PreferencesKeys.USER_EMAIL)
            preferences.remove(PreferencesKeys.USER_FIRST_NAME)
            preferences.remove(PreferencesKeys.USER_LAST_NAME)
            preferences.remove(PreferencesKeys.USER_PHONE)
            preferences.remove(PreferencesKeys.USER_USERNAME)
            preferences.remove(PreferencesKeys.USER_ROLE)
            preferences.remove(PreferencesKeys.USER_CREATED_AT)
            preferences.remove(PreferencesKeys.USER_PROFILE_PICTURE)
        }
    }

    //preferences keys
    private object PreferencesKeys {
        val TOKEN = stringPreferencesKey("token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_FIRST_NAME = stringPreferencesKey("user_first_name")
        val USER_LAST_NAME = stringPreferencesKey("user_last_name")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val USER_USERNAME = stringPreferencesKey("user_username")
        val USER_ROLE = stringPreferencesKey("user_role")
        val USER_CREATED_AT = stringPreferencesKey("user_created_at")
        val USER_PROFILE_PICTURE = stringPreferencesKey("user_profile_picture")
    }
}

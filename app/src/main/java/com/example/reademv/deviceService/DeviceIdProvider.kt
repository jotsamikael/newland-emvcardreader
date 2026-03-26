package com.example.reademv.deviceService

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit

/**
 * @author JOTSA MIKAEL
 * Singleton class that provides Android ID (Settings.Secure.ANDROID_ID) as the device identifier.
 * If it’s ever null (rare), generate & cache a UUID as fallback.
 */
@Singleton
class DeviceIdProvider @Inject constructor(
    @ApplicationContext private val ctx: Context
) {
    private val prefs = ctx.getSharedPreferences("device_meta", Context.MODE_PRIVATE)

    /** Returns a stable device identifier (Android ID or a cached UUID fallback). */
    @SuppressLint("HardwareIds")
    fun get(): String {
        val aid = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID)
        if (!aid.isNullOrBlank()) return "AID:$aid"

        val cached = prefs.getString("device_uuid", null)
        if (cached != null) return "UUID:$cached"

        val uuid = UUID.randomUUID().toString()
        prefs.edit { putString("device_uuid", uuid) }
        return "UUID:$uuid"
    }

    fun getDeviceId(): String {
        return get()
    }
}

package com.example.reademv.data.remote

import com.example.reademv.data.local.remoteConfig.RemoteConfigDao
import com.example.reademv.data.local.remoteConfig.RemoteConfigEntity
import com.squareup.moshi.Moshi
import kotlinx.coroutines.sync.withLock
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DynamicRetrofit @Inject constructor(
    private val dao: RemoteConfigDao,
    private val okHttp: OkHttpClient,
    private val moshi: Moshi
) {
    private val mutex = kotlinx.coroutines.sync.Mutex()
    @Volatile private var retrofit: Retrofit? = null
    @Volatile private var currentBaseUrl: String? = null

    private fun baseUrlFrom(cfg: RemoteConfigEntity): String {
        // Use http for development
        val scheme = "http"
        val serverIp = cfg.serverIp.trim()
        return if (cfg.serverPort in 1..65535) "$scheme://$serverIp:${cfg.serverPort}/api/" else "$scheme://$serverIp/api/"
    }

    private fun newRetrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl.toHttpUrl())
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

    /** Returns a Retrofit tied to the current db config; rebuilds if host/port changed. */
    suspend fun get(): Retrofit = mutex.withLock {
        val cfg = dao.getRemoteConfigById(1) ?: error("Remote config missing")
        val base = baseUrlFrom(cfg)
        if (retrofit == null || base != currentBaseUrl) {
            retrofit = newRetrofit(base)
            currentBaseUrl = base
        }
        retrofit!!
    }

    /** Convenience: create a typed API. */
    suspend inline fun <reified T> create(): T = get().create(T::class.java)
}

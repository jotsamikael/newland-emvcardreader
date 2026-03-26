package com.example.reademv.di

import com.example.reademv.data.session.SessionStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

/**
 * This module provides the network-related dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * This interceptor logs the request and response.
     */
    @Provides @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }

    /**
     * This interceptor adds the Content-Type header to the request if the request is a POST request.
     */
    @Provides @Singleton @Named("jsonHeader")
    fun provideJsonContentTypeInterceptor(): Interceptor = Interceptor { chain ->
        var req = chain.request()
        if (req.method.equals("POST", ignoreCase = true)) {
            req = req.newBuilder()
                .header("Content-Type", "application/json")
                .build()
        }
        chain.proceed(req)
    }

    /**
     * This interceptor adds the Authorization header to the request if the user is logged in.
     */
    @Provides @Singleton @Named("auth")
    fun provideAuthInterceptor(sessionStore: SessionStore): Interceptor = Interceptor { chain ->
        val token = runBlocking { sessionStore.token() }
        val req = if (token != null) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else chain.request()
        chain.proceed(req)
    }

    /**
     * This provides the OkHttpClient with the interceptors.
     */
    @Provides @Singleton
    fun provideOkHttpClient(
        logging: HttpLoggingInterceptor,
        @Named("jsonHeader") jsonHeader: Interceptor,
        @Named("auth") auth: Interceptor
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(logging)
        .addInterceptor(jsonHeader)
        .addInterceptor(auth)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    @Provides @Singleton
    fun provideMoshi(): Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
}
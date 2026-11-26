package com.mrh.unisign.app.network

import com.mrh.unisign.app.AppPreferences
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val appPreferences: AppPreferences,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val token = appPreferences.getCachedToken() ?: runBlocking { appPreferences.getToken() }

        val newRequest = originalRequest.newBuilder()
            .addHeader("Accept", "application/json")
            .apply {
                if (!token.isNullOrEmpty())
                    addHeader("Authorization", "Bearer $token")
            }
            .build()
        return chain.proceed(newRequest)
    }
}
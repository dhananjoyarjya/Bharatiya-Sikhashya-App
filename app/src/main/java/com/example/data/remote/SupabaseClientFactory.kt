package com.example.data.remote

import com.example.BuildConfig
import com.example.data.config.AppConfig
import com.example.data.local.SessionStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object SupabaseClientFactory {
    fun create(sessionStore: SessionStore): SupabaseApi {
        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val isSupabaseHost = original.url.host.endsWith("supabase.co") ||
                AppConfig.supabaseUrl.contains(original.url.host, ignoreCase = true)

            val builder = original.newBuilder()
                .header("Accept", "application/json")

            if (isSupabaseHost) {
                val anonKey = AppConfig.supabaseAnonKey
                val jwt = sessionStore.cachedAccessToken?.takeIf { it.isNotBlank() } ?: anonKey
                if (anonKey.isNotBlank()) {
                    builder.header("apikey", anonKey)
                }
                if (jwt.isNotBlank()) {
                    builder.header("Authorization", "Bearer $jwt")
                }
            } else {
                val jwt = sessionStore.cachedAccessToken
                if (!jwt.isNullOrBlank()) {
                    builder.header("Authorization", "Bearer $jwt")
                }
            }
            chain.proceed(builder.build())
        }

        val okHttpBuilder = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)

        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
                redactHeader("Authorization")
                redactHeader("apikey")
            }
            okHttpBuilder.addInterceptor(logging)
        }

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        return Retrofit.Builder()
            .baseUrl(AppConfig.normalizedSupabaseBaseUrl())
            .client(okHttpBuilder.build())
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SupabaseApi::class.java)
    }
}

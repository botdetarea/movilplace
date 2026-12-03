package com.movilplace.app.core.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // 1. Cuando subas tu Ktor a Render/Railway, pon aquí la URL que te den
    private const val CLOUD_URL = "https://tu-proyecto-backend.onrender.com/"
    
    // 2. 10.0.2.2 es la dirección para conectar al localhost desde el emulador
    private const val LOCAL_URL = "http://10.0.2.2:8080/"

    // 3. CAMBIA ESTO A 'true' CUANDO SUBAS EL BACKEND A LA NUBE
    private const val USE_CLOUD = false

    private val BASE_URL = if (USE_CLOUD) CLOUD_URL else LOCAL_URL

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ApiService::class.java)
    }
}

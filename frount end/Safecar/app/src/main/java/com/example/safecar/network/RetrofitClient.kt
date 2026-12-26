package com.example.safecar.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // 10.0.2.2 is localhost for Android Emulator
    // Change to your PC's IP for real device testing (e.g., 192.168.1.5)
    private const val BASE_URL = "http://192.168.1.9/SafeCar/"

    fun getBaseUrl(): String = BASE_URL

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)   // AI detection can take time
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val gson = com.google.gson.GsonBuilder()
        .setLenient()
        .create()

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }
}

package com.example.mall_navigation.network

import android.content.Context
import com.example.mall_navigation.utils.SessionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:8080/"

    private lateinit var apiService: ApiService

    fun init(context: Context) {
        val sessionManager = SessionManager(context)
        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val userId = sessionManager.getUserId()
            val requestBuilder = original.newBuilder()
            if (userId != null) {
                requestBuilder.header("X-User-Id", userId)
            }
            chain.proceed(requestBuilder.build())
        }
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        apiService = retrofit.create(ApiService::class.java)
    }

    val api: ApiService
        get() = apiService
}
package com.example.mall_navigation.network

import com.example.mall_navigation.models.AuthResponse
import com.example.mall_navigation.models.LoginRequest
import com.example.mall_navigation.models.RegisterRequest
import com.example.mall_navigation.models.RouteRequest
import com.example.mall_navigation.models.RouteResponse
import com.example.mall_navigation.models.Shop
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("register")
    suspend fun register(@Body request: RegisterRequest): Response<Unit>

    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>
    @GET("shops")
    suspend fun getAllShops(): List<Shop>

    @GET("shops/floor/{floor}")
    suspend fun getShopsByFloor(@Path("floor") floor: Int): List<Shop>

    @GET("shops/search")
    suspend fun searchShops(@Query("q") query: String): List<Shop>

    @POST("route")
    suspend fun getRoute(@Body request: RouteRequest): RouteResponse
}
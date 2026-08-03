package com.example.mall_navigation.models

import com.google.gson.annotations.SerializedName

data class RouteRequest(
    @SerializedName("startX") val startX: Double,
    @SerializedName("startY") val startY: Double,
    @SerializedName("endX") val endX: Double,
    @SerializedName("endY") val endY: Double,
    @SerializedName("startFloor") val startFloor: Int,
    @SerializedName("endFloor") val endFloor: Int
)
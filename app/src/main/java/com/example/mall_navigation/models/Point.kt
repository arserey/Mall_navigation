package com.example.mall_navigation.models

import com.google.gson.annotations.SerializedName

data class Point(
    val x: Double,
    val y: Double,
    @SerializedName("floor") val floor: Int
)
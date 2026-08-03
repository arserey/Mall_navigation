package com.example.mall_navigation.models

import com.google.gson.annotations.SerializedName

data class Shop(
    val id: String,
    val name: String,
    @SerializedName("floor") val floor: Int,
    val x: Double,
    val y: Double,
    val category: String
)
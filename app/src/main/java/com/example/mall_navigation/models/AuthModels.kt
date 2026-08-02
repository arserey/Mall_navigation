package com.example.mall_navigation.models

data class RegisterRequest(
    val login: String,
    val password: String
)

data class LoginRequest(
    val login: String,
    val password: String
)

data class AuthResponse(
    val userId: String = "",
)
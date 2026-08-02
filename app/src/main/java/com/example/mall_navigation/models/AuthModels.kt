package com.example.mall_navigation.models

data class RegisterRequest(
    val username: String,
    val password: String
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class AuthResponse(
    val token: String = "",        // ← значение по умолчанию
    val username: String = "",     // ← значение по умолчанию
    val userId: String = "",       // ← добавлено
    val isSuccessful: Boolean = false  // ← добавлено)
)
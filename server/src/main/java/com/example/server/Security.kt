package com.example.server

import at.favre.lib.crypto.bcrypt.BCrypt
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import java.util.Date

object Security {
    private const val SECRET = "your-very-secret-key-change-it"
    private const val ISSUER = "mall-navigation"
    private const val TOKEN_EXPIRY_MS = 86400000 // 24 часа

    fun hashPassword(password: String): String = BCrypt.withDefaults().hashToString(12, password.toCharArray())

    fun verifyPassword(password: String, hash: String): Boolean =
        BCrypt.verifyer().verify(password.toCharArray(), hash).verified

    fun generateToken(username: String): String = JWT.create()
        .withSubject(username)
        .withIssuer(ISSUER)
        .withExpiresAt(Date(System.currentTimeMillis() + TOKEN_EXPIRY_MS))
        .sign(Algorithm.HMAC256(SECRET))

    fun validateToken(token: String): String? = try {
        JWT.require(Algorithm.HMAC256(SECRET))
            .withIssuer(ISSUER)
            .build()
            .verify(token)
            .subject
    } catch (e: Exception) { null }
}
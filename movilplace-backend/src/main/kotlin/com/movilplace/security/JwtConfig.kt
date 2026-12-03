package com.movilplace.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import java.util.Date

object JwtConfig {
    private const val secret = "movilplace_secure_jwt_secret_key_2026_pucallpa"
    private const val issuer = "movilplace.com"
    private const val validityInMs = 36_000_000 * 24 // 24 hours
    private val algorithm = Algorithm.HMAC256(secret)

    val validator = JWT
        .require(algorithm)
        .withIssuer(issuer)
        .build()

    fun generateToken(userId: Int, correo: String, roles: List<String>): String {
        return JWT.create()
            .withIssuer(issuer)
            .withClaim("userId", userId)
            .withClaim("correo", correo)
            .withClaim("roles", roles)
            .withExpiresAt(Date(System.currentTimeMillis() + validityInMs))
            .sign(algorithm)
    }
}

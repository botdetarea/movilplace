package com.movilplace.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val nombre: String,
    val apellido: String,
    val correo: String,
    val contrasena: String,
    val telefono: String? = null,
    val rol: String = "comprador"
)

@Serializable
data class LoginRequest(
    val correo: String,
    val contrasena: String
)

@Serializable
data class AuthResponse(
    val token: String,
    val usuarioId: Int,
    val nombre: String,
    val apellido: String,
    val correo: String,
    val roles: List<String>
)

@Serializable
data class MessageResponse(
    val message: String,
    val success: Boolean
)

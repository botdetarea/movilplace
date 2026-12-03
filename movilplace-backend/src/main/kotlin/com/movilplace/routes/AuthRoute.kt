package com.movilplace.routes

import com.movilplace.dto.*
import com.movilplace.models.UsuariosTable
import com.movilplace.repositories.AuthRepository
import com.movilplace.security.JwtConfig
import com.movilplace.security.PasswordHasher
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRouting() {
    val authRepository = AuthRepository()

    route("/api/auth") {
        post("/register") {
            try {
                val request = call.receive<RegisterRequest>()

                val existingUser = authRepository.findUserByEmail(request.correo)
                if (existingUser != null) {
                    call.respond(HttpStatusCode.BadRequest, MessageResponse("El correo electrónico ya está registrado.", false))
                    return@post
                }

                val rol = if (request.rol == "vendedor") "vendedor" else "comprador"
                val hashedPassword = PasswordHasher.hash(request.contrasena)

                val userId = authRepository.createUser(
                    nombre = request.nombre,
                    apellido = request.apellido,
                    correo = request.correo,
                    contrasenaHash = hashedPassword,
                    telefono = request.telefono,
                    rolNombre = rol
                )

                val roles = listOf(rol)
                val token = JwtConfig.generateToken(userId, request.correo, roles)

                call.respond(
                    HttpStatusCode.Created,
                    AuthResponse(
                        token = token,
                        usuarioId = userId,
                        nombre = request.nombre,
                        apellido = request.apellido,
                        correo = request.correo,
                        roles = roles
                    )
                )
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, MessageResponse("Error en el registro: ${e.message}", false))
            }
        }

        post("/login") {
            try {
                val request = call.receive<LoginRequest>()

                val userRow = authRepository.findUserByEmail(request.correo)
                if (userRow == null) {
                    call.respond(HttpStatusCode.Unauthorized, MessageResponse("Correo o contraseña incorrectos.", false))
                    return@post
                }

                val storedHash = userRow[UsuariosTable.contrasena]
                val isValid = PasswordHasher.verify(request.contrasena, storedHash)

                if (!isValid) {
                    call.respond(HttpStatusCode.Unauthorized, MessageResponse("Correo o contraseña incorrectos.", false))
                    return@post
                }

                val userId = userRow[UsuariosTable.id]
                val nombre = userRow[UsuariosTable.nombre]
                val apellido = userRow[UsuariosTable.apellido]
                val correo = userRow[UsuariosTable.correo]
                val roles = authRepository.findRolesByUserId(userId)

                val token = JwtConfig.generateToken(userId, correo, roles)

                call.respond(
                    HttpStatusCode.OK,
                    AuthResponse(
                        token = token,
                        usuarioId = userId,
                        nombre = nombre,
                        apellido = apellido,
                        correo = correo,
                        roles = roles
                    )
                )
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, MessageResponse("Error en el inicio de sesión: ${e.message}", false))
            }
        }
    }
}

package com.movilplace.routes

import com.movilplace.config.DatabaseConfig
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(
    val status: String,
    val database: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

fun Route.healthRouting() {
    get("/api/health") {
        val isDbConnected = DatabaseConfig.checkConnection()
        if (isDbConnected) {
            call.respond(
                HttpStatusCode.OK,
                HealthResponse(
                    status = "UP",
                    database = "CONNECTED",
                    message = "MovilPlace API is running successfully and connected to MySQL (movilplace)."
                )
            )
        } else {
            call.respond(
                HttpStatusCode.ServiceUnavailable,
                HealthResponse(
                    status = "DEGRADED",
                    database = "DISCONNECTED",
                    message = "MovilPlace API is running but failed to connect to MySQL database."
                )
            )
        }
    }
}

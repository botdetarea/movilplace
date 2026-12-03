package com.movilplace

import com.movilplace.config.DatabaseConfig
import com.movilplace.config.DataSeeder
import com.movilplace.routes.adminRouting
import com.movilplace.routes.authRouting
import com.movilplace.routes.healthRouting
import com.movilplace.routes.marketplaceRouting
import com.movilplace.routes.sellerRouting
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.callloging.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json

fun main(args: Array<String>) {
    EngineMain.main(args)
}

fun Application.module() {
    // Inicializar conexión a base de datos MySQL con HikariCP
    DatabaseConfig.init(environment)
    DataSeeder.seed()

    // Configurar plugins de Ktor
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
        })
    }
    install(CallLogging)

    // Configurar rutas
    routing {
        healthRouting()
        authRouting()
        marketplaceRouting()
        sellerRouting()
        adminRouting()
    }
}

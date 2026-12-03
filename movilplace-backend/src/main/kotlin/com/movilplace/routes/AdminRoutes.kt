package com.movilplace.routes

import com.movilplace.models.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant

@Serializable
data class RejectStoreRequest(
    val motivo: String,
    val adminId: Int
)

@Serializable
data class AdminActionRequest(
    val adminId: Int
)

fun Route.adminRouting() {
    get("/api/admin/dashboard") {
        try {
            val stats = transaction {
                val totalUsuarios = UsuariosTable.selectAll().count()
                val totalNegocios = NegociosTable.selectAll().count()
                val negociosPendientes = NegociosTable.selectAll().where { NegociosTable.estado eq "pendiente" }.count()
                val totalPublicaciones = PublicacionesTable.selectAll().count()

                mapOf(
                    "totalUsuarios" to totalUsuarios,
                    "totalNegocios" to totalNegocios,
                    "negociosPendientes" to negociosPendientes,
                    "totalPublicaciones" to totalPublicaciones
                )
            }
            call.respond(HttpStatusCode.OK, stats)
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to e.message))
        }
    }

    get("/api/admin/stores/pending") {
        try {
            val pendingStores = transaction {
                NegociosTable.selectAll()
                    .where { NegociosTable.estado eq "pendiente" }
                    .map {
                        mapOf(
                            "idNegocio" to it[NegociosTable.id],
                            "nombre" to it[NegociosTable.nombre],
                            "descripcion" to it[NegociosTable.descripcion],
                            "ruc" to it[NegociosTable.ruc],
                            "whatsapp" to it[NegociosTable.whatsapp],
                            "direccion" to it[NegociosTable.direccion],
                            "distrito" to it[NegociosTable.distrito],
                            "fechaCreacion" to it[NegociosTable.fechaCreacion].toString()
                        )
                    }
            }
            call.respond(HttpStatusCode.OK, pendingStores)
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to e.message))
        }
    }

    put("/api/admin/stores/{id}/approve") {
        try {
            val storeId = call.parameters["id"]?.toIntOrNull() ?: 0
            val req = call.receive<AdminActionRequest>()

            transaction {
                NegociosTable.update({ NegociosTable.id eq storeId }) {
                    it[estado] = "verificado"
                }

                AdministradorLogsTable.insert {
                    it[adminId] = req.adminId
                    it[accion] = "APROBAR_NEGOCIO"
                    it[modulo] = "Negocios"
                    it[descripcion] = "Se aprobó el negocio ID $storeId"
                    it[fechaAccion] = Instant.now()
                }
            }
            call.respond(HttpStatusCode.OK, mapOf("success" to true, "message" to "Negocio aprobado exitosamente"))
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to e.message))
        }
    }

    put("/api/admin/stores/{id}/reject") {
        try {
            val storeId = call.parameters["id"]?.toIntOrNull() ?: 0
            val req = call.receive<RejectStoreRequest>()

            transaction {
                NegociosTable.update({ NegociosTable.id eq storeId }) {
                    it[estado] = "rechazado"
                    it[motivoRechazo] = req.motivo
                }

                AdministradorLogsTable.insert {
                    it[adminId] = req.adminId
                    it[accion] = "RECHAZAR_NEGOCIO"
                    it[modulo] = "Negocios"
                    it[descripcion] = "Se rechazó el negocio ID $storeId. Motivo: ${req.motivo}"
                    it[fechaAccion] = Instant.now()
                }
            }
            call.respond(HttpStatusCode.OK, mapOf("success" to true, "message" to "Negocio rechazado"))
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to e.message))
        }
    }

    put("/api/admin/stores/{id}/suspend") {
        try {
            val storeId = call.parameters["id"]?.toIntOrNull() ?: 0
            val req = call.receive<AdminActionRequest>()

            transaction {
                NegociosTable.update({ NegociosTable.id eq storeId }) {
                    it[estado] = "suspendido"
                }

                AdministradorLogsTable.insert {
                    it[adminId] = req.adminId
                    it[accion] = "SUSPENDER_NEGOCIO"
                    it[modulo] = "Negocios"
                    it[descripcion] = "Se suspendió el negocio ID $storeId"
                    it[fechaAccion] = Instant.now()
                }
            }
            call.respond(HttpStatusCode.OK, mapOf("success" to true, "message" to "Negocio suspendido"))
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to e.message))
        }
    }

    get("/api/admin/logs") {
        try {
            val logs = transaction {
                AdministradorLogsTable.selectAll()
                    .orderBy(AdministradorLogsTable.fechaAccion, SortOrder.DESC)
                    .limit(50)
                    .map {
                        mapOf(
                            "idLog" to it[AdministradorLogsTable.id],
                            "adminId" to it[AdministradorLogsTable.adminId],
                            "accion" to it[AdministradorLogsTable.accion],
                            "modulo" to it[AdministradorLogsTable.modulo],
                            "descripcion" to it[AdministradorLogsTable.descripcion],
                            "fechaAccion" to it[AdministradorLogsTable.fechaAccion].toString()
                        )
                    }
            }
            call.respond(HttpStatusCode.OK, logs)
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to e.message))
        }
    }
}

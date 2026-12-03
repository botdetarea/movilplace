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
data class NegocioRequest(
    val nombre: String,
    val descripcion: String?,
    val ruc: String?,
    val telefono: String?,
    val whatsapp: String,
    val correo: String?,
    val direccion: String,
    val distrito: String?,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val usuarioId: Int
)

@Serializable
data class PublicacionRequest(
    val negocioId: Int,
    val productoId: Int,
    val precio: Double,
    val stock: Int,
    val disponibilidad: String = "disponible"
)

@Serializable
data class StoreResponse(
    val success: Boolean,
    val negocioId: Int,
    val message: String
)

@Serializable
data class ActionResponse(
    val success: Boolean,
    val message: String
)

@Serializable
data class MessageResponse(
    val message: String,
    val success: Boolean
)

fun Route.sellerRouting() {
    get("/api/stores/seller/{usuarioId}") {
        try {
            val usuarioId = call.parameters["usuarioId"]?.toIntOrNull()
            if (usuarioId == null) {
                call.respond(HttpStatusCode.BadRequest, MessageResponse("ID de usuario inválido", false))
                return@get
            }

            val negocios = transaction {
                (NegociosTable innerJoin NegocioUsuariosTable)
                    .selectAll()
                    .where { NegocioUsuariosTable.usuarioId eq usuarioId }
                    .map {
                        mapOf(
                            "idNegocio" to it[NegociosTable.id],
                            "nombre" to it[NegociosTable.nombre],
                            "descripcion" to it[NegociosTable.descripcion],
                            "direccion" to it[NegociosTable.direccion],
                            "whatsapp" to it[NegociosTable.whatsapp],
                            "estado" to it[NegociosTable.estado]
                        )
                    }
            }
            call.respond(HttpStatusCode.OK, negocios)
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, MessageResponse(e.message ?: "Error desconocido", false))
        }
    }

    post("/api/stores") {
        try {
            val req = call.receive<NegocioRequest>()
            val negocioId = transaction {
                val newId = NegociosTable.insert {
                    it[nombre] = req.nombre
                    it[descripcion] = req.descripcion
                    it[ruc] = req.ruc
                    it[telefono] = req.telefono
                    it[whatsapp] = req.whatsapp
                    it[correo] = req.correo
                    it[direccion] = req.direccion
                    it[distrito] = req.distrito ?: "Pucallpa"
                    it[ciudad] = "pucallpa"
                    it[latitud] = req.latitud?.toBigDecimal()
                    it[longitud] = req.longitud?.toBigDecimal()
                    it[estado] = "pendiente"
                    it[fechaCreacion] = Instant.now()
                }[NegociosTable.id]

                NegocioUsuariosTable.insert {
                    it[this.negocioId] = newId
                    it[this.usuarioId] = req.usuarioId
                    it[cargo] = "propietario"
                    it[fechaAsignacion] = Instant.now()
                }

                newId
            }
            call.respond(HttpStatusCode.Created, StoreResponse(success = true, negocioId = negocioId, message = "Negocio registrado y pendiente de aprobación"))
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, MessageResponse(e.message ?: "Error desconocido", false))
        }
    }

    post("/api/publications") {
        try {
            val req = call.receive<PublicacionRequest>()
            transaction {
                val existing = PublicacionesTable.selectAll().where {
                    (PublicacionesTable.negocioId eq req.negocioId) and (PublicacionesTable.productoId eq req.productoId)
                }.singleOrNull()

                if (existing != null) {
                    val pubId = existing[PublicacionesTable.id]
                    val precioAnterior = existing[PublicacionesTable.precio].toDouble()

                    if (precioAnterior != req.precio) {
                        HistorialPreciosTable.insert {
                            it[idPublicacion] = pubId
                            it[this.precioAnterior] = precioAnterior.toBigDecimal()
                            it[precioNuevo] = req.precio.toBigDecimal()
                            it[fechaCambio] = Instant.now()
                        }
                    }

                    PublicacionesTable.update({ PublicacionesTable.id eq pubId }) {
                        it[precio] = req.precio.toBigDecimal()
                        it[stock] = req.stock
                        it[disponibilidad] = req.disponibilidad
                    }
                } else {
                    PublicacionesTable.insert {
                        it[negocioId] = req.negocioId
                        it[productoId] = req.productoId
                        it[precio] = req.precio.toBigDecimal()
                        it[stock] = req.stock
                        it[disponibilidad] = req.disponibilidad
                        it[fechaPublicacion] = Instant.now()
                    }
                }
            }
            call.respond(HttpStatusCode.OK, ActionResponse(success = true, message = "Producto publicado correctamente"))
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, MessageResponse(e.message ?: "Error desconocido", false))
        }
    }

    get("/api/publications/{id}/price-history") {
        try {
            val pubId = call.parameters["id"]?.toIntOrNull() ?: 0
            val history = transaction {
                HistorialPreciosTable.selectAll()
                    .where { HistorialPreciosTable.idPublicacion eq pubId }
                    .orderBy(HistorialPreciosTable.fechaCambio, SortOrder.DESC)
                    .map {
                        mapOf(
                            "idHistorial" to it[HistorialPreciosTable.id],
                            "precioAnterior" to it[HistorialPreciosTable.precioAnterior].toDouble(),
                            "precioNuevo" to it[HistorialPreciosTable.precioNuevo].toDouble(),
                            "fechaCambio" to it[HistorialPreciosTable.fechaCambio].toString()
                        )
                    }
            }
            call.respond(HttpStatusCode.OK, history)
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, MessageResponse(e.message ?: "Error desconocido", false))
        }
    }
}

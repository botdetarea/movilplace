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
data class CategoriaDto(
    val id: Int,
    val nombre: String,
    val descripcion: String?,
    val imagen: String?
)

@Serializable
data class PublicacionDto(
    val idPublicacion: Int,
    val productoId: Int,
    val productoNombre: String,
    val presentacion: String?,
    val negocioId: Int,
    val negocioNombre: String,
    val whatsappNegocio: String?,
    val direccionNegocio: String,
    val precio: Double,
    val stock: Int,
    val disponibilidad: String
)

@Serializable
data class WhatsappLogRequest(
    val usuarioId: Int,
    val publicacionId: Int,
    val numeroWhatsapp: String
)

fun Route.marketplaceRouting() {
    get("/api/products") {
        try {
            val products = transaction {
                ProductosTable.selectAll().map {
                    mapOf(
                        "id" to it[ProductosTable.id],
                        "nombre" to it[ProductosTable.nombre],
                        "presentacion" to it[ProductosTable.presentacion]
                    )
                }
            }
            call.respond(HttpStatusCode.OK, products)
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to e.message))
        }
    }

    get("/api/categories") {
        try {
            val categorias = transaction {
                CategoriasTable.selectAll().where { CategoriasTable.estado eq "activo" }.map {
                    CategoriaDto(
                        id = it[CategoriasTable.id],
                        nombre = it[CategoriasTable.nombre],
                        descripcion = it[CategoriasTable.descripcion],
                        imagen = it[CategoriasTable.imagen]
                    )
                }
            }
            call.respond(HttpStatusCode.OK, categorias)
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to e.message))
        }
    }

    get("/api/publications") {
        try {
            val query = call.parameters["q"]
            val categoriaId = call.parameters["categoriaId"]?.toIntOrNull()

            val publicaciones = transaction {
                var sqlQuery = (PublicacionesTable innerJoin ProductosTable innerJoin NegociosTable)
                    .selectAll()
                    .where { PublicacionesTable.estado eq "activo" }

                if (!query.isNullOrBlank()) {
                    sqlQuery = sqlQuery.andWhere { ProductosTable.nombre.lowerCase() like "%${query.lowercase()}%" }
                }
                if (categoriaId != null) {
                    sqlQuery = sqlQuery.andWhere { ProductosTable.categoriaId eq categoriaId }
                }

                sqlQuery.map {
                    PublicacionDto(
                        idPublicacion = it[PublicacionesTable.id],
                        productoId = it[ProductosTable.id],
                        productoNombre = it[ProductosTable.nombre],
                        presentacion = it[ProductosTable.presentacion],
                        negocioId = it[NegociosTable.id],
                        negocioNombre = it[NegociosTable.nombre],
                        whatsappNegocio = it[NegociosTable.whatsapp],
                        direccionNegocio = it[NegociosTable.direccion],
                        precio = it[PublicacionesTable.precio].toDouble(),
                        stock = it[PublicacionesTable.stock],
                        disponibilidad = it[PublicacionesTable.disponibilidad]
                    )
                }
            }
            call.respond(HttpStatusCode.OK, publicaciones)
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to e.message))
        }
    }

    get("/api/products/{id}/offers") {
        try {
            val productoId = call.parameters["id"]?.toIntOrNull()
            if (productoId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID de producto inválido"))
                return@get
            }

            val ofertas = transaction {
                (PublicacionesTable innerJoin NegociosTable innerJoin ProductosTable)
                    .selectAll()
                    .where { (PublicacionesTable.productoId eq productoId) and (PublicacionesTable.estado eq "activo") }
                    .orderBy(PublicacionesTable.precio, SortOrder.ASC)
                    .map {
                        PublicacionDto(
                            idPublicacion = it[PublicacionesTable.id],
                            productoId = it[ProductosTable.id],
                            productoNombre = it[ProductosTable.nombre],
                            presentacion = it[ProductosTable.presentacion],
                            negocioId = it[NegociosTable.id],
                            negocioNombre = it[NegociosTable.nombre],
                            whatsappNegocio = it[NegociosTable.whatsapp],
                            direccionNegocio = it[NegociosTable.direccion],
                            precio = it[PublicacionesTable.precio].toDouble(),
                            stock = it[PublicacionesTable.stock],
                            disponibilidad = it[PublicacionesTable.disponibilidad]
                        )
                    }
            }
            call.respond(HttpStatusCode.OK, ofertas)
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to e.message))
        }
    }

    post("/api/whatsapp/consultations") {
        try {
            val req = call.receive<WhatsappLogRequest>()
            transaction {
                ConsultasWhatsappTable.insert {
                    it[usuarioId] = req.usuarioId
                    it[publicacionId] = req.publicacionId
                    it[numeroWhatsapp] = req.numeroWhatsapp
                    it[fechaConsulta] = Instant.now()
                }
            }
            call.respond(HttpStatusCode.Created, mapOf("success" to true, "message" to "Consulta registrada"))
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to e.message))
        }
    }
}

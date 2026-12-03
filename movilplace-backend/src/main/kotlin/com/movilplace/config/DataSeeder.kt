package com.movilplace.config

import com.movilplace.models.*
import com.movilplace.security.PasswordHasher
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.SchemaUtils
import java.time.Instant

object DataSeeder {
    fun seed() {
        transaction {
            SchemaUtils.create(
                RolesTable,
                UsuariosTable,
                UsuarioRolesTable,
                SesionesTable,
                CategoriasTable,
                MarcasTable,
                ProductosTable,
                NegociosTable,
                PublicacionesTable,
                HistorialPreciosTable,
                ConsultasWhatsappTable,
                AdministradorLogsTable,
                NegocioUsuariosTable
            )

            val roles = listOf("admin", "vendedor", "comprador")
            for (rol in roles) {
                val exists = RolesTable.selectAll().where { RolesTable.nombre eq rol }.empty()
                if (exists) {
                    RolesTable.insert {
                        it[nombre] = rol
                        it[descripcion] = "Rol de $rol"
                        it[fechaCreacion] = Instant.now()
                    }
                }
            }

            val adminRoleId = RolesTable.selectAll().where { RolesTable.nombre eq "admin" }.single()[RolesTable.id]
            val adminEmails = listOf("admin@movilplace.com", "superadmin")

            for (email in adminEmails) {
                val existingAdmin = UsuariosTable.selectAll().where { UsuariosTable.correo eq email }.singleOrNull()
                val adminUserId = if (existingAdmin == null) {
                    UsuariosTable.insert {
                        it[nombre] = "Super"
                        it[apellido] = "Admin"
                        it[correo] = email
                        it[contrasena] = PasswordHasher.hash("senati15")
                        it[telefono] = "999999999"
                        it[estado] = UserEstado.activo
                        it[fechaCreacion] = Instant.now()
                        it[fechaActualizacion] = Instant.now()
                    }[UsuariosTable.id]
                } else {
                    existingAdmin[UsuariosTable.id]
                }

                val hasRole = UsuarioRolesTable.selectAll().where {
                    (UsuarioRolesTable.usuarioId eq adminUserId) and (UsuarioRolesTable.rolId eq adminRoleId)
                }.empty()

                if (hasRole) {
                    UsuarioRolesTable.insert {
                        it[UsuarioRolesTable.usuarioId] = adminUserId
                        it[UsuarioRolesTable.rolId] = adminRoleId
                        it[UsuarioRolesTable.fechaAsignacion] = Instant.now()
                    }
                }
            }
        }
    }
}

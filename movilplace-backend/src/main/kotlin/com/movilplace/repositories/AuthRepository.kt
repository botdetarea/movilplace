package com.movilplace.repositories

import com.movilplace.models.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant

class AuthRepository {
    fun findUserByEmail(correo: String): ResultRow? {
        return transaction {
            UsuariosTable.selectAll().where { UsuariosTable.correo eq correo }.singleOrNull()
        }
    }

    fun findRolesByUserId(usuarioId: Int): List<String> {
        return transaction {
            (UsuarioRolesTable innerJoin RolesTable)
                .select(RolesTable.nombre)
                .where { UsuarioRolesTable.usuarioId eq usuarioId }
                .map { it[RolesTable.nombre] }
        }
    }

    fun createUser(nombre: String, apellido: String, correo: String, contrasenaHash: String, telefono: String?, rolNombre: String): Int {
        return transaction {
            val newUserId = UsuariosTable.insert {
                it[UsuariosTable.nombre] = nombre
                it[UsuariosTable.apellido] = apellido
                it[UsuariosTable.correo] = correo
                it[UsuariosTable.contrasena] = contrasenaHash
                it[UsuariosTable.telefono] = telefono
                it[UsuariosTable.estado] = UserEstado.activo
                it[UsuariosTable.fechaCreacion] = Instant.now()
                it[UsuariosTable.fechaActualizacion] = Instant.now()
            }[UsuariosTable.id]

            val rolId = RolesTable.selectAll().where { RolesTable.nombre eq rolNombre }.singleOrNull()?.let {
                it[RolesTable.id]
            } ?: 3 // Por defecto comprador

            UsuarioRolesTable.insert {
                it[UsuarioRolesTable.usuarioId] = newUserId
                it[UsuarioRolesTable.rolId] = rolId
                it[UsuarioRolesTable.fechaAsignacion] = Instant.now()
            }

            newUserId
        }
    }
}

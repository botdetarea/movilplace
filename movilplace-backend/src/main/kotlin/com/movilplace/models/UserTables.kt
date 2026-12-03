package com.movilplace.models

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp

object RolesTable : Table("roles") {
    val id = integer("id_rol").autoIncrement()
    val nombre = varchar("nombre", 30).uniqueIndex()
    val descripcion = varchar("descripcion", 255).nullable()
    val fechaCreacion = timestamp("fecha_creacion")

    override val primaryKey = PrimaryKey(id)
}

object UsuariosTable : Table("usuarios") {
    val id = integer("id_usuario").autoIncrement()
    val nombre = varchar("nombre", 100)
    val apellido = varchar("apellido", 100)
    val correo = varchar("correo", 150).uniqueIndex()
    val contrasena = varchar("contrasena", 255)
    val telefono = varchar("telefono", 20).nullable()
    val fotoPerfil = varchar("foto_perfil", 500).nullable()
    val estado = enumerationByName("estado", 20, UserEstado::class).default(UserEstado.activo)
    val fechaCreacion = timestamp("fecha_creacion")
    val fechaActualizacion = timestamp("fecha_actualizacion")

    override val primaryKey = PrimaryKey(id)
}

enum class UserEstado {
    activo, inactivo, bloqueado
}

object UsuarioRolesTable : Table("usuario_roles") {
    val usuarioId = integer("id_usuario").references(UsuariosTable.id)
    val rolId = integer("id_rol").references(RolesTable.id)
    val fechaAsignacion = timestamp("fecha_asignacion")

    override val primaryKey = PrimaryKey(usuarioId, rolId)
}

object SesionesTable : Table("sesiones") {
    val id = integer("id_sesion").autoIncrement()
    val usuarioId = integer("id_usuario").references(UsuariosTable.id)
    val tokenHash = varchar("token_hash", 255).uniqueIndex()
    val dispositivo = varchar("dispositivo", 255).nullable()
    val direccionIp = varchar("direccion_ip", 45).nullable()
    val fechaInicio = timestamp("fecha_inicio")
    val fechaExpiracion = timestamp("fecha_expiracion")
    val revocada = bool("revocada").default(false)

    override val primaryKey = PrimaryKey(id)
}

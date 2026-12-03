package com.movilplace.models

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp

object CategoriasTable : Table("categorias") {
    val id = integer("id_categoria").autoIncrement()
    val idPadre = integer("id_categoria_padre").nullable()
    val nombre = varchar("nombre", 100)
    val descripcion = varchar("descripcion", 255).nullable()
    val imagen = varchar("imagen", 500).nullable()
    val estado = varchar("estado", 20).default("activo")
    val fechaCreacion = timestamp("fecha_creacion")

    override val primaryKey = PrimaryKey(id)
}

object MarcasTable : Table("marcas") {
    val id = integer("id_marca").autoIncrement()
    val nombre = varchar("nombre", 100).uniqueIndex()
    val descripcion = varchar("descripcion", 255).nullable()
    val estado = varchar("estado", 20).default("activo")
    val fechaCreacion = timestamp("fecha_creacion")

    override val primaryKey = PrimaryKey(id)
}

object ProductosTable : Table("productos") {
    val id = integer("id_producto").autoIncrement()
    val categoriaId = integer("id_categoria").references(CategoriasTable.id)
    val marcaId = integer("id_marca").references(MarcasTable.id).nullable()
    val nombre = varchar("nombre", 150)
    val presentacion = varchar("presentacion", 100).nullable()
    val contenido = decimal("contenido", 10, 2).nullable()
    val unidadMedida = varchar("unidad_medida", 30).nullable()
    val codigoBarras = varchar("codigo_barras", 50).nullable()
    val descripcion = text("descripcion").nullable()
    val estado = varchar("estado", 20).default("activo")
    val fechaCreacion = timestamp("fecha_creacion")

    override val primaryKey = PrimaryKey(id)
}

object NegociosTable : Table("negocios") {
    val id = integer("id_negocio").autoIncrement()
    val nombre = varchar("nombre", 150)
    val descripcion = text("descripcion").nullable()
    val ruc = varchar("ruc", 11).nullable()
    val telefono = varchar("telefono", 20).nullable()
    val whatsapp = varchar("whatsapp", 20).nullable()
    val correo = varchar("correo", 150).nullable()
    val direccion = varchar("direccion", 255)
    val distrito = varchar("distrito", 100).nullable()
    val ciudad = varchar("ciudad", 100).default("pucallpa")
    val latitud = decimal("latitud", 12, 8).nullable()
    val longitud = decimal("longitud", 12, 8).nullable()
    val foto = varchar("foto", 500).nullable()
    val estado = varchar("estado", 30).default("pendiente")
    val motivoRechazo = text("motivo_rechazo").nullable()
    val fechaCreacion = timestamp("fecha_creacion")

    override val primaryKey = PrimaryKey(id)
}

object NegocioUsuariosTable : Table("negocio_usuarios") {
    val negocioId = integer("id_negocio").references(NegociosTable.id)
    val usuarioId = integer("id_usuario").references(UsuariosTable.id)
    val cargo = varchar("cargo", 50).default("propietario")
    val fechaAsignacion = timestamp("fecha_asignacion")

    override val primaryKey = PrimaryKey(negocioId, usuarioId)
}

object PublicacionesTable : Table("publicaciones") {
    val id = integer("id_publicacion").autoIncrement()
    val negocioId = integer("id_negocio").references(NegociosTable.id)
    val productoId = integer("id_producto").references(ProductosTable.id)
    val precio = decimal("precio", 10, 2)
    val stock = integer("stock").default(0)
    val disponibilidad = varchar("disponibilidad", 30).default("disponible")
    val estado = varchar("estado", 20).default("activo")
    val descripcionAdicional = text("descripcion_adicional").nullable()
    val fechaPublicacion = timestamp("fecha_publicacion")

    override val primaryKey = PrimaryKey(id)
}

object HistorialPreciosTable : Table("historial_precios") {
    val id = integer("id_historial").autoIncrement()
    val idPublicacion = integer("id_publicacion").references(PublicacionesTable.id)
    val precioAnterior = decimal("precio_anterior", 10, 2)
    val precioNuevo = decimal("precio_nuevo", 10, 2)
    val fechaCambio = timestamp("fecha_cambio")

    override val primaryKey = PrimaryKey(id)
}

object ConsultasWhatsappTable : Table("consultas_whatsapp") {
    val id = integer("id_consulta").autoIncrement()
    val usuarioId = integer("id_usuario")
    val publicacionId = integer("id_publicacion").references(PublicacionesTable.id)
    val numeroWhatsapp = varchar("numero_whatsapp", 20)
    val fechaConsulta = timestamp("fecha_consulta")

    override val primaryKey = PrimaryKey(id)
}

object AdministradorLogsTable : Table("administrador_logs") {
    val id = integer("id_log").autoIncrement()
    val adminId = integer("id_usuario").nullable()
    val accion = varchar("accion", 100)
    val modulo = varchar("modulo", 100)
    val descripcion = text("descripcion").nullable()
    val direccionIp = varchar("direccion_ip", 45).nullable()
    val fechaAccion = timestamp("fecha_accion")

    override val primaryKey = PrimaryKey(id)
}

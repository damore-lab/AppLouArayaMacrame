package cl.duoc.louarayamacrame.network

import cl.duoc.louarayamacrame.data.CampanaEntity
import cl.duoc.louarayamacrame.data.ProductoEntity
import cl.duoc.louarayamacrame.data.SolicitudEntity

/*
 * DTOs: objetos que viajan en el JSON entre la app y los microservicios.
 * Los nombres de los campos son iguales a los de las entidades Java del servidor.
 * Todos tienen valores por defecto para que Gson pueda crearlos sin problemas.
 */

data class ProductoDto(
    val id: Int = 0,
    val nombre: String = "",
    val descripcion: String = "",
    val categoria: String = "",
    val material: String = "",
    val dimensiones: String = "",
    val precio: Int = 0,
    val disponible: Boolean = true,
    val imagenUri: String? = null
)

data class CampanaDto(
    val id: Int = 0,
    val titulo: String = "",
    val descripcion: String = "",
    val fecha: String = "",
    val activa: Boolean = true
)

data class SolicitudDto(
    val id: Int = 0,
    val usuarioId: Long = 0,
    val productoId: Int? = null,
    val evento: String = "",
    val medidas: String = "",
    val material: String = "",
    val colores: String = "",
    val fecha: String = "",
    val observaciones: String = "",
    val estado: String = "Pendiente",
    val creado: Long = 0L
)

/** Cuerpo del PATCH /api/solicitudes/{id}/estado */
data class CambioEstadoDto(val estado: String)

// ----- Conversión DTO <-> entidad local (Room) -----

fun ProductoDto.aEntidad() = ProductoEntity(
    id = id, nombre = nombre, descripcion = descripcion, categoria = categoria,
    material = material, dimensiones = dimensiones, precio = precio,
    disponible = disponible, imagenUri = imagenUri
)

fun ProductoEntity.aDto() = ProductoDto(
    id = id, nombre = nombre, descripcion = descripcion, categoria = categoria,
    material = material, dimensiones = dimensiones, precio = precio,
    disponible = disponible, imagenUri = imagenUri
)

fun CampanaDto.aEntidad() = CampanaEntity(
    id = id, titulo = titulo, descripcion = descripcion, fecha = fecha, activa = activa
)

fun CampanaEntity.aDto() = CampanaDto(
    id = id, titulo = titulo, descripcion = descripcion, fecha = fecha, activa = activa
)

fun SolicitudDto.aEntidad() = SolicitudEntity(
    id = id, usuarioId = usuarioId, productoId = productoId, evento = evento,
    medidas = medidas, material = material, colores = colores, fecha = fecha,
    observaciones = observaciones, estado = estado, creado = creado
)

fun SolicitudEntity.aDto() = SolicitudDto(
    id = id, usuarioId = usuarioId, productoId = productoId, evento = evento,
    medidas = medidas, material = material, colores = colores, fecha = fecha,
    observaciones = observaciones, estado = estado, creado = creado
)

data class AltaSolicitud(val productoId: Int?, val evento: String, val medidas: String, val material: String,
                         val colores: String, val fecha: String, val observaciones: String)

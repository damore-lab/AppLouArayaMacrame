package cl.duoc.louarayamacrame.repository

import cl.duoc.louarayamacrame.data.CampanaEntity
import cl.duoc.louarayamacrame.data.ComercioDao
import cl.duoc.louarayamacrame.data.FavoritoEntity
import cl.duoc.louarayamacrame.data.ProductoEntity
import cl.duoc.louarayamacrame.data.SolicitudEntity
import cl.duoc.louarayamacrame.network.AltaSolicitud
import cl.duoc.louarayamacrame.network.CambioEstadoDto
import cl.duoc.louarayamacrame.network.CatalogoApi
import cl.duoc.louarayamacrame.network.SolicitudesApi
import cl.duoc.louarayamacrame.network.aDto
import cl.duoc.louarayamacrame.network.aEntidad
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

/**
 * Único punto de acceso a los datos del comercio.
 *
 * - La verdad está en los microservicios (Spring Boot + H2): toda escritura va primero al servidor.
 * - Room guarda una copia local (caché) para que la app muestre datos aunque no haya conexión.
 * - Los favoritos son personales de cada teléfono y solo viven en Room.
 *
 * Si el servidor falla, las funciones lanzan la excepción y NO tocan la copia local,
 * así lo que se ve en la app siempre coincide con lo que realmente se guardó.
 */
class ComercioRepository(
    private val dao: ComercioDao,
    private val catalogoApi: CatalogoApi,
    private val solicitudesApi: SolicitudesApi
) {
    private val cambiosCatalogo = Mutex()

    // ----- Lectura (siempre desde la copia local, que se actualiza al sincronizar) -----
    fun productos(): Flow<List<ProductoEntity>> = dao.productos()
    fun campanas(): Flow<List<CampanaEntity>> = dao.campanas()
    fun favoritos(usuarioId: Long): Flow<List<FavoritoEntity>> = dao.favoritos(usuarioId)
    fun solicitudes(usuarioId: Long, admin: Boolean): Flow<List<SolicitudEntity>> =
        if (admin) dao.todasSolicitudes() else dao.misSolicitudes(usuarioId)

    // ----- Sincronización: servidor -> Room -----
    suspend fun sincronizarCatalogo(admin: Boolean = false) = cambiosCatalogo.withLock {
        val productos = catalogoApi.productos().map { it.aEntidad() }
        val campanas = (if (admin) catalogoApi.campanasAdmin() else catalogoApi.campanas()).map { it.aEntidad() }
        dao.reemplazarProductos(productos)
        if (admin) dao.reemplazarCampanas(campanas) else dao.reemplazarActivas(campanas)
    }

    suspend fun sincronizarSolicitudes(usuarioId: Long, admin: Boolean) {
        val remotas = if (admin) solicitudesApi.solicitudes() else solicitudesApi.mias()
        val filas = remotas.map { it.aEntidad() }
        if (admin) dao.reemplazarSolicitudes(filas) else dao.reemplazarPropias(usuarioId, filas)
    }

    // ----- Productos (CRUD) -----
    suspend fun guardarProducto(producto: ProductoEntity): Int = cambiosCatalogo.withLock {
        val respuesta = if (producto.id == 0) {
            catalogoApi.crearProducto(producto.aDto())
        } else {
            catalogoApi.editarProducto(producto.id, producto.aDto())
        }
        dao.guardarProductoLocal(respuesta.aEntidad())
        respuesta.id
    }

    suspend fun guardarImagen(productoId: Int, foto: File) = cambiosCatalogo.withLock {
        val parte = MultipartBody.Part.createFormData("archivo", "producto.jpg", foto.asRequestBody("image/jpeg".toMediaType()))
        dao.guardarProductoLocal(catalogoApi.guardarImagen(productoId, parte).aEntidad())
    }

    suspend fun eliminarProducto(productoId: Int) = cambiosCatalogo.withLock {
        catalogoApi.eliminarProducto(productoId)
        dao.eliminarProductoCompleto(productoId)
    }

    // ----- Campañas -----
    suspend fun guardarCampana(campana: CampanaEntity) {
        val respuesta = if (campana.id == 0) {
            catalogoApi.crearCampana(campana.aDto())
        } else {
            catalogoApi.editarCampana(campana.id, campana.aDto())
        }
        dao.guardarCampanaLocal(respuesta.aEntidad())
    }

    // ----- Solicitudes -----
    suspend fun crearSolicitud(solicitud: SolicitudEntity) {
        val respuesta = solicitudesApi.crearSolicitud(solicitud.run {
            AltaSolicitud(productoId, evento, medidas, material, colores, fecha, observaciones)
        })
        dao.guardarSolicitudLocal(respuesta.aEntidad())
    }

    suspend fun cambiarEstado(id: Int, estado: String) {
        val respuesta = solicitudesApi.cambiarEstado(id, CambioEstadoDto(estado))
        dao.guardarSolicitudLocal(respuesta.aEntidad())
    }

    // ----- Favoritos (solo locales) -----
    suspend fun alternarFavorito(usuarioId: Long, productoId: Int, esFavorito: Boolean) {
        if (esFavorito) dao.quitarFavorito(usuarioId, productoId)
        else dao.agregarFavorito(FavoritoEntity(usuarioId, productoId))
    }
}

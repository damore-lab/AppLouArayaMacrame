package cl.duoc.louarayamacrame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.louarayamacrame.data.*
import cl.duoc.louarayamacrame.network.mensajeDeError
import cl.duoc.louarayamacrame.repository.ComercioRepository
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/* revisar start
        Punto 8: separar catálogo, formularios, solicitudes y campañas por responsabilidad,
        compartir repositorios locales y exponer StateFlow de solo lectura.
        Puntos 1 y 5: recibir una sesión restaurada, limpiar datos al cerrar sesión
        y verificar usuario y rol dentro de las operaciones, no solo en las pantallas.
        Puntos 12, 14, 16 y 17: crear los componentes de lógica que faltan para
        colecciones, avisos, eventos e historial QR; todos con persistencia local.
 */
/**
 * ViewModel del comercio (catálogo, favoritos, solicitudes y campañas).
 * Ya no habla con Room directamente: usa [ComercioRepository], que guarda en los
 * microservicios Spring Boot y deja una copia local para mostrar sin conexión.
 */
class ComercioViewModel : ViewModel() {
    private var repositorio: ComercioRepository? = null
    private val _mensaje = MutableStateFlow("")
    val mensaje = _mensaje.asStateFlow()
    val productos = MutableStateFlow<List<ProductoEntity>>(emptyList())
    val campanas = MutableStateFlow<List<CampanaEntity>>(emptyList())
    val solicitudes = MutableStateFlow<List<SolicitudEntity>>(emptyList())
    val favoritos = MutableStateFlow<Set<Int>>(emptySet())
    private val _sincronizando = MutableStateFlow(false)
    val sincronizando: StateFlow<Boolean> = _sincronizando.asStateFlow()
    private val _guardando = MutableStateFlow(false)
    val guardando: StateFlow<Boolean> = _guardando.asStateFlow()
    private var usuarioActual = -1L
    private var esAdmin = false
    private var favoritosJob: Job? = null
    private var solicitudesJob: Job? = null

    /** Versión que recibe el repositorio ya armado (también la usan las pruebas unitarias). */
    fun configurarRepositorio(repo: ComercioRepository, usuarioId: Long, admin: Boolean) {
        if (repositorio == null) {
            repositorio = repo
            viewModelScope.launch { repo.productos().collect { productos.value = it } }
            viewModelScope.launch { repo.campanas().collect { campanas.value = if (admin) it else it.filter { c -> c.activa } } }
        }
        val cambioUsuario = usuarioActual != usuarioId
        if (cambioUsuario) {
            usuarioActual = usuarioId
            esAdmin = admin
            favoritosJob?.cancel()
            solicitudesJob?.cancel()
            favoritos.value = emptySet()
            solicitudes.value = emptyList()
            favoritosJob = viewModelScope.launch {
                repo.favoritos(usuarioId)
                    .collect { favoritos.value = it.map { f -> f.productoId }.toSet() }
            }
            solicitudesJob = viewModelScope.launch {
                repo.solicitudes(usuarioId, admin).collect { solicitudes.value = it }
            }
            sincronizar()
        }
    }

    /** Pide al servidor los datos más recientes y los copia en Room. */
    fun sincronizar() {
        val repo = repositorio ?: return
        viewModelScope.launch {
            _sincronizando.value = true
            try {
                repo.sincronizarCatalogo(esAdmin)
                repo.sincronizarSolicitudes(usuarioActual, esAdmin)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _mensaje.value = mensajeDeError(e) + ". Se muestran los datos guardados en el teléfono."
            } finally {
                _sincronizando.value = false
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = ""
    }

    fun favorito(usuarioId: Long, productoId: Int) = ejecutar {
        repositorio?.alternarFavorito(usuarioId, productoId, favoritos.value.contains(productoId))
    }

    /* revisar start
            Puntos 2, 3 y 5: publicar estado de guardado y un resultado de éxito o error,
            bloquear operaciones repetidas y comprobar permisos antes de escribir.
            Punto 4: desactivar sin confundir con trabajo a pedido; impedir que una
            eliminación deje solicitudes sin información histórica del producto.
            Puntos 13, 14 y 18: validar vigencia y transiciones de estado y generar
            avisos locales por usuario dentro de una operación coherente en Room.
     */
    fun guardarProducto(item: ProductoEntity, onGuardado: () -> Unit = {}) =
        guardar("Producto guardado correctamente", onGuardado) { it.guardarProducto(item) }

    fun guardarProductoConFoto(
        item: ProductoEntity,
        foto: File,
        onProductoGuardado: (Int) -> Unit,
        onTerminado: () -> Unit
    ) {
        var productoGuardado = false
        guardar("Producto y foto guardados", onTerminado, mensajeFallo = { error ->
            val contexto = if (productoGuardado) "Producto guardado, foto pendiente" else "No se pudo guardar el producto"
            "$contexto. ${mensajeDeError(error)}"
        }) { repo ->
            val id = repo.guardarProducto(item)
            productoGuardado = true
            onProductoGuardado(id)
            repo.guardarImagen(id, foto)
        }
    }

    fun eliminarProducto(productoId: Int, onEliminado: () -> Unit = {}) {
        if (productoId <= 0) return
        guardar("Producto eliminado correctamente", onEliminado) { it.eliminarProducto(productoId) }
    }

    fun solicitar(item: SolicitudEntity, onGuardado: () -> Unit = {}) =
        guardar("Solicitud enviada correctamente", onGuardado) { it.crearSolicitud(item) }

    fun cambiarEstado(id: Int, estado: String) =
        guardar("Estado actualizado", {}) { it.cambiarEstado(id, estado) }

    fun guardarCampana(item: CampanaEntity, onGuardado: () -> Unit = {}) =
        guardar("Campaña guardada", onGuardado) { it.guardarCampana(item) }

    /** Confirma a la pantalla solo después de guardar en el servidor y en Room. */
    private fun guardar(
        mensajeExito: String,
        onGuardado: () -> Unit,
        mensajeFallo: (Exception) -> String = { "No se pudo completar la operación: " + mensajeDeError(it) },
        accion: suspend (ComercioRepository) -> Unit
    ) {
        val repo = repositorio ?: return
        if (!_guardando.compareAndSet(expect = false, update = true)) return
        _mensaje.value = ""
        viewModelScope.launch {
            val exito = try {
                accion(repo)
                _mensaje.value = mensajeExito
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _mensaje.value = mensajeFallo(e)
                false
            } finally {
                _guardando.value = false
            }
            if (exito) onGuardado()
        }
    }

    //revisar end

    /* revisar start
            Puntos 2 y 3: propagar el resultado de la operación al formulario y liberar
            el estado de guardado incluso ante error. No anunciar éxito si el DAO
            todavía no está disponible o si no se realizó ninguna escritura.
     */
    private fun ejecutar(accion: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                accion()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _mensaje.value = "No se pudo completar la operación: " + mensajeDeError(e)
            }
        }
    }
    //revisar end
}
//revisar end

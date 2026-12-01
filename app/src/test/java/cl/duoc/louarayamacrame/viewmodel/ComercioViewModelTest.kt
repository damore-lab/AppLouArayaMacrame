package cl.duoc.louarayamacrame.viewmodel

import cl.duoc.louarayamacrame.data.CampanaEntity
import cl.duoc.louarayamacrame.data.FavoritoEntity
import cl.duoc.louarayamacrame.data.ProductoEntity
import cl.duoc.louarayamacrame.data.SolicitudEntity
import cl.duoc.louarayamacrame.repository.ComercioRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

/** Pruebas del ViewModel principal. El repositorio se simula con MockK. */
@OptIn(ExperimentalCoroutinesApi::class)
class ComercioViewModelTest {
    private val repo = mockk<ComercioRepository>(relaxed = true)
    private lateinit var vm: ComercioViewModel

    private val tapiz = ProductoEntity(
        id = 5, nombre = "Tapiz", descripcion = "Tapiz", categoria = "Interiores",
        material = "Algodón", dimensiones = "90 x 70 cm", precio = 65000
    )
    private val solicitud = SolicitudEntity(
        id = 1, usuarioId = 1, productoId = 5, evento = "Matrimonio", medidas = "100 x 100 cm",
        material = "Algodón", colores = "Crema", fecha = "20/12/2030", observaciones = ""
    )

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { repo.productos() } returns flowOf(listOf(tapiz))
        every { repo.campanas() } returns flowOf(listOf(CampanaEntity(1, "Colección", "Desc", "Hoy", true)))
        every { repo.favoritos(any()) } returns flowOf(listOf(FavoritoEntity(1, 5)))
        every { repo.solicitudes(any(), any()) } returns flowOf(listOf(solicitud))
        vm = ComercioViewModel()
    }

    @After
    fun limpiar() = Dispatchers.resetMain()

    @Test
    fun configurarCargaLosDatosDesdeElRepositorioYSincroniza() {
        vm.configurarRepositorio(repo, usuarioId = 1, admin = false)
        assertEquals(listOf(tapiz), vm.productos.value)
        assertEquals(1, vm.campanas.value.size)
        assertEquals(setOf(5), vm.favoritos.value)
        assertEquals(listOf(solicitud), vm.solicitudes.value)
        coVerify { repo.sincronizarCatalogo() }
        coVerify { repo.sincronizarSolicitudes(1, false) }
        assertFalse(vm.sincronizando.value)
    }

    @Test
    fun cambiarDeUsuarioVuelveASincronizarSusSolicitudes() {
        vm.configurarRepositorio(repo, 1, false)
        vm.configurarRepositorio(repo, 2, true)
        coVerify { repo.sincronizarSolicitudes(2, true) }
    }

    @Test
    fun siElServidorNoResponde_muestraMensajeYConservaLaCopiaLocal() {
        coEvery { repo.sincronizarCatalogo() } throws IOException("sin red")
        vm.configurarRepositorio(repo, 1, false)
        assertTrue(vm.mensaje.value.contains("Sin conexión"))
        assertEquals(listOf(tapiz), vm.productos.value)
        assertFalse(vm.sincronizando.value)
    }

    @Test
    fun guardarProductoInformaExito() {
        vm.configurarRepositorio(repo, 1, true)
        vm.guardarProducto(tapiz)
        coVerify { repo.guardarProducto(tapiz) }
        assertEquals("Producto guardado correctamente", vm.mensaje.value)
    }

    @Test
    fun guardarProductoInformaErrorSiFallaElServidor() {
        coEvery { repo.guardarProducto(any()) } throws IOException("sin red")
        vm.configurarRepositorio(repo, 1, true)
        vm.guardarProducto(tapiz)
        assertTrue(vm.mensaje.value.startsWith("No se pudo completar la operación"))
    }

    @Test
    fun eliminarProductoValidoLlamaAlRepositorio() {
        vm.configurarRepositorio(repo, 1, true)
        var eliminado = false
        vm.eliminarProducto(5) { eliminado = true }
        coVerify { repo.eliminarProducto(5) }
        assertEquals("Producto eliminado correctamente", vm.mensaje.value)
        assertTrue(eliminado)
        assertFalse(vm.guardando.value)
    }

    @Test
    fun eliminarProductoConIdInvalidoNoHaceNada() {
        vm.configurarRepositorio(repo, 1, true)
        vm.eliminarProducto(0)
        coVerify(exactly = 0) { repo.eliminarProducto(any()) }
    }

    @Test
    fun solicitarEnviaLaCotizacion() {
        vm.configurarRepositorio(repo, 1, false)
        vm.solicitar(solicitud)
        coVerify { repo.crearSolicitud(solicitud) }
        assertEquals("Solicitud enviada correctamente", vm.mensaje.value)
    }

    @Test
    fun cambiarEstadoActualizaLaSolicitud() {
        vm.configurarRepositorio(repo, 1, true)
        vm.cambiarEstado(1, "Confirmado")
        coVerify { repo.cambiarEstado(1, "Confirmado") }
        assertEquals("Estado actualizado", vm.mensaje.value)
    }

    @Test
    fun guardarCampanaInformaExito() {
        vm.configurarRepositorio(repo, 1, true)
        var guardada = false
        vm.guardarCampana(CampanaEntity(0, "Nueva", "Desc", "Hoy", true)) { guardada = true }
        assertEquals("Campaña guardada", vm.mensaje.value)
        assertTrue(guardada)
        assertFalse(vm.guardando.value)
    }

    @Test
    fun favoritoQuitaSiYaEraFavoritoYAgregaSiNo() {
        vm.configurarRepositorio(repo, 1, false)
        vm.favorito(1, 5)
        coVerify { repo.alternarFavorito(1, 5, true) }
        vm.favorito(1, 9)
        coVerify { repo.alternarFavorito(1, 9, false) }
    }

    @Test
    fun limpiarMensajeVaciaElTexto() {
        vm.configurarRepositorio(repo, 1, true)
        vm.guardarProducto(tapiz)
        vm.limpiarMensaje()
        assertEquals("", vm.mensaje.value)
    }

    @Test
    fun sinRepositorioConfiguradoNoSeAnunciaExito() {
        var confirmado = false
        vm.guardarProducto(tapiz) { confirmado = true }
        vm.solicitar(solicitud) { confirmado = true }
        vm.sincronizar()
        assertEquals("", vm.mensaje.value)
        assertFalse(confirmado)
        assertFalse(vm.guardando.value)
    }

    @Test
    fun solicitudEsperaLaRespuestaYBloqueaEnviosDuplicados() = runTest {
        val respuesta = CompletableDeferred<Unit>()
        coEvery { repo.crearSolicitud(any()) } coAnswers { respuesta.await() }
        vm.configurarRepositorio(repo, 1, false)
        var confirmaciones = 0

        vm.solicitar(solicitud) { confirmaciones++ }
        assertTrue(vm.guardando.value)
        assertEquals(0, confirmaciones)
        assertEquals("", vm.mensaje.value)

        vm.solicitar(solicitud) { confirmaciones++ }
        coVerify(exactly = 1) { repo.crearSolicitud(solicitud) }

        respuesta.complete(Unit)
        runCurrent()
        assertEquals(1, confirmaciones)
        assertFalse(vm.guardando.value)
        assertEquals("Solicitud enviada correctamente", vm.mensaje.value)
    }

    @Test
    fun errorNoCierraElFormularioYPermiteReintentarElGuardado() {
        coEvery { repo.guardarProducto(any()) } throws IOException("sin red")
        vm.configurarRepositorio(repo, 1, true)
        var cerrado = false

        vm.guardarProducto(tapiz) { cerrado = true }
        assertFalse(cerrado)
        assertFalse(vm.guardando.value)
        assertTrue(vm.mensaje.value.startsWith("No se pudo completar la operación"))

        coEvery { repo.guardarProducto(any()) } returns tapiz.id
        vm.guardarProducto(tapiz) { cerrado = true }
        assertTrue(cerrado)
        assertFalse(vm.guardando.value)
        coVerify(exactly = 2) { repo.guardarProducto(tapiz) }
    }

    @Test
    fun cancelarElGuardadoLiberaElBloqueoSinConfirmarExito() {
        coEvery { repo.guardarProducto(any()) } throws CancellationException()
        vm.configurarRepositorio(repo, 1, true)
        var confirmado = false

        vm.guardarProducto(tapiz) { confirmado = true }
        assertFalse(confirmado)
        assertFalse(vm.guardando.value)
        assertEquals("", vm.mensaje.value)
    }
    @Test
    fun fotoFallidaConservaIdYPermiteReintentarSobreElMismoProducto() {
        val foto = java.io.File("foto.jpg")
        val nuevo = tapiz.copy(id = 0)
        coEvery { repo.guardarProducto(any()) } returns tapiz.id
        coEvery { repo.guardarImagen(tapiz.id, foto) } throws IOException("sin red")
        vm.configurarRepositorio(repo, 1, true)
        var idGuardado: Int? = null
        var cerrado = false

        vm.guardarProductoConFoto(nuevo, foto, { idGuardado = it }, { cerrado = true })
        assertEquals(tapiz.id, idGuardado)
        assertTrue(vm.mensaje.value.startsWith("Producto guardado, foto pendiente"))
        assertFalse(cerrado)

        coEvery { repo.guardarImagen(tapiz.id, foto) } returns Unit
        vm.guardarProductoConFoto(nuevo.copy(id = checkNotNull(idGuardado)), foto, {}, { cerrado = true })
        coVerify(exactly = 1) { repo.guardarProducto(nuevo) }
        coVerify { repo.guardarProducto(nuevo.copy(id = tapiz.id)) }
        assertTrue(cerrado)
    }

}

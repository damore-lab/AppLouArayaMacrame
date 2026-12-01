package cl.duoc.louarayamacrame.repository

import cl.duoc.louarayamacrame.data.CampanaEntity
import cl.duoc.louarayamacrame.data.ComercioDao
import cl.duoc.louarayamacrame.data.FavoritoEntity
import cl.duoc.louarayamacrame.data.ProductoEntity
import cl.duoc.louarayamacrame.data.SolicitudEntity
import cl.duoc.louarayamacrame.network.CambioEstadoDto
import cl.duoc.louarayamacrame.network.CampanaDto
import cl.duoc.louarayamacrame.network.CatalogoApi
import cl.duoc.louarayamacrame.network.ProductoDto
import cl.duoc.louarayamacrame.network.SolicitudDto
import cl.duoc.louarayamacrame.network.SolicitudesApi
import cl.duoc.louarayamacrame.network.aDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

/**
 * Se prueba la lógica del repositorio. Se simulan (mock) el DAO de Room y las APIs de Retrofit
 * para no necesitar base de datos real ni servidores encendidos.
 */
class ComercioRepositoryTest {
    private val dao = mockk<ComercioDao>(relaxed = true)
    private val catalogo = mockk<CatalogoApi>()
    private val solicitudesApi = mockk<SolicitudesApi>()
    private val repo = ComercioRepository(dao, catalogo, solicitudesApi)

    private fun producto(id: Int = 0) = ProductoEntity(
        id = id, nombre = "Tapiz", descripcion = "Tapiz de prueba", categoria = "Interiores",
        material = "Algodón", dimensiones = "90 x 70 cm", precio = 65000
    )

    private fun solicitud(id: Int = 0) = SolicitudEntity(
        id = id, usuarioId = 2, productoId = 1, evento = "Matrimonio", medidas = "200 x 100 cm",
        material = "Algodón", colores = "Crema", fecha = "20/12/2030", observaciones = ""
    )

    @Test
    fun sincronizarCatalogoReemplazaLaCopiaLocal() = runTest {
        coEvery { catalogo.productos() } returns listOf(producto(1).aDto())
        coEvery { catalogo.campanas() } returns listOf(CampanaDto(1, "Colección", "Detalle", "Todo el año", true))
        repo.sincronizarCatalogo()
        coVerify { dao.reemplazarProductos(listOf(producto(1))) }
        coVerify { dao.reemplazarActivas(listOf(CampanaEntity(1, "Colección", "Detalle", "Todo el año", true))) }
    }

    @Test
    fun sincronizarSolicitudesDeAdminPideTodas() = runTest {
        val remota = solicitud(1).copy(creado = 1234L)
        coEvery { solicitudesApi.solicitudes() } returns listOf(remota.aDto())
        repo.sincronizarSolicitudes(usuarioId = 9, admin = true)
        coVerify { solicitudesApi.solicitudes() }
        coVerify { dao.reemplazarSolicitudes(listOf(remota)) }
    }

    @Test
    fun sincronizarSolicitudesDeClientePideSoloLasSuyas() = runTest {
        coEvery { solicitudesApi.mias() } returns emptyList()
        repo.sincronizarSolicitudes(usuarioId = 7, admin = false)
        coVerify { solicitudesApi.mias() }
        coVerify { dao.reemplazarPropias(7, emptyList()) }
        coVerify(exactly = 0) { dao.reemplazarSolicitudes(any()) }
    }

    @Test
    fun sincronizarSinConexionLanzaErrorYNoTocaRoom() = runTest {
        coEvery { catalogo.productos() } throws IOException("sin red")
        try {
            repo.sincronizarCatalogo()
            fail("Debía lanzar IOException")
        } catch (e: IOException) {
            coVerify(exactly = 0) { dao.reemplazarProductos(any()) }
        }
    }

    @Test
    fun guardarProductoNuevoUsaPostYGuardaLaRespuestaConIdDelServidor() = runTest {
        coEvery { catalogo.crearProducto(any()) } returns producto(15).aDto()
        repo.guardarProducto(producto(0))
        coVerify { catalogo.crearProducto(producto(0).aDto()) }
        coVerify { dao.guardarProductoLocal(producto(15)) }
    }

    @Test
    fun guardarProductoExistenteUsaPut() = runTest {
        coEvery { catalogo.editarProducto(3, any()) } returns producto(3).aDto()
        repo.guardarProducto(producto(3))
        coVerify { catalogo.editarProducto(3, producto(3).aDto()) }
        coVerify { dao.guardarProductoLocal(producto(3)) }
    }

    @Test
    fun siElServidorFallaNoSeGuardaNadaLocal() = runTest {
        coEvery { catalogo.crearProducto(any()) } throws IOException("sin red")
        try {
            repo.guardarProducto(producto(0))
            fail("Debía lanzar IOException")
        } catch (e: IOException) {
            coVerify(exactly = 0) { dao.guardarProductoLocal(any()) }
        }
    }

    @Test
    fun eliminarProductoBorraEnServidorYLuegoEnRoom() = runTest {
        coEvery { catalogo.eliminarProducto(4) } returns Unit
        repo.eliminarProducto(4)
        coVerify { catalogo.eliminarProducto(4) }
        coVerify { dao.eliminarProductoCompleto(4) }
    }

    @Test
    fun guardarCampanaNuevaYExistente() = runTest {
        val nueva = CampanaEntity(0, "Nueva", "Desc", "Hoy", true)
        coEvery { catalogo.crearCampana(any()) } returns CampanaDto(8, "Nueva", "Desc", "Hoy", true)
        repo.guardarCampana(nueva)
        coVerify { dao.guardarCampanaLocal(CampanaEntity(8, "Nueva", "Desc", "Hoy", true)) }

        val existente = CampanaEntity(8, "Editada", "Desc", "Hoy", false)
        coEvery { catalogo.editarCampana(8, any()) } returns existente.aDto()
        repo.guardarCampana(existente)
        coVerify { catalogo.editarCampana(8, existente.aDto()) }
        coVerify { dao.guardarCampanaLocal(existente) }
    }

    @Test
    fun crearSolicitudGuardaLaRespuestaDelServidor() = runTest {
        val respuesta = solicitud(21).copy(estado = "Pendiente", creado = 1234L)
        coEvery { solicitudesApi.crearSolicitud(any()) } returns respuesta.aDto()
        repo.crearSolicitud(solicitud(0))
        coVerify { dao.guardarSolicitudLocal(respuesta) }
    }

    @Test
    fun cambiarEstadoEnviaElNuevoEstado() = runTest {
        val actualizada = solicitud(5).copy(estado = "Confirmado")
        coEvery { solicitudesApi.cambiarEstado(5, CambioEstadoDto("Confirmado")) } returns actualizada.aDto()
        repo.cambiarEstado(5, "Confirmado")
        coVerify { dao.guardarSolicitudLocal(actualizada) }
    }

    @Test
    fun alternarFavoritoAgregaOQuita() = runTest {
        repo.alternarFavorito(1, 10, esFavorito = false)
        coVerify { dao.agregarFavorito(FavoritoEntity(1, 10)) }
        repo.alternarFavorito(1, 10, esFavorito = true)
        coVerify { dao.quitarFavorito(1, 10) }
    }

    @Test
    fun solicitudesEligeLaConsultaSegunElRol() = runTest {
        every { dao.todasSolicitudes() } returns flowOf(listOf(solicitud(1), solicitud(2)))
        every { dao.misSolicitudes(3) } returns flowOf(listOf(solicitud(1)))
        assertEquals(2, repo.solicitudes(3, admin = true).first().size)
        assertEquals(1, repo.solicitudes(3, admin = false).first().size)
    }

    @Test
    fun lecturasVienenDeRoom() = runTest {
        every { dao.productos() } returns flowOf(listOf(producto(1)))
        every { dao.campanas() } returns flowOf(emptyList())
        every { dao.favoritos(1) } returns flowOf(listOf(FavoritoEntity(1, 1)))
        assertEquals(1, repo.productos().first().size)
        assertTrue(repo.campanas().first().isEmpty())
        assertEquals(1, repo.favoritos(1).first().size)
    }
    @Test
    fun subidaEnviaMultipartYActualizaLaReferenciaLocal() = runTest {
        val foto = java.io.File("foto.jpg")
        val actualizado = producto(15).copy(imagenUri = "/api/productos/15/imagen?v=nueva")
        coEvery { catalogo.guardarImagen(15, any()) } returns actualizado.aDto()
        repo.guardarImagen(15, foto)
        coVerify {
            catalogo.guardarImagen(15, match {
                it.headers?.get("Content-Disposition")?.contains("name=\"archivo\"") == true &&
                    it.body.contentType().toString() == "image/jpeg"
            })
        }
        coVerify { dao.guardarProductoLocal(actualizado) }
    }

}

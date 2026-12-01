package cl.duoc.louarayamacrame.repository

import cl.duoc.louarayamacrame.network.ClimaActual
import cl.duoc.louarayamacrame.network.ClimaApi
import cl.duoc.louarayamacrame.network.RespuestaClima
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class ClimaRepositoryTest {
    private val api = mockk<ClimaApi>()
    private val repo = ClimaRepository(api)

    @Test
    fun traduceLaRespuestaDeLaApiExterna() = runTest {
        coEvery { api.climaActual(any(), any(), any(), any()) } returns
                RespuestaClima(ClimaActual(temperatura = 18.4, codigo = 3, viento = 11.0))
        val clima = repo.obtener(-33.44, -70.64)
        assertEquals(18.4, clima.temperatura, 0.001)
        assertEquals("Nublado", clima.descripcion)
        assertEquals(11.0, clima.viento, 0.001)
    }

    @Test
    fun respuestaSinDatosActualesLanzaError() = runTest {
        coEvery { api.climaActual(any(), any(), any(), any()) } returns RespuestaClima(null)
        try {
            repo.obtener(0.0, 0.0)
            fail("Debía lanzar IllegalStateException")
        } catch (e: IllegalStateException) {
            assertEquals("Respuesta de clima vacía", e.message)
        }
    }

    @Test
    fun descripcionesDeCodigosWmo() {
        assertEquals("Despejado", ClimaRepository.descripcionClima(0))
        assertEquals("Mayormente despejado", ClimaRepository.descripcionClima(2))
        assertEquals("Nublado", ClimaRepository.descripcionClima(3))
        assertEquals("Niebla", ClimaRepository.descripcionClima(45))
        assertEquals("Llovizna", ClimaRepository.descripcionClima(53))
        assertEquals("Lluvia", ClimaRepository.descripcionClima(63))
        assertEquals("Nieve", ClimaRepository.descripcionClima(73))
        assertEquals("Chubascos", ClimaRepository.descripcionClima(81))
        assertEquals("Tormenta", ClimaRepository.descripcionClima(95))
        assertEquals("Sin datos", ClimaRepository.descripcionClima(1234))
    }
}

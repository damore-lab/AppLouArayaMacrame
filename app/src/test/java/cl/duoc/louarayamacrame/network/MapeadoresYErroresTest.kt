package cl.duoc.louarayamacrame.network

import cl.duoc.louarayamacrame.data.CampanaEntity
import cl.duoc.louarayamacrame.data.ProductoEntity
import cl.duoc.louarayamacrame.data.SolicitudEntity
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class MapeadoresYErroresTest {

    @Test
    fun productoIdaYVueltaNoPierdeDatos() {
        val entidad = ProductoEntity(
            3, "Tapiz", "Desc", "Interiores", "Algodón", "90 x 70 cm", 65000, false, "content://foto"
        )
        assertEquals(entidad, entidad.aDto().aEntidad())
    }

    @Test
    fun campanaIdaYVueltaNoPierdeDatos() {
        val entidad = CampanaEntity(2, "Titulo", "Desc", "Hoy", false)
        assertEquals(entidad, entidad.aDto().aEntidad())
    }

    @Test
    fun solicitudIdaYVueltaNoPierdeDatos() {
        val entidad = SolicitudEntity(
            4, 2, null, "Evento", "Medidas", "Material", "Colores", "20/12/2030", "Obs", "Confirmado", 99L
        )
        assertEquals(entidad, entidad.aDto().aEntidad())
    }

    @Test
    fun valoresPorDefectoDeLosDtos() {
        assertEquals("Pendiente", SolicitudDto().estado)
        assertTrue(ProductoDto().disponible)
        assertTrue(CampanaDto().activa)
    }

    private fun http(codigo: Int) =
        HttpException(Response.error<Any>(codigo, "".toResponseBody("text/plain".toMediaType())))

    @Test
    fun mensajesSegunElTipoDeError() {
        assertEquals("El servidor rechazó los datos enviados", mensajeDeError(http(400)))
        assertEquals("El registro ya no existe en el servidor", mensajeDeError(http(404)))
        assertEquals("El servidor respondió con un error (500)", mensajeDeError(http(500)))
        assertTrue(mensajeDeError(IOException("x")).startsWith("Sin conexión"))
        assertEquals("No se pudo completar la operación", mensajeDeError(IllegalStateException()))
    }
}

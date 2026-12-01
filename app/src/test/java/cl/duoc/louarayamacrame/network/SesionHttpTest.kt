package cl.duoc.louarayamacrame.network

import cl.duoc.louarayamacrame.data.SesionStore
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class SesionHttpTest {
    private val sesion = Sesion("prueba", "2099-01-01T00:00:00Z", Perfil(1, "Ana", "ana", "ana@lou.demo", "CLIENTE"))
    private val estado = MutableStateFlow<Sesion?>(sesion)
    private val store = mockk<SesionStore>(relaxed = true).also { every { it.sesion } returns estado }

    private fun consultar(codigo: Int) {
        val cliente = RedModulo.autenticado(sesion, store).newBuilder().addInterceptor { cadena ->
            assertEquals("Bearer prueba", cadena.request().header("Authorization"))
            Response.Builder().request(cadena.request()).protocol(Protocol.HTTP_1_1)
                .code(codigo).message("test").body("".toResponseBody()).build()
        }.build()
        cliente.newCall(Request.Builder().url(ConfiguracionRed.URL_CATALOGO).build()).execute().close()
    }

    @Test fun respuesta401InvalidaSoloElTokenEnviado() {
        consultar(401)
        verify { store.cerrar(sesion.token) }
    }

    @Test fun respuesta403ConservaLaSesion() {
        consultar(403)
        verify(exactly = 0) { store.cerrar(any()) }
    }

    @Test(expected = IOException::class)
    fun peticionPendienteDeCuentaAnteriorSeCancela() {
        estado.value = sesion.copy(token = "otra")
        consultar(200)
    }
}

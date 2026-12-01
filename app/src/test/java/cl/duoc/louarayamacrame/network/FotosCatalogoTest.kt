package cl.duoc.louarayamacrame.network

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.test.runTest
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import java.io.IOException

class FotosCatalogoTest {
    private val origen = "http://catalogo.test:8081/".toHttpUrl()
    private val ruta = "/api/productos/15/imagen?v=15e06dce-7e7e-4eee-949f-344d07908756.jpg"

    @Test
    fun rechazaRutasDeEquipoYDeOtrosServidores() = runTest {
        val fotos = FotosCatalogo(origen, OkHttpClient.Builder().addInterceptor {
            error("Una ruta inválida no debe iniciar una descarga")
        }.build())
        assertNull(fotos.cargar(null, null))
        assertNull(fotos.cargar("/data/user/foto.jpg", null))
        assertNull(fotos.cargar("https://externo.test$ruta", null))
    }

    @Test
    fun descargaSoloDelCatalogoSinTokenYReduceLaImagenGrande() = runTest {
        val imagen = mockk<Bitmap>()
        mockkStatic(BitmapFactory::class)
        try {
            every { BitmapFactory.decodeByteArray(any(), any(), any(), any()) } answers {
                val opciones = arg<BitmapFactory.Options>(3)
                if (opciones.inJustDecodeBounds) {
                    opciones.outWidth = 4096
                    opciones.outHeight = 1600
                    null
                } else {
                    assertEquals(4, opciones.inSampleSize)
                    imagen
                }
            }
            val fotos = FotosCatalogo(origen, OkHttpClient.Builder().addInterceptor { cadena ->
                assertEquals(origen.resolve(ruta), cadena.request().url)
                assertNull(cadena.request().header("Authorization"))
                Response.Builder().request(cadena.request()).protocol(Protocol.HTTP_1_1)
                    .code(200).message("OK").body(byteArrayOf(1).toResponseBody()).build()
            }.build())
            assertSame(imagen, fotos.cargar(ruta, null))
        } finally {
            unmockkStatic(BitmapFactory::class)
        }
    }

    @Test
    fun fotoLocalUsaElArchivoDelFormulario() = runTest {
        val imagen = mockk<Bitmap>()
        val archivo = java.io.File("previa.jpg")
        mockkStatic(BitmapFactory::class)
        try {
            every { BitmapFactory.decodeFile(archivo.absolutePath) } returns imagen
            val fotos = FotosCatalogo(origen, OkHttpClient())
            assertSame(imagen, fotos.cargar(null, archivo))
        } finally {
            unmockkStatic(BitmapFactory::class)
        }
    }

    @Test
    fun respuesta404ConservaLaIlustracion() = runTest {
        val fotos = FotosCatalogo(origen, OkHttpClient.Builder().addInterceptor { cadena ->
            Response.Builder().request(cadena.request()).protocol(Protocol.HTTP_1_1)
                .code(404).message("Sin foto").body("".toResponseBody()).build()
        }.build())
        assertNull(fotos.cargar(ruta, null))
    }

    @Test
    fun sinConexionConservaLaIlustracion() = runTest {
        val fotos = FotosCatalogo(origen, OkHttpClient.Builder().addInterceptor {
            throw IOException("Catálogo desconectado")
        }.build())
        assertNull(fotos.cargar(ruta, null))
    }
}

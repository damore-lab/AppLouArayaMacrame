package cl.duoc.louarayamacrame.network

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Cache
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

class FotosCatalogo internal constructor(
    private val origen: HttpUrl,
    private val cliente: OkHttpClient
) {
    constructor(contexto: Context) : this(
        ConfiguracionRed.URL_CATALOGO.toHttpUrl(),
        OkHttpClient.Builder()
            .cache(Cache(File(contexto.cacheDir, "fotos_catalogo"), 20L * 1024 * 1024))
            .callTimeout(15, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
    )

    suspend fun cargar(ruta: String?, local: File?): Bitmap? = withContext(Dispatchers.IO) {
        if (local != null) return@withContext BitmapFactory.decodeFile(local.absolutePath)
        if (ruta == null || !RUTA_IMAGEN.matches(ruta)) return@withContext null
        val url = origen.resolve(ruta) ?: return@withContext null
        try {
            cliente.newCall(Request.Builder().url(url).build()).execute().use { respuesta ->
                if (!respuesta.isSuccessful) return@withContext null
                val datos = respuesta.body?.bytes() ?: return@withContext null
                val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(datos, 0, datos.size, opciones)
                opciones.inJustDecodeBounds = false
                while (maxOf(opciones.outWidth, opciones.outHeight) / opciones.inSampleSize.coerceAtLeast(1) > 1600) {
                    opciones.inSampleSize = opciones.inSampleSize.coerceAtLeast(1) * 2
                }
                BitmapFactory.decodeByteArray(datos, 0, datos.size, opciones)
            }
        } catch (_: IOException) {
            null
        }
    }

    private companion object {
        val RUTA_IMAGEN = Regex("/api/productos/[0-9]+/imagen[?]v=[0-9a-f-]{36}[.]jpg")
    }
}

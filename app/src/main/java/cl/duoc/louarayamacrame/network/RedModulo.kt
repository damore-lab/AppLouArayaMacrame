package cl.duoc.louarayamacrame.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Direcciones de los servicios.
 * 10.0.2.2 es el "localhost" del PC visto desde el emulador de Android Studio.
 * Con un teléfono real hay que cambiarlo por la IP del PC (y agregarla en network_security_config.xml).
 */
object ConfiguracionRed {
    const val URL_CATALOGO = "http://10.0.2.2:8081/"
    const val URL_SOLICITUDES = "http://10.0.2.2:8082/"
    const val URL_CLIMA = "https://api.open-meteo.com/"
}

/** Crea una sola vez los clientes Retrofit que usa toda la app. */
object RedModulo {
    private val cliente: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private fun <T> crear(url: String, clase: Class<T>): T =
        Retrofit.Builder()
            .baseUrl(url)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(clase)

    val catalogoApi: CatalogoApi by lazy { crear(ConfiguracionRed.URL_CATALOGO, CatalogoApi::class.java) }
    val solicitudesApi: SolicitudesApi by lazy { crear(ConfiguracionRed.URL_SOLICITUDES, SolicitudesApi::class.java) }
    val climaApi: ClimaApi by lazy { crear(ConfiguracionRed.URL_CLIMA, ClimaApi::class.java) }
}

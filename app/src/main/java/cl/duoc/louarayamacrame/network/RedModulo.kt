package cl.duoc.louarayamacrame.network

import cl.duoc.louarayamacrame.data.SesionStore
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object ConfiguracionRed {
    const val URL_USUARIOS = "http://10.0.2.2:8083/"
    const val URL_CATALOGO = "http://10.0.2.2:8081/"
    const val URL_SOLICITUDES = "http://10.0.2.2:8082/"
    const val URL_CLIMA = "https://api.open-meteo.com/"
}

object RedModulo {
    private val cliente = OkHttpClient.Builder().connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS).build()

    fun autenticado(sesion: Sesion, store: SesionStore): OkHttpClient = cliente.newBuilder()
        .followRedirects(false).followSslRedirects(false)
        .addInterceptor { cadena ->
            if (store.sesion.value?.token != sesion.token) throw IOException("Sesión cerrada")
            val peticion = cadena.request().newBuilder().header("Authorization", "Bearer ${sesion.token}").build()
            cadena.proceed(peticion).also { if (it.code == 401) store.cerrar(sesion.token) }
        }.build()

    fun <T> crear(url: String, clase: Class<T>, http: OkHttpClient = cliente): T =
        Retrofit.Builder().baseUrl(url).client(http)
            .addConverterFactory(GsonConverterFactory.create()).build().create(clase)

    val usuariosApi: UsuariosApi by lazy { crear(ConfiguracionRed.URL_USUARIOS, UsuariosApi::class.java) }
    val climaApi: ClimaApi by lazy { crear(ConfiguracionRed.URL_CLIMA, ClimaApi::class.java) }
}

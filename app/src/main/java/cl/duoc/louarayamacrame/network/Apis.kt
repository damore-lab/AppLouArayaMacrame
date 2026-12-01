package cl.duoc.louarayamacrame.network

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Microservicio 1 (ms-catalogo, puerto 8081): productos y campañas. */
interface CatalogoApi {
    @GET("api/productos")
    suspend fun productos(): List<ProductoDto>

    @POST("api/productos")
    suspend fun crearProducto(@Body producto: ProductoDto): ProductoDto

    @PUT("api/productos/{id}")
    suspend fun editarProducto(@Path("id") id: Int, @Body producto: ProductoDto): ProductoDto

    @DELETE("api/productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: Int)

    @GET("api/campanas")
    suspend fun campanas(): List<CampanaDto>

    @POST("api/campanas")
    suspend fun crearCampana(@Body campana: CampanaDto): CampanaDto

    @PUT("api/campanas/{id}")
    suspend fun editarCampana(@Path("id") id: Int, @Body campana: CampanaDto): CampanaDto
}

/** Microservicio 2 (ms-solicitudes, puerto 8082): cotizaciones y estados. */
interface SolicitudesApi {
    /** Sin usuarioId devuelve todas (administradora); con usuarioId solo las del cliente. */
    @GET("api/solicitudes")
    suspend fun solicitudes(@Query("usuarioId") usuarioId: Int?): List<SolicitudDto>

    @POST("api/solicitudes")
    suspend fun crearSolicitud(@Body solicitud: SolicitudDto): SolicitudDto

    @PATCH("api/solicitudes/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Int, @Body cambio: CambioEstadoDto): SolicitudDto
}

/** API EXTERNA (Open-Meteo, gratuita y sin clave): clima actual de una coordenada. */
interface ClimaApi {
    @GET("v1/forecast")
    suspend fun climaActual(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") actuales: String,
        @Query("timezone") zonaHoraria: String
    ): RespuestaClima
}

data class RespuestaClima(val current: ClimaActual? = null)

data class ClimaActual(
    @SerializedName("temperature_2m") val temperatura: Double = 0.0,
    @SerializedName("weather_code") val codigo: Int = 0,
    @SerializedName("wind_speed_10m") val viento: Double = 0.0
)

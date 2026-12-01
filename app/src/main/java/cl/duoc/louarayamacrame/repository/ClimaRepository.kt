package cl.duoc.louarayamacrame.repository

import cl.duoc.louarayamacrame.network.ClimaApi

/** Clima ya interpretado para mostrarlo en pantalla. */
data class Clima(val temperatura: Double, val descripcion: String, val viento: Double)

/**
 * Consume la API externa Open-Meteo. Es independiente de los microservicios propios
 * y de Room: lo que devuelve solo se muestra, nunca se mezcla con los datos del negocio.
 */
class ClimaRepository(private val api: ClimaApi) {

    suspend fun obtener(latitud: Double, longitud: Double): Clima {
        val actual = api.climaActual(
            latitud, longitud,
            "temperature_2m,weather_code,wind_speed_10m",
            "auto"
        ).current ?: throw IllegalStateException("Respuesta de clima vacía")
        return Clima(actual.temperatura, descripcionClima(actual.codigo), actual.viento)
    }

    companion object {
        /** Códigos WMO que entrega Open-Meteo, traducidos a texto simple. */
        fun descripcionClima(codigo: Int): String = when (codigo) {
            0 -> "Despejado"
            1, 2 -> "Mayormente despejado"
            3 -> "Nublado"
            45, 48 -> "Niebla"
            in 51..57 -> "Llovizna"
            in 61..67 -> "Lluvia"
            in 71..77 -> "Nieve"
            in 80..82 -> "Chubascos"
            in 95..99 -> "Tormenta"
            else -> "Sin datos"
        }
    }
}

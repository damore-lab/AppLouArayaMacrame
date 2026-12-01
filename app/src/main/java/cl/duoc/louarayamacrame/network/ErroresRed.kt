package cl.duoc.louarayamacrame.network

import retrofit2.HttpException
import java.io.IOException

/** Traduce una excepción de red a un mensaje comprensible para la persona usuaria. */
fun mensajeDeError(error: Throwable): String = when (error) {
    is HttpException -> when (error.code()) {
        400 -> "El servidor rechazó los datos enviados"
        401 -> "La sesión venció. Vuelve a iniciar sesión"
        403 -> "Tu cuenta no tiene permiso para esta operación"
        409 -> "El correo o el alias ya está registrado"
        404 -> "El registro ya no existe en el servidor"
        else -> "El servidor respondió con un error (${error.code()})"
    }
    is IOException -> "Sin conexión con el servidor. Revisa que los microservicios estén encendidos"
    else -> "No se pudo completar la operación"
}

package cl.duoc.louarayamacrame.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST

data class Perfil(val id: Long, val nombre: String, val alias: String, val correo: String, val rol: String)
data class Sesion(val token: String, val vence: String, val perfil: Perfil)
data class Login(val correo: String, val contrasena: String)
data class Registro(val nombre: String, val alias: String, val correo: String, val contrasena: String)
data class EdicionPerfil(val nombre: String, val alias: String)

interface UsuariosApi {
    @POST("api/auth/registro") suspend fun registrar(@Body datos: Registro): Perfil
    @POST("api/auth/login") suspend fun login(@Body datos: Login): Sesion
    @GET("api/usuarios/me") suspend fun perfil(): Perfil
    @PATCH("api/usuarios/me") suspend fun editar(@Body datos: EdicionPerfil): Perfil
}

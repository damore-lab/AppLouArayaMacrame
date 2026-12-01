package cl.duoc.louarayamacrame.repository

import cl.duoc.louarayamacrame.data.SesionStore
import cl.duoc.louarayamacrame.network.*

class UsuariosRepository(private val store: SesionStore) {
    suspend fun login(datos: Login) = store.guardar(RedModulo.usuariosApi.login(datos))
    suspend fun registrar(datos: Registro) = RedModulo.usuariosApi.registrar(datos)
    suspend fun refrescarPerfil() {
        val actual = checkNotNull(store.sesion.value)
        val perfil = apiPerfil(actual).perfil()
        store.actualizarPerfil(actual, perfil, soloSiNoCambio = true)
    }

    suspend fun editar(datos: EdicionPerfil) {
        val actual = checkNotNull(store.sesion.value)
        store.actualizarPerfil(actual, apiPerfil(actual).editar(datos))
    }

    private fun apiPerfil(actual: Sesion) = RedModulo.crear(
        ConfiguracionRed.URL_USUARIOS, UsuariosApi::class.java, RedModulo.autenticado(actual, store)
    )
}

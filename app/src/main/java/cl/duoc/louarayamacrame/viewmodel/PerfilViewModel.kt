package cl.duoc.louarayamacrame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.louarayamacrame.network.*
import cl.duoc.louarayamacrame.repository.UsuariosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PerfilViewModel : ViewModel() {

    private val _mensaje = MutableStateFlow("")
    val mensaje = _mensaje.asStateFlow()

    private val _errorAlias = MutableStateFlow("")
    val errorAlias = _errorAlias.asStateFlow()

    suspend fun refrescar(repo: UsuariosRepository) {
        try {
            repo.refrescarPerfil()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            _mensaje.value = mensajeDeError(e)
        }
    }

    private var enviando = false

    fun actualizarPerfil(nombreNuevo: String, aliasNuevo: String, repo: UsuariosRepository) {
        if (enviando) return
        _mensaje.value = ""
        _errorAlias.value = ""

        val nombre = nombreNuevo.trim()
        val alias = aliasNuevo.trim()

        if (nombre.isEmpty()) {
            _mensaje.value = "El nombre es obligatorio"
            return
        }

        if (alias.length < 3) {
            _errorAlias.value = "El alias debe tener al menos 3 caracteres"
            return
        }

        enviando = true
        viewModelScope.launch {
            try {
                repo.editar(EdicionPerfil(nombre, alias))
                _mensaje.value = "Perfil actualizado correctamente"
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e is retrofit2.HttpException && e.code() == 409) {
                    _errorAlias.value = "Este alias ya está registrado"
                } else _mensaje.value = mensajeDeError(e)
            } finally {
                enviando = false
            }
        }
    }
}

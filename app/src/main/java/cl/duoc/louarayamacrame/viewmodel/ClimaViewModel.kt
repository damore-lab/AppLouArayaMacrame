package cl.duoc.louarayamacrame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.louarayamacrame.network.RedModulo
import cl.duoc.louarayamacrame.repository.Clima
import cl.duoc.louarayamacrame.repository.ClimaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Estados posibles de la tarjeta de clima. */
sealed interface EstadoClima {
    data object Cargando : EstadoClima
    data class Listo(val clima: Clima) : EstadoClima
    data class Error(val mensaje: String) : EstadoClima
}

class ClimaViewModel(
    private val repositorio: ClimaRepository = ClimaRepository(RedModulo.climaApi)
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoClima>(EstadoClima.Cargando)
    val estado: StateFlow<EstadoClima> = _estado.asStateFlow()

    fun cargar(latitud: Double, longitud: Double) {
        _estado.value = EstadoClima.Cargando
        viewModelScope.launch {
            _estado.value = try {
                EstadoClima.Listo(repositorio.obtener(latitud, longitud))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                EstadoClima.Error("Clima no disponible sin internet")
            }
        }
    }
}

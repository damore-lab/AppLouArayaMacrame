package cl.duoc.louarayamacrame.viewmodel

import cl.duoc.louarayamacrame.repository.Clima
import cl.duoc.louarayamacrame.repository.ClimaRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ClimaViewModelTest {
    private val repo = mockk<ClimaRepository>()

    @Before
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun limpiar() = Dispatchers.resetMain()

    @Test
    fun alInicioEstaCargando() {
        assertEquals(EstadoClima.Cargando, ClimaViewModel(repo).estado.value)
    }

    @Test
    fun cargaCorrectaPublicaElClima() {
        val clima = Clima(20.0, "Despejado", 5.0)
        coEvery { repo.obtener(1.0, 2.0) } returns clima
        val vm = ClimaViewModel(repo)
        vm.cargar(1.0, 2.0)
        assertEquals(EstadoClima.Listo(clima), vm.estado.value)
    }

    @Test
    fun siFallaLaRedPublicaError() {
        coEvery { repo.obtener(any(), any()) } throws IOException("sin internet")
        val vm = ClimaViewModel(repo)
        vm.cargar(1.0, 2.0)
        assertTrue(vm.estado.value is EstadoClima.Error)
    }
}

package cl.duoc.louarayamacrame.viewmodel

import cl.duoc.louarayamacrame.repository.UsuariosRepository
import cl.duoc.louarayamacrame.network.*
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PerfilEInicioViewModelTest {
    private val repo = mockk<UsuariosRepository>()

    @Before
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun limpiar() = Dispatchers.resetMain()

    @Test
    fun nombreVacioSeRechaza() {
        val vm = PerfilViewModel()
        vm.actualizarPerfil("  ", "anita", repo)
        assertEquals("El nombre es obligatorio", vm.mensaje.value)
    }

    @Test
    fun aliasCortoSeRechaza() {
        val vm = PerfilViewModel()
        vm.actualizarPerfil("Ana", "an", repo)
        assertEquals("El alias debe tener al menos 3 caracteres", vm.errorAlias.value)
    }

    @Test
    fun guardarUsaNombreYAliasNormalizados() {
        coEvery { repo.editar(EdicionPerfil("Ana María", "anita")) } returns Unit
        val vm = PerfilViewModel()
        vm.actualizarPerfil(" Ana María ", " anita ", repo)
        assertEquals("Perfil actualizado correctamente", vm.mensaje.value)
    }

    @Test
    fun inicioCambiaElMensaje() {
        val vm = InicioViewModel()
        val antes = vm.mensaje.value
        vm.cambiarMensaje()
        assertNotEquals(antes, vm.mensaje.value)
    }
}

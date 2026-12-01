package cl.duoc.louarayamacrame.viewmodel

import cl.duoc.louarayamacrame.data.UsuarioDao
import cl.duoc.louarayamacrame.data.UsuarioEntity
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
    private val dao = mockk<UsuarioDao>()
    private val usuario = UsuarioEntity(
        id = 1, nombre = "Ana", alias = "ana", correo = "ana@correo.cl",
        contrasenaHash = "h", contrasenaSalt = "s"
    )

    @Before
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun limpiar() = Dispatchers.resetMain()

    @Test
    fun nombreVacioSeRechaza() {
        val vm = PerfilViewModel()
        vm.actualizarPerfil(usuario, "  ", "anita", dao) {}
        assertEquals("El nombre es obligatorio", vm.mensaje.value)
    }

    @Test
    fun aliasCortoSeRechaza() {
        val vm = PerfilViewModel()
        vm.actualizarPerfil(usuario, "Ana", "an", dao) {}
        assertEquals("El alias debe tener al menos 3 caracteres", vm.errorAlias.value)
    }

    @Test
    fun aliasDeOtraPersonaSeRechaza() {
        coEvery { dao.buscarPorAlias("anita") } returns usuario.copy(id = 99)
        val vm = PerfilViewModel()
        vm.actualizarPerfil(usuario, "Ana", "anita", dao) {}
        esperar(vm.errorAlias) { it == "Este alias ya está registrado" }
    }

    @Test
    fun actualizacionCorrectaAvisaAlLlamador() {
        coEvery { dao.buscarPorAlias("anita") } returns null
        coEvery { dao.actualizarUsuario(any()) } returns 1
        val vm = PerfilViewModel()
        var guardado: UsuarioEntity? = null
        vm.actualizarPerfil(usuario, " Ana María ", "anita", dao) { guardado = it }
        esperar(vm.mensaje) { it == "Perfil actualizado correctamente" }
        assertEquals("Ana María", guardado?.nombre)
        assertEquals("anita", guardado?.alias)
    }

    @Test
    fun sinFilasActualizadasSeInformaElError() {
        coEvery { dao.buscarPorAlias(any()) } returns null
        coEvery { dao.actualizarUsuario(any()) } returns 0
        val vm = PerfilViewModel()
        vm.actualizarPerfil(usuario, "Ana", "anita", dao) {}
        esperar(vm.mensaje) { it == "No se pudo actualizar el perfil" }
    }

    @Test
    fun siLaBaseFallaSeInformaElError() {
        coEvery { dao.buscarPorAlias(any()) } throws RuntimeException("falla")
        val vm = PerfilViewModel()
        vm.actualizarPerfil(usuario, "Ana", "anita", dao) {}
        esperar(vm.mensaje) { it == "No se pudo actualizar el perfil" }
    }

    @Test
    fun inicioCambiaElMensaje() {
        val vm = InicioViewModel()
        val antes = vm.mensaje.value
        vm.cambiarMensaje()
        assertNotEquals(antes, vm.mensaje.value)
    }
}

package cl.duoc.louarayamacrame.viewmodel

import cl.duoc.louarayamacrame.repository.UsuariosRepository
import cl.duoc.louarayamacrame.network.*
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegistroViewModelTest {
    private val repo = mockk<UsuariosRepository>()
    private lateinit var vm: RegistroViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        vm = RegistroViewModel()
    }

    @After
    fun limpiar() = Dispatchers.resetMain()

    private fun llenarFormularioValido() {
        vm.actualizarNombre("Ana Pérez")
        vm.actualizarAlias("anita")
        vm.actualizarCorreo("ana@correo.cl")
        vm.actualizarContrasena("Clave12345")
        vm.actualizarConfirmacion("Clave12345")
    }


    @Test
    fun formularioVacioMuestraTodosLosErrores() {
        assertFalse(vm.validarFormulario())
        assertEquals("El nombre es obligatorio", vm.errorNombre.value)
        assertEquals("El correo es obligatorio", vm.errorCorreo.value)
        assertEquals("La contraseña es obligatoria", vm.errorContrasena.value)
        assertEquals("Debes confirmar tu contraseña", vm.errorConfirmacion.value)
        assertEquals("El alias debe tener al menos 3 caracteres", vm.errorAlias.value)
    }

    @Test
    fun contrasenaCortaYDistintaSeRechazan() {
        llenarFormularioValido()
        vm.actualizarContrasena("corta")
        vm.actualizarConfirmacion("otra")
        assertFalse(vm.validarFormulario())
        assertEquals("La contraseña debe tener al menos 8 caracteres", vm.errorContrasena.value)
        assertEquals("Las contraseñas no coinciden", vm.errorConfirmacion.value)
    }

    @Test
    fun correoInvalidoSeRechaza() {
        llenarFormularioValido()
        vm.actualizarCorreo("mal")
        assertFalse(vm.validarFormulario())
        assertEquals("Ingresa un correo válido", vm.errorCorreo.value)
    }

    @Test
    fun formularioValidoPasaLaValidacion() {
        llenarFormularioValido()
        assertTrue(vm.validarFormulario())
    }

    @Test
    fun registraSinElegirRol() {
        coEvery { repo.registrar(any()) } returns Perfil(7, "Ana Pérez", "anita", "ana@correo.cl", "CLIENTE")
        llenarFormularioValido()
        vm.registrarUsuario(repo)
        assertEquals("Usuario registrado correctamente", vm.mensaje.value)
        coVerify { repo.registrar(Registro("Ana Pérez", "anita", "ana@correo.cl", "Clave12345")) }
    }

    @Test
    fun duplicadoSeInformaSinBorrarElFormulario() {
        coEvery { repo.registrar(any()) } throws retrofit2.HttpException(retrofit2.Response.error<Unit>(
            409, okhttp3.ResponseBody.create(null, "")))
        llenarFormularioValido()
        vm.registrarUsuario(repo)
        assertEquals("El correo o el alias ya está registrado", vm.mensaje.value)
        assertEquals("anita", vm.alias.value)
    }
}

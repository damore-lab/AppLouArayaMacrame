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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    private val repo = mockk<UsuariosRepository>()
    private lateinit var vm: LoginViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        vm = LoginViewModel()
    }

    @After
    fun limpiar() = Dispatchers.resetMain()


    @Test
    fun formularioVacioMuestraErrores() {
        assertFalse(vm.validarFormulario())
        assertEquals("El correo es obligatorio", vm.errorCorreo.value)
        assertEquals("La contraseña es obligatoria", vm.errorContrasena.value)
    }

    @Test
    fun correoInvalidoMuestraError() {
        vm.actualizarCorreo("sin-arroba")
        vm.actualizarContrasena("x")
        assertFalse(vm.validarFormulario())
        assertEquals("Ingresa un correo válido", vm.errorCorreo.value)
    }

    @Test
    fun actualizarCamposLimpiaLosErrores() {
        vm.validarFormulario()
        vm.actualizarCorreo("a@b.cl")
        vm.actualizarContrasena("x")
        assertEquals("", vm.errorCorreo.value)
        assertEquals("", vm.errorContrasena.value)
        assertEquals("a@b.cl", vm.correo.value)
        assertEquals("x", vm.contrasena.value)
    }

    @Test
    fun formularioValido() {
        vm.actualizarCorreo("ana@correo.cl")
        vm.actualizarContrasena("Clave12345")
        assertTrue(vm.validarFormulario())
    }

    @Test
    fun loginNormalizaCorreoYUsaElRepositorio() {
        coEvery { repo.login(Login("ana@correo.cl", "Clave12345")) } returns Unit
        vm.actualizarCorreo(" ANA@correo.cl ")
        vm.actualizarContrasena("Clave12345")
        vm.iniciarSesion(repo)
        assertEquals("Inicio de sesión correcto", vm.mensaje.value)
        assertEquals("", vm.contrasena.value)
    }

    @Test
    fun credencialesRechazadasSeInforman() {
        coEvery { repo.login(any()) } throws retrofit2.HttpException(retrofit2.Response.error<Unit>(
            401, okhttp3.ResponseBody.create(null, "")))
        vm.actualizarCorreo("ana@correo.cl")
        vm.actualizarContrasena("incorrecta")
        vm.iniciarSesion(repo)
        assertEquals("Correo o contraseña incorrectos", vm.mensaje.value)
    }
}

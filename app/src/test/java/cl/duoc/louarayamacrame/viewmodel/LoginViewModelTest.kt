package cl.duoc.louarayamacrame.viewmodel

import cl.duoc.louarayamacrame.data.SeguridadContrasena
import cl.duoc.louarayamacrame.data.UsuarioDao
import cl.duoc.louarayamacrame.data.UsuarioEntity
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Espera (hasta 10 s) a que un StateFlow cumpla una condición; sirve para código que usa Dispatchers.IO. */
fun <T> esperar(flujo: StateFlow<T>, condicion: (T) -> Boolean): T =
    runBlocking { withTimeout(10_000) { flujo.first(condicion) } }

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    private val dao = mockk<UsuarioDao>()
    private lateinit var vm: LoginViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        vm = LoginViewModel()
    }

    @After
    fun limpiar() = Dispatchers.resetMain()

    private fun usuario(clave: String): UsuarioEntity {
        val salt = SeguridadContrasena.generarSalt()
        return UsuarioEntity(
            id = 7, nombre = "Ana", alias = "ana", correo = "ana@correo.cl",
            contrasenaHash = SeguridadContrasena.generarHash(clave, salt), contrasenaSalt = salt
        )
    }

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
    fun sinDaoNoSePuedeIniciarSesion() {
        vm.actualizarCorreo("ana@correo.cl")
        vm.actualizarContrasena("Clave12345")
        vm.iniciarSesion()
        assertEquals("No se pudo acceder a la base de datos", vm.mensaje.value)
    }

    @Test
    fun credencialesCorrectasPublicanElIdDelUsuario() {
        coEvery { dao.buscarPorCorreo("ana@correo.cl") } returns usuario("Clave12345")
        vm.configurarDao(dao)
        vm.actualizarCorreo("ANA@correo.cl")
        vm.actualizarContrasena("Clave12345")
        vm.iniciarSesion()
        assertEquals(7, esperar(vm.usuarioId) { it != null })
        assertEquals("Inicio de sesión correcto", vm.mensaje.value)
    }

    @Test
    fun contrasenaIncorrectaSeRechaza() {
        coEvery { dao.buscarPorCorreo(any()) } returns usuario("Clave12345")
        vm.configurarDao(dao)
        vm.actualizarCorreo("ana@correo.cl")
        vm.actualizarContrasena("incorrecta")
        vm.iniciarSesion()
        esperar(vm.mensaje) { it == "Correo o contraseña incorrectos" }
        assertEquals(null, vm.usuarioId.value)
    }

    @Test
    fun usuarioInexistenteSeRechaza() {
        coEvery { dao.buscarPorCorreo(any()) } returns null
        vm.configurarDao(dao)
        vm.actualizarCorreo("nadie@correo.cl")
        vm.actualizarContrasena("Clave12345")
        vm.iniciarSesion()
        esperar(vm.mensaje) { it == "Correo o contraseña incorrectos" }
    }

    @Test
    fun siLaBaseDeDatosFallaSeInformaElError() {
        coEvery { dao.buscarPorCorreo(any()) } throws RuntimeException("falla")
        vm.configurarDao(dao)
        vm.actualizarCorreo("ana@correo.cl")
        vm.actualizarContrasena("Clave12345")
        vm.iniciarSesion()
        esperar(vm.mensaje) { it == "No se pudo iniciar sesión" }
    }
}

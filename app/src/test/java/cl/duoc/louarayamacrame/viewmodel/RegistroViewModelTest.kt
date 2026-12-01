package cl.duoc.louarayamacrame.viewmodel

import cl.duoc.louarayamacrame.data.UsuarioDao
import cl.duoc.louarayamacrame.data.UsuarioEntity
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
    private val dao = mockk<UsuarioDao>()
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

    private fun usuarioAny() = UsuarioEntity(
        nombre = "x", alias = "x", correo = "x", contrasenaHash = "x", contrasenaSalt = "x"
    )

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
    fun sinDaoNoSeRegistra() {
        llenarFormularioValido()
        vm.registrarUsuario()
        assertEquals("No se pudo acceder a la base de datos", vm.mensaje.value)
    }

    @Test
    fun registroExitosoGuardaElUsuarioConContrasenaCifrada() {
        coEvery { dao.buscarPorCorreo(any()) } returns null
        coEvery { dao.buscarPorAlias(any()) } returns null
        coEvery { dao.insertarUsuario(any()) } returns 1L
        vm.configurarDao(dao)
        llenarFormularioValido()
        vm.registrarUsuario()
        esperar(vm.mensaje) { it == "Usuario registrado correctamente" }
        coVerify {
            dao.insertarUsuario(match { it.correo == "ana@correo.cl" && it.contrasenaHash != "Clave12345" && it.rol == "CLIENTE" })
        }
    }

    @Test
    fun correoRepetidoSeRechaza() {
        coEvery { dao.buscarPorCorreo(any()) } returns usuarioAny()
        vm.configurarDao(dao)
        llenarFormularioValido()
        vm.registrarUsuario()
        esperar(vm.errorCorreo) { it == "Este correo ya está registrado" }
    }

    @Test
    fun aliasRepetidoSeRechaza() {
        coEvery { dao.buscarPorCorreo(any()) } returns null
        coEvery { dao.buscarPorAlias(any()) } returns usuarioAny()
        vm.configurarDao(dao)
        llenarFormularioValido()
        vm.registrarUsuario()
        esperar(vm.errorAlias) { it == "Este alias ya está registrado" }
    }

    @Test
    fun siLaBaseFallaSeInformaElError() {
        coEvery { dao.buscarPorCorreo(any()) } throws RuntimeException("falla")
        vm.configurarDao(dao)
        llenarFormularioValido()
        vm.registrarUsuario()
        esperar(vm.mensaje) { it == "No se pudo completar el registro" }
    }
}

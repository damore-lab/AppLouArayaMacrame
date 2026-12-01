package cl.duoc.louarayamacrame.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SeguridadContrasenaTest {

    @Test
    fun cadaSaltEsDistinto() {
        assertNotEquals(SeguridadContrasena.generarSalt(), SeguridadContrasena.generarSalt())
    }

    @Test
    fun elMismoSaltYContrasenaDanElMismoHash() {
        val salt = SeguridadContrasena.generarSalt()
        assertEquals(
            SeguridadContrasena.generarHash("Clave12345", salt),
            SeguridadContrasena.generarHash("Clave12345", salt)
        )
    }

    @Test
    fun verificarAceptaLaContrasenaCorrectaYRechazaLaIncorrecta() {
        val salt = SeguridadContrasena.generarSalt()
        val hash = SeguridadContrasena.generarHash("Clave12345", salt)
        assertTrue(SeguridadContrasena.verificar("Clave12345", salt, hash))
        assertFalse(SeguridadContrasena.verificar("otra", salt, hash))
    }
}

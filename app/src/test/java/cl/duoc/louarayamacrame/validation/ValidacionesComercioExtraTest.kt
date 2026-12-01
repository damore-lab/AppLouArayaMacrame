package cl.duoc.louarayamacrame.validation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class ValidacionesComercioExtraTest {
    private val formato = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    @Test
    fun fechaFuturaEsValida() {
        assertTrue(ValidacionesComercio.fechaValida(LocalDate.now().plusDays(10).format(formato)))
    }

    @Test
    fun fechaPasadaOInexistenteNoEsValida() {
        assertFalse(ValidacionesComercio.fechaValida(LocalDate.now().minusDays(1).format(formato)))
        assertFalse(ValidacionesComercio.fechaValida("31/02/2030"))
        assertFalse(ValidacionesComercio.fechaValida("mañana"))
    }

    @Test
    fun cotizacionCompletaEsValida() {
        val fecha = LocalDate.now().plusDays(5).format(formato)
        assertTrue(ValidacionesComercio.cotizacionValida("Matrimonio", "100 x 200 cm", "Algodón", "Crema", fecha))
    }

    @Test
    fun cotizacionConCamposVaciosONoValidaFechaSeRechaza() {
        val fecha = LocalDate.now().plusDays(5).format(formato)
        assertFalse(ValidacionesComercio.cotizacionValida("", "100 x 200 cm", "Algodón", "Crema", fecha))
        assertFalse(ValidacionesComercio.cotizacionValida("Matrimonio", " ", "Algodón", "Crema", fecha))
        assertFalse(ValidacionesComercio.cotizacionValida("Matrimonio", "100 x 200 cm", "Algodón", "Crema", "01/01/2000"))
    }

    @Test
    fun productoConCamposVaciosSeRechaza() {
        assertFalse(ValidacionesComercio.productoValido("", "Desc", "Algodón", "90 cm", 1000))
        assertFalse(ValidacionesComercio.productoValido("Tapiz", "Desc", "", "90 cm", 1000))
        assertTrue(ValidacionesComercio.productoValido("Tapiz", "Desc", "Algodón", "90 cm", 1000))
    }
}

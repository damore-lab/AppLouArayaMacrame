package cl.duoc.louarayamacrame

import android.content.ContextWrapper
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.duoc.louarayamacrame.data.*
import cl.duoc.louarayamacrame.network.Perfil
import cl.duoc.louarayamacrame.network.Sesion
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.nio.file.Files
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class CacheYSesionTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun respuestaVaciaDeAnaConservaLasSolicitudesDePedro() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val dao = db.comercioDao()
            val ana = SolicitudEntity(1, 3000000000L, null, "Feria", "1m", "Lana", "Azul", "lunes", "")
            val pedro = ana.copy(id = 2, usuarioId = 4)
            dao.reemplazarSolicitudes(listOf(ana, pedro))
            dao.reemplazarPropias(ana.usuarioId, emptyList())
            assertTrue(dao.misSolicitudes(ana.usuarioId).first().isEmpty())
            assertEquals(listOf(pedro), dao.misSolicitudes(pedro.usuarioId).first())
        } finally {
            db.close()
        }
    }

    @Test
    fun sesionSeRestauraYUn401AnteriorNoCierraLaNueva() {
        val directorio = Files.createTempDirectory(context.cacheDir.toPath(), "sesion-prueba-").toFile()
        val contextoPrueba = object : ContextWrapper(context) {
            override fun getNoBackupFilesDir(): File = directorio
        }
        val store = SesionStore(contextoPrueba)
        val ana = Sesion("token-ana", Instant.now().plusSeconds(300).toString(),
            Perfil(3000000000L, "Ana", "ana", "ana@lou.demo", "CLIENTE"))
        val pedro = ana.copy(token = "token-pedro", perfil = ana.perfil.copy(id = 4))
        try {
            store.guardar(ana)
            assertEquals(ana, SesionStore(contextoPrueba).sesion.value)
            store.guardar(pedro)
            store.cerrar(ana.token)
            assertEquals(pedro, store.sesion.value)
            store.cerrar(pedro.token)
            assertNull(SesionStore(contextoPrueba).sesion.value)
        } finally {
            store.sesion.value?.let { store.cerrar(it.token) }
            directorio.delete()
        }
    }
}

package cl.duoc.louarayamacrame.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import cl.duoc.louarayamacrame.network.Sesion
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.security.KeyStore
import java.time.Instant
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SesionStore(context: Context) {
    private val archivo = AtomicFile(File(context.noBackupFilesDir, "sesion.bin"))
    private val json = Gson()
    private val estado = MutableStateFlow(restaurar())
    val sesion = estado.asStateFlow()

    private fun clave(): SecretKey {
        val alias = "lou.sesion.v1"
        val almacen = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        return almacen.getKey(alias, null) as? SecretKey ?: KeyGenerator.getInstance("AES", "AndroidKeyStore").run {
            init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
            generateKey()
        }
    }

    private fun restaurar(): Sesion? = try {
        val bytes = archivo.readFully()
        val cifrado = Cipher.getInstance("AES/GCM/NoPadding")
        cifrado.init(Cipher.DECRYPT_MODE, clave(), GCMParameterSpec(128, bytes, 0, 12))
        val texto = cifrado.doFinal(bytes, 12, bytes.size - 12).decodeToString()
        json.fromJson(texto, Sesion::class.java).takeIf { Instant.parse(it.vence).isAfter(Instant.now()) }
    } catch (_: Exception) {
        null
    }

    @Synchronized
    fun guardar(nueva: Sesion) {
        require(Instant.parse(nueva.vence).isAfter(Instant.now()))
        val cifrado = Cipher.getInstance("AES/GCM/NoPadding")
        cifrado.init(Cipher.ENCRYPT_MODE, clave())
        val bytes = cifrado.iv + cifrado.doFinal(json.toJson(nueva).encodeToByteArray())
        val salida = archivo.startWrite()
        try {
            salida.write(bytes)
            archivo.finishWrite(salida)
        } catch (e: Exception) {
            archivo.failWrite(salida)
            throw e
        }
        estado.value = nueva
    }

    @Synchronized
    fun actualizarPerfil(original: Sesion, perfil: cl.duoc.louarayamacrame.network.Perfil, soloSiNoCambio: Boolean = false) {
        if (soloSiNoCambio && estado.value != original) return
        if (estado.value?.token == original.token && perfil.id == original.perfil.id && perfil != estado.value?.perfil) {
            guardar(original.copy(perfil = perfil))
        }
    }

    @Synchronized
    fun cerrar(token: String) {
        if (estado.value?.token == token) {
            archivo.delete()
            estado.value = null
        }
    }
}

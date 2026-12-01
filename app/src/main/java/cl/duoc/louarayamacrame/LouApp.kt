package cl.duoc.louarayamacrame

import android.app.Application
import cl.duoc.louarayamacrame.data.SesionStore

class LouApp : Application() {
    val fotos by lazy { cl.duoc.louarayamacrame.network.FotosCatalogo(this) }
    val sesiones by lazy { SesionStore(this) }
}

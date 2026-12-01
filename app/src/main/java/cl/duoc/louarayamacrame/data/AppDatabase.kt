package cl.duoc.louarayamacrame.data

import android.content.Context
import androidx.room.*

@Database(
    entities = [ProductoEntity::class, FavoritoEntity::class,
        SolicitudEntity::class, CampanaEntity::class], version = 3, exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun comercioDao(): ComercioDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        fun obtenerBaseDatos(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext, AppDatabase::class.java,
                "lou_comercio_v3.db"
            ).build().also { INSTANCE = it }
        }
    }
}
//revisar end

package cl.duoc.louarayamacrame.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/* revisar start
        Puntos 4 y 18: agregar desactivación y consultas que preserven la información
        de productos en solicitudes; definir una política para eliminaciones relacionadas.
        Puntos 12 y 13: consultar colecciones, productos asociados y campañas vigentes.
        Puntos 14, 16 y 17: crear DAO propios para avisos, eventos y escaneos locales;
        filtrar datos privados por usuario y mantener consistencia con transacciones.
 */
@Dao
interface ComercioDao {
    @Query("SELECT * FROM productos ORDER BY id DESC")
    fun productos(): Flow<List<ProductoEntity>>
    @Query("SELECT * FROM productos WHERE id = :id LIMIT 1")
    suspend fun producto(id: Int): ProductoEntity?
    @Insert
    suspend fun crearProducto(item: ProductoEntity): Long
    @Update
    suspend fun editarProducto(item: ProductoEntity)
    @Query("DELETE FROM favoritos WHERE productoId = :productoId")
    suspend fun quitarFavoritosDelProducto(productoId: Int)
    @Query("DELETE FROM productos WHERE id = :productoId")
    suspend fun eliminarProducto(productoId: Int)

    @Transaction
    suspend fun eliminarProductoCompleto(productoId: Int) {
        quitarFavoritosDelProducto(productoId)
        eliminarProducto(productoId)
    }
    @Query("SELECT COUNT(*) FROM productos")
    suspend fun contarProductos(): Int
    @Query("SELECT * FROM favoritos WHERE usuarioId = :usuarioId")
    fun favoritos(usuarioId: Long): Flow<List<FavoritoEntity>>
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun agregarFavorito(item: FavoritoEntity)
    @Query("DELETE FROM favoritos WHERE usuarioId = :usuarioId AND productoId = :productoId")
    suspend fun quitarFavorito(usuarioId: Long, productoId: Int)
    @Insert
    suspend fun crearSolicitud(item: SolicitudEntity): Long
    @Query("SELECT * FROM solicitudes WHERE usuarioId = :usuarioId ORDER BY creado DESC")
    fun misSolicitudes(usuarioId: Long): Flow<List<SolicitudEntity>>
    @Query("SELECT * FROM solicitudes ORDER BY creado DESC")
    fun todasSolicitudes(): Flow<List<SolicitudEntity>>
    @Query("UPDATE solicitudes SET estado = :estado WHERE id = :id")
    suspend fun cambiarEstado(id: Int, estado: String)
    @Query("SELECT * FROM campanas ORDER BY id DESC")
    fun campanas(): Flow<List<CampanaEntity>>
    @Insert
    suspend fun crearCampana(item: CampanaEntity)
    @Update
    suspend fun editarCampana(item: CampanaEntity)
    // ----- Copia local (caché) de lo que viene de los microservicios -----
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarProductoLocal(item: ProductoEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarProductosLocal(items: List<ProductoEntity>)
    @Query("DELETE FROM productos")
    suspend fun borrarProductos()
    @Query("DELETE FROM favoritos WHERE productoId NOT IN (SELECT id FROM productos)")
    suspend fun limpiarFavoritosHuerfanos()

    @Transaction
    suspend fun reemplazarProductos(items: List<ProductoEntity>) {
        borrarProductos()
        guardarProductosLocal(items)
        limpiarFavoritosHuerfanos()
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarCampanaLocal(item: CampanaEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarCampanasLocal(items: List<CampanaEntity>)
    @Query("DELETE FROM campanas WHERE activa = 1")
    suspend fun borrarCampanasActivas()

    @Transaction
    suspend fun reemplazarActivas(items: List<CampanaEntity>) {
        borrarCampanasActivas()
        guardarCampanasLocal(items.filter { it.activa })
    }

    @Query("DELETE FROM campanas")
    suspend fun borrarCampanas()

    @Transaction
    suspend fun reemplazarCampanas(items: List<CampanaEntity>) {
        borrarCampanas()
        guardarCampanasLocal(items)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarSolicitudLocal(item: SolicitudEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarSolicitudesLocal(items: List<SolicitudEntity>)
    @Query("DELETE FROM solicitudes WHERE usuarioId = :usuarioId")
    suspend fun borrarPropias(usuarioId: Long)

    @Transaction
    suspend fun reemplazarPropias(usuarioId: Long, filas: List<SolicitudEntity>) {
        require(filas.all { it.usuarioId == usuarioId })
        borrarPropias(usuarioId)
        guardarSolicitudesLocal(filas)
    }

    @Query("DELETE FROM solicitudes")
    suspend fun borrarSolicitudes()

    @Transaction
    suspend fun reemplazarSolicitudes(items: List<SolicitudEntity>) {
        borrarSolicitudes()
        guardarSolicitudesLocal(items)
    }
}
//revisar end

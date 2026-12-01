package org.utl.verduleria_don_cebollon.data.proveedor

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProveedorDAO {

    @Query("SELECT * FROM proveedores ORDER BY nombre")
    fun obtenerTodos(): Flow<List<Proveedor>>

    @Query("SELECT * FROM proveedores WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Proveedor?

    @Insert
    suspend fun insertar(proveedor: Proveedor)

    @Update
    suspend fun actualizar(proveedor: Proveedor)

    @Delete
    suspend fun eliminar(proveedor: Proveedor)
}

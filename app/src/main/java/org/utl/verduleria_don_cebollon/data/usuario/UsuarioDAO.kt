package org.utl.verduleria_don_cebollon.data.usuario

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface UsuarioDAO {

    @Query("SELECT * FROM usuarios WHERE nombre = :nombre LIMIT 1")
    suspend fun obtenerPorNombre(nombre: String): Usuario?

    @Insert
    suspend fun insertar(usuario: Usuario): Long
}

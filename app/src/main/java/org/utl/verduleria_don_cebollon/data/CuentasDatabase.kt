package org.utl.verduleria_don_cebollon.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.core.content.contentValuesOf
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import org.utl.verduleria_don_cebollon.data.usuario.Usuario
import org.utl.verduleria_don_cebollon.data.usuario.UsuarioDAO


@Database(entities = [Usuario::class], version = 1, exportSchema = false)
abstract class CuentasDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDAO

    companion object {
        private const val NOMBRE = "cuentas_db"

        private const val NOMBRE_BASE_ANTIGUA = "verduleria_db"

        @Volatile
        private var INSTANCE: CuentasDatabase? = null

        fun obtenerInstancia(context: Context): CuentasDatabase {
            val appContext = context.applicationContext
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(appContext, CuentasDatabase::class.java, NOMBRE)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            importarCuentasAntiguas(appContext, db)
                            DatosIniciales.sembrarUsuarioDemo(db)
                        }
                    })
                    .build().also { INSTANCE = it }
            }
        }

        private fun importarCuentasAntiguas(context: Context, destino: SupportSQLiteDatabase) {
            val archivo = context.getDatabasePath(NOMBRE_BASE_ANTIGUA)
            if (!archivo.exists()) return
            try {
                SQLiteDatabase.openDatabase(archivo.path, null, SQLiteDatabase.OPEN_READONLY).use { antigua ->
                    antigua.rawQuery("SELECT id, nombre, sal, claveHash FROM usuarios", null).use { c ->
                        while (c.moveToNext()) {
                            destino.insert(
                                "usuarios",
                                SQLiteDatabase.CONFLICT_IGNORE,
                                contentValuesOf(
                                    "id" to c.getInt(0),
                                    "nombre" to c.getString(1),
                                    "sal" to c.getString(2),
                                    "claveHash" to c.getString(3)
                                )
                            )
                        }
                    }
                }
            } catch (e: Exception) {
            }
        }
    }
}

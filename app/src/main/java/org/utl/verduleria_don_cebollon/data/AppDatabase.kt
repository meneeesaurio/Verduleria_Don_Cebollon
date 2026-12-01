package org.utl.verduleria_don_cebollon.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.utl.verduleria_don_cebollon.data.producto.Producto
import org.utl.verduleria_don_cebollon.data.producto.ProductoDAO
import org.utl.verduleria_don_cebollon.data.proveedor.Proveedor
import org.utl.verduleria_don_cebollon.data.proveedor.ProveedorDAO
import org.utl.verduleria_don_cebollon.data.venta.DetalleVenta
import org.utl.verduleria_don_cebollon.data.venta.Venta
import org.utl.verduleria_don_cebollon.data.venta.VentaDAO
import java.util.concurrent.ConcurrentHashMap

@Database(
    entities = [Proveedor::class, Producto::class, Venta::class, DetalleVenta::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun proveedorDao(): ProveedorDAO
    abstract fun productoDao(): ProductoDAO
    abstract fun ventaDao(): VentaDAO

    suspend fun restaurarDatosDePrueba() {
        withContext(Dispatchers.IO) {
            runInTransaction(Runnable {
                DatosIniciales.reiniciarCatalogo(openHelper.writableDatabase)
            })
        }
    }

    companion object {
        private val instancias = ConcurrentHashMap<Int, AppDatabase>()

        fun nombreArchivo(usuarioId: Int) = "verduleria_u$usuarioId"

        fun paraUsuario(context: Context, usuarioId: Int, sembrarEjemplo: Boolean): AppDatabase {
            return instancias.getOrPut(usuarioId) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    nombreArchivo(usuarioId)
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            if (sembrarEjemplo) DatosIniciales.sembrarCatalogo(db)
                        }
                    })
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
            }
        }
    }
}

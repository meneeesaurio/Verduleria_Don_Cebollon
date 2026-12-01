package org.utl.verduleria_don_cebollon.data

import android.database.sqlite.SQLiteDatabase
import androidx.core.content.contentValuesOf
import androidx.sqlite.db.SupportSQLiteDatabase
import org.utl.verduleria_don_cebollon.data.usuario.Seguridad
import java.time.LocalDate
import java.time.ZoneId

object DatosIniciales {

    const val USUARIO_DEMO = "doncebollin"
    const val CLAVE_DEMO = "1234"

    fun sembrarUsuarioDemo(db: SupportSQLiteDatabase) {
        val sal = Seguridad.nuevaSal()
        db.insert(
            "usuarios",
            SQLiteDatabase.CONFLICT_IGNORE,
            contentValuesOf(
                "nombre" to USUARIO_DEMO,
                "sal" to sal,
                "claveHash" to Seguridad.hash(CLAVE_DEMO, sal)
            )
        )
    }

    fun reiniciarCatalogo(db: SupportSQLiteDatabase) {
        db.execSQL("DELETE FROM detalle_venta")
        db.execSQL("DELETE FROM ventas")
        db.execSQL("DELETE FROM productos")
        db.execSQL("DELETE FROM proveedores")
        db.execSQL(
            "DELETE FROM sqlite_sequence WHERE name IN " +
                "('detalle_venta', 'ventas', 'productos', 'proveedores')"
        )
        sembrarCatalogo(db)
    }

    fun sembrarCatalogo(db: SupportSQLiteDatabase) {
        val ranchoLosAltos = insertarProveedor(db, "Rancho Los Altos", "Cebolla y Papa", "477 123 4567", "Lunes y Jueves")
        val huertaSanMiguel = insertarProveedor(db, "Huerta San Miguel", "Aguacate y Limón", "477 987 6543", "Martes y Viernes")
        val invernaderos = insertarProveedor(db, "Invernaderos del Bajío", "Jitomate y Chile", "477 555 0192", "Miércoles")

        val cebolla = insertarProducto(db, "Cebolla Blanca", "Verdura", 24.0, 18.5, "kg", 5.0, ranchoLosAltos)
        val jitomate = insertarProducto(db, "Jitomate Saladet", "Verdura", 28.0, 4.0, "kg", 6.0, invernaderos)
        val aguacate = insertarProducto(db, "Aguacate Hass", "Fruta", 68.0, 12.0, "kg", 4.0, huertaSanMiguel)
        insertarProducto(db, "Limón Colima", "Fruta", 32.0, 3.5, "kg", 5.0, huertaSanMiguel)
        val cilantro = insertarProducto(db, "Cilantro Fresco", "Hierbas", 10.0, 15.0, "manojo", 5.0, null)

        insertarVenta(
            db, horaDeHoy(9, 15),
            Linea(cebolla, "Cebolla Blanca", 24.0, 2.0, "kg"),
            Linea(jitomate, "Jitomate Saladet", 28.0, 1.5, "kg")
        )
        insertarVenta(
            db, horaDeHoy(10, 40),
            Linea(aguacate, "Aguacate Hass", 68.0, 1.0, "kg"),
            Linea(cilantro, "Cilantro Fresco", 10.0, 2.0, "manojo")
        )
    }


    private class Linea(
        val productoId: Long,
        val nombre: String,
        val precio: Double,
        val cantidad: Double,
        val unidad: String
    )

    private fun horaDeHoy(hora: Int, minuto: Int): Long =
        LocalDate.now().atTime(hora, minuto).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun insertarProveedor(
        db: SupportSQLiteDatabase,
        nombre: String,
        suministro: String,
        telefono: String,
        diaEntrega: String
    ): Long = db.insert(
        "proveedores",
        SQLiteDatabase.CONFLICT_ABORT,
        contentValuesOf(
            "nombre" to nombre,
            "contacto" to "",
            "telefono" to telefono,
            "correo" to "",
            "direccion" to "",
            "suministro" to suministro,
            "diaEntrega" to diaEntrega
        )
    )

    private fun insertarProducto(
        db: SupportSQLiteDatabase,
        nombre: String,
        categoria: String,
        precio: Double,
        existencia: Double,
        unidad: String,
        stockMinimo: Double,
        proveedorId: Long?
    ): Long = db.insert(
        "productos",
        SQLiteDatabase.CONFLICT_ABORT,
        contentValuesOf(
            "nombre" to nombre,
            "descripcion" to "",
            "precio" to precio,
            "unidad" to unidad,
            "existencia" to existencia,
            "categoria" to categoria,
            "proveedorId" to proveedorId,
            "stockMinimo" to stockMinimo
        )
    )

    private fun insertarVenta(db: SupportSQLiteDatabase, fecha: Long, vararg lineas: Linea) {
        val ventaId = db.insert(
            "ventas",
            SQLiteDatabase.CONFLICT_ABORT,
            contentValuesOf(
                "fecha" to fecha,
                "total" to lineas.sumOf { it.precio * it.cantidad },
                "metodoPago" to "Efectivo"
            )
        )
        lineas.forEach { l ->
            db.insert(
                "detalle_venta",
                SQLiteDatabase.CONFLICT_ABORT,
                contentValuesOf(
                    "ventaId" to ventaId,
                    "productoId" to l.productoId,
                    "nombreProducto" to l.nombre,
                    "precioUnitario" to l.precio,
                    "cantidad" to l.cantidad,
                    "subtotal" to l.precio * l.cantidad,
                    "unidad" to l.unidad
                )
            )
        }
    }
}

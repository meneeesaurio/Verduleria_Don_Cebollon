package org.utl.verduleria_don_cebollon.data.venta

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
abstract class VentaDAO {


    @Transaction
    @Query("SELECT * FROM ventas ORDER BY fecha DESC")
    abstract fun obtenerTodas(): Flow<List<VentaConDetalles>>

    @Transaction
    @Query("SELECT * FROM ventas WHERE id = :id")
    abstract suspend fun obtenerPorId(id: Int): VentaConDetalles?

    @Query("SELECT * FROM detalle_venta WHERE ventaId = :ventaId")
    abstract suspend fun obtenerDetalles(ventaId: Int): List<DetalleVenta>


    @Insert
    abstract suspend fun insertarVenta(venta: Venta): Long

    @Insert
    abstract suspend fun insertarDetalles(detalles: List<DetalleVenta>)

    @Update
    abstract suspend fun actualizarVenta(venta: Venta)

    @Query("DELETE FROM detalle_venta WHERE ventaId = :ventaId")
    abstract suspend fun eliminarDetalles(ventaId: Int)

    @Delete
    abstract suspend fun eliminarVenta(venta: Venta)

    @Query(
        "UPDATE productos SET existencia = existencia - :cantidad " +
        "WHERE id = :productoId AND existencia + 0.000001 >= :cantidad"
    )
    abstract suspend fun descontarExistencia(productoId: Int, cantidad: Double): Int

    @Query("UPDATE productos SET existencia = existencia + :cantidad WHERE id = :productoId")
    abstract suspend fun devolverExistencia(productoId: Int, cantidad: Double)


    @Transaction
    open suspend fun registrarVenta(venta: Venta, detalles: List<DetalleVenta>): Long {
        require(detalles.isNotEmpty()) { "La venta debe tener al menos un producto" }
        val lineas = normalizar(detalles)
        val ventaId = insertarVenta(venta.copy(id = 0, total = lineas.sumOf { it.subtotal }))
        val nuevas = lineas.map { it.copy(id = 0, ventaId = ventaId.toInt()) }
        restarExistencia(nuevas)
        insertarDetalles(nuevas)
        return ventaId
    }

    @Transaction
    open suspend fun modificarVenta(venta: Venta, detalles: List<DetalleVenta>) {
        require(detalles.isNotEmpty()) { "La venta debe tener al menos un producto" }
        val lineas = normalizar(detalles)
        sumarExistencia(obtenerDetalles(venta.id))
        eliminarDetalles(venta.id)
        val nuevas = lineas.map { it.copy(id = 0, ventaId = venta.id) }
        restarExistencia(nuevas)
        insertarDetalles(nuevas)
        actualizarVenta(venta.copy(total = lineas.sumOf { it.subtotal }))
    }

    @Transaction
    open suspend fun eliminarVentaCompleta(venta: Venta) {
        sumarExistencia(obtenerDetalles(venta.id))
        eliminarVenta(venta)
    }


    private fun normalizar(detalles: List<DetalleVenta>): List<DetalleVenta> =
        detalles.map { it.copy(subtotal = it.precioUnitario * it.cantidad) }

    private suspend fun restarExistencia(detalles: List<DetalleVenta>) {
        for (d in detalles) {
            val productoId = d.productoId ?: continue
            if (descontarExistencia(productoId, d.cantidad) == 0) {
                throw IllegalStateException("No hay existencia suficiente de ${d.nombreProducto}")
            }
        }
    }

    private suspend fun sumarExistencia(detalles: List<DetalleVenta>) {
        for (d in detalles) {
            val productoId = d.productoId ?: continue
            devolverExistencia(productoId, d.cantidad)
        }
    }
}

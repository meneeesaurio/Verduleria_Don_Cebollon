package org.utl.verduleria_don_cebollon.data.venta

import kotlinx.coroutines.flow.Flow

class VentaRepository(
    private val ventaDAO: VentaDAO
) {
    fun obtenerTodas(): Flow<List<VentaConDetalles>> {
        return ventaDAO.obtenerTodas()
    }

    suspend fun obtenerPorId(id: Int): VentaConDetalles? {
        return ventaDAO.obtenerPorId(id)
    }

    suspend fun insertar(venta: Venta, detalles: List<DetalleVenta>) {
        ventaDAO.registrarVenta(venta, detalles)
    }

    suspend fun actualizar(venta: Venta, detalles: List<DetalleVenta>) {
        ventaDAO.modificarVenta(venta, detalles)
    }

    suspend fun eliminar(venta: Venta) {
        ventaDAO.eliminarVentaCompleta(venta)
    }
}

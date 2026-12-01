package org.utl.verduleria_don_cebollon.data.producto

import kotlinx.coroutines.flow.Flow

class ProductoRepository(
    private val productoDAO: ProductoDAO
) {
    fun obtenerTodos(): Flow<List<Producto>> {
        return productoDAO.obtenerTodos()
    }

    fun obtenerPorProveedor(proveedorId: Int): Flow<List<Producto>> {
        return productoDAO.obtenerPorProveedor(proveedorId)
    }

    suspend fun obtenerPorId(id: Int): Producto? {
        return productoDAO.obtenerPorId(id)
    }

    suspend fun insertar(producto: Producto) {
        productoDAO.insertar(producto)
    }

    suspend fun actualizar(producto: Producto) {
        productoDAO.actualizar(producto)
    }

    suspend fun eliminar(producto: Producto) {
        productoDAO.eliminar(producto)
    }
}

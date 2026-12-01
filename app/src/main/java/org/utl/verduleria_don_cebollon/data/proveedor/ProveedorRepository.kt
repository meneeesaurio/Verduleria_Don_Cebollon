package org.utl.verduleria_don_cebollon.data.proveedor

import kotlinx.coroutines.flow.Flow

class ProveedorRepository(
    private val proveedorDAO: ProveedorDAO
) {
    fun obtenerTodos(): Flow<List<Proveedor>> {
        return proveedorDAO.obtenerTodos()
    }

    suspend fun obtenerPorId(id: Int): Proveedor? {
        return proveedorDAO.obtenerPorId(id)
    }

    suspend fun insertar(proveedor: Proveedor) {
        proveedorDAO.insertar(proveedor)
    }

    suspend fun actualizar(proveedor: Proveedor) {
        proveedorDAO.actualizar(proveedor)
    }

    suspend fun eliminar(proveedor: Proveedor) {
        proveedorDAO.eliminar(proveedor)
    }
}

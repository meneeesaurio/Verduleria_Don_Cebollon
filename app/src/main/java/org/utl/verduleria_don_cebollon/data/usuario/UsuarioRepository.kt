package org.utl.verduleria_don_cebollon.data.usuario

import android.database.sqlite.SQLiteConstraintException

class UsuarioRepository(
    private val usuarioDAO: UsuarioDAO
) {
    suspend fun validar(nombre: String, clave: String): Usuario? {
        val usuario = usuarioDAO.obtenerPorNombre(nombre) ?: return null
        return if (Seguridad.hash(clave, usuario.sal) == usuario.claveHash) usuario else null
    }

    suspend fun registrar(nombre: String, clave: String): Usuario? {
        val sal = Seguridad.nuevaSal()
        val nuevo = Usuario(nombre = nombre, sal = sal, claveHash = Seguridad.hash(clave, sal))
        return try {
            nuevo.copy(id = usuarioDAO.insertar(nuevo).toInt())
        } catch (e: SQLiteConstraintException) {
            null
        }
    }
}

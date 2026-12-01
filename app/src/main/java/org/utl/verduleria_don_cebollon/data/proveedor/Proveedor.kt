package org.utl.verduleria_don_cebollon.data.proveedor

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "proveedores")
data class Proveedor(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val contacto: String = "",
    val telefono: String,
    val correo: String = "",
    val direccion: String = "",
    val suministro: String = "",
    val diaEntrega: String = ""
)

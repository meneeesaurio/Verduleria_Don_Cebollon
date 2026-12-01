package org.utl.verduleria_don_cebollon.data.producto

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import org.utl.verduleria_don_cebollon.data.proveedor.Proveedor

@Entity(
    tableName = "productos",
    foreignKeys = [
        ForeignKey(
            entity = Proveedor::class,
            parentColumns = ["id"],
            childColumns = ["proveedorId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("proveedorId")]
)
data class Producto(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val descripcion: String = "",
    val precio: Double,
    val unidad: String,
    val existencia: Double,
    val categoria: String = "General",
    val proveedorId: Int? = null,
    val stockMinimo: Double = 5.0
)

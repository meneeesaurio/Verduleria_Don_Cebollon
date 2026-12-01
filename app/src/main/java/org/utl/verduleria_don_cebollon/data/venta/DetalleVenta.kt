package org.utl.verduleria_don_cebollon.data.venta

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import org.utl.verduleria_don_cebollon.data.producto.Producto

@Entity(
    tableName = "detalle_venta",
    foreignKeys = [
        ForeignKey(
            entity = Venta::class,
            parentColumns = ["id"],
            childColumns = ["ventaId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Producto::class,
            parentColumns = ["id"],
            childColumns = ["productoId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("ventaId"), Index("productoId")]
)
data class DetalleVenta(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val ventaId: Int = 0,
    val productoId: Int?,
    val nombreProducto: String,
    val precioUnitario: Double,
    val cantidad: Double,
    val subtotal: Double = precioUnitario * cantidad,
    @ColumnInfo(defaultValue = "kg")
    val unidad: String = "kg"
)

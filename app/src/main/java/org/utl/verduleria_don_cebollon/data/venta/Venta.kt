package org.utl.verduleria_don_cebollon.data.venta

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ventas")
data class Venta(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fecha: Long = System.currentTimeMillis(),
    val total: Double = 0.0,
    val metodoPago: String = "Efectivo"
)

package org.utl.verduleria_don_cebollon.data.venta

import androidx.room.Embedded
import androidx.room.Relation

data class VentaConDetalles(
    @Embedded
    val venta: Venta,
    @Relation(
        parentColumn = "id",
        entityColumn = "ventaId"
    )
    val detalles: List<DetalleVenta>
)

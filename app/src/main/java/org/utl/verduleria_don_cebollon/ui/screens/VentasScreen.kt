package org.utl.verduleria_don_cebollon.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.utl.verduleria_don_cebollon.model.DetalleTicket
import org.utl.verduleria_don_cebollon.model.DonCebollinState
import org.utl.verduleria_don_cebollon.model.TicketVenta
import org.utl.verduleria_don_cebollon.ui.components.EmptyState
import org.utl.verduleria_don_cebollon.ui.components.IconBadge
import org.utl.verduleria_don_cebollon.ui.components.SummaryCard
import org.utl.verduleria_don_cebollon.ui.components.donCardBorder
import org.utl.verduleria_don_cebollon.ui.components.SwipeToDeleteItem
import java.util.Locale

@Composable
fun VentasScreen(
    state: DonCebollinState,
    onNotify: (String) -> Unit,
) {
    var selectedTicket by remember { mutableStateOf<TicketVenta?>(null) }
    var showNewSaleDialog by remember { mutableStateOf(value = false) }
    val en = state.isEnglish

    Box(modifier = Modifier.fillMaxSize()) {
        if (state.tickets.isEmpty()) {
            EmptyState(
                icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                text = if (en) "No tickets registered.\nTap “New sale” to charge your first one." else "No hay tickets registrados.\nToca «Nueva venta» para cobrar el primero.",
                modifier = Modifier.align(Alignment.Center),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "resumen") {
                    SummaryCard(
                        label = if (en) "Total sold" else "Total vendido",
                        value = "$${String.format(Locale.US, "%.2f", state.tickets.sumOf { it.total })}",
                        caption = if (en) "${state.tickets.size} tickets" else "${state.tickets.size} tickets registrados",
                        icon = Icons.Outlined.PointOfSale,
                    )
                }
                items(items = state.tickets, key = { it.id }) { ticket ->
                    SwipeToDeleteItem(
                        onDelete = {
                            state.eliminarTicket(ticket)
                            onNotify(if (en) "Ticket deleted" else "Ticket eliminado")
                        },
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedTicket = ticket },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            ),
                            border = donCardBorder(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    IconBadge(icon = Icons.AutoMirrored.Outlined.ReceiptLong)
                                    Column {
                                        Text(
                                            text = ticket.folio,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = "${ticket.fecha} · ${ticket.items.size} prod.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Text(
                                    text = "$${String.format(Locale.US, "%.2f", ticket.total)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showNewSaleDialog = true },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text(if (en) "New sale" else "Nueva venta") },
            shape = RoundedCornerShape(18.dp),
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
        )
    }

    selectedTicket?.let { ticket ->
        AlertDialog(
            onDismissRequest = { selectedTicket = null },
            icon = { Icon(Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null) },
            shape = RoundedCornerShape(28.dp),
            title = { Text(ticket.folio, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ticket.items.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${item.nombre} (${item.cantidad} ${item.unidad})",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "$${String.format(Locale.US, "%.2f", item.subtotal)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Total",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "$${String.format(Locale.US, "%.2f", ticket.total)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedTicket = null }) {
                    Text(if (en) "Close" else "Cerrar")
                }
            },
        )
    }

    if (showNewSaleDialog) {
        val cantidades = remember { mutableStateMapOf<Int, Double>() }
        var errorVenta by remember { mutableStateOf<String?>(null) }
        var guardando by remember { mutableStateOf(value = false) }
        val totalActual = state.productos.sumOf { prod ->
            (cantidades[prod.id] ?: 0.0) * prod.precio
        }

        AlertDialog(
            onDismissRequest = { showNewSaleDialog = false },
            icon = { Icon(Icons.Outlined.ShoppingCart, contentDescription = null) },
            shape = RoundedCornerShape(28.dp),
            title = { Text(if (en) "New Sale" else "Nueva Venta", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.productos.forEach { prod ->
                        val qty = cantidades[prod.id] ?: 0.0
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(prod.nombre, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = "$${prod.precio}/${prod.unidad} · Disp: ${prod.stock}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        if (qty > 0.0) cantidades[prod.id] = (qty - 0.5).coerceAtLeast(0.0)
                                    },
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Restar")
                                }
                                Text(
                                    text = String.format(Locale.US, "%.1f", qty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                IconButton(
                                    onClick = {
                                        if ((qty + 0.5) <= prod.stock) cantidades[prod.id] = qty + 0.5
                                    },
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Sumar")
                                }
                            }
                        }
                    }
                    if (errorVenta != null) {
                        Text(
                            text = errorVenta!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Total", fontWeight = FontWeight.Bold)
                        Text(
                            text = "$${String.format(Locale.US, "%.2f", totalActual)}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = totalActual > 0.0 && !guardando,
                    onClick = {
                        val detalles = state.productos.mapNotNull { prod ->
                            val q = cantidades[prod.id] ?: 0.0
                            if (q > 0.0) DetalleTicket(prod.nombre, q, prod.unidad, prod.precio, prod.id) else null
                        }
                        guardando = true
                        state.registrarVenta(detalles) { error ->
                            guardando = false
                            if (error == null) {
                                showNewSaleDialog = false
                                onNotify(if (en) "Sale completed" else "Venta registrada")
                            } else {
                                errorVenta = error
                            }
                        }
                    },
                ) {
                    Text(if (en) "Charge" else "Cobrar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewSaleDialog = false }) {
                    Text(if (en) "Cancel" else "Cancelar")
                }
            },
        )
    }
}

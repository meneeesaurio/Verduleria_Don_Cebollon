package org.utl.verduleria_don_cebollon.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.utl.verduleria_don_cebollon.model.DonCebollinState
import org.utl.verduleria_don_cebollon.model.Producto
import org.utl.verduleria_don_cebollon.ui.components.EmptyState
import org.utl.verduleria_don_cebollon.ui.components.IconBadge
import org.utl.verduleria_don_cebollon.ui.components.donCardBorder
import org.utl.verduleria_don_cebollon.ui.components.SwipeToDeleteItem

@Composable
fun InventarioScreen(
    state: DonCebollinState,
    onNotify: (String) -> Unit,
) {
    var soloStockBajo by remember { mutableStateOf(value = false) }
    var productoEnEdicion by remember { mutableStateOf<Producto?>(null) }
    var mostrarDialogo by remember { mutableStateOf(value = false) }
    val en = state.isEnglish

    val listaFiltrada = if (soloStockBajo) {
        state.productos.filter { it.stock <= it.stockMinimo }
    } else {
        state.productos
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = !soloStockBajo,
                    onClick = { soloStockBajo = false },
                    label = { Text(if (en) "All (${state.productos.size})" else "Todos (${state.productos.size})") },
                    leadingIcon = if (!soloStockBajo) {
                        { Icon(Icons.Default.Check, contentDescription = null) }
                    } else null,
                )
                FilterChip(
                    selected = soloStockBajo,
                    onClick = { soloStockBajo = true },
                    label = {
                        Text(
                            if (en) "Low Stock (${state.productos.count { it.stock <= it.stockMinimo }})"
                            else "Stock Bajo (${state.productos.count { it.stock <= it.stockMinimo }})",
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                    leadingIcon = if (soloStockBajo) {
                        { Icon(Icons.Default.Check, contentDescription = null) }
                    } else null,
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(items = listaFiltrada, key = { it.id }) { prod ->
                    val bajo = prod.stock <= prod.stockMinimo
                    SwipeToDeleteItem(
                        onDelete = {
                            state.eliminarProducto(prod)
                            onNotify(if (en) "Product deleted" else "Producto eliminado")
                        },
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    productoEnEdicion = prod
                                    mostrarDialogo = true
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            ),
                            border = donCardBorder(),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        IconBadge(
                                            icon = if (bajo) Icons.Outlined.WarningAmber else Icons.Outlined.Eco,
                                            container = if (bajo) {
                                                MaterialTheme.colorScheme.errorContainer
                                            } else {
                                                MaterialTheme.colorScheme.primaryContainer
                                            },
                                            content = if (bajo) {
                                                MaterialTheme.colorScheme.onErrorContainer
                                            } else {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            },
                                        )
                                        Column {
                                            Text(
                                                text = prod.nombre,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            Text(
                                                text = "$${prod.precio} / ${prod.unidad}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (bajo) {
                                            MaterialTheme.colorScheme.errorContainer
                                        } else {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        },
                                    ) {
                                        Text(
                                            text = "${prod.stock} ${prod.unidad}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (bajo) {
                                                MaterialTheme.colorScheme.onErrorContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            },
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                LinearProgressIndicator(
                                    progress = {
                                        (prod.stock / (prod.stockMinimo * 3.0).coerceAtLeast(1.0))
                                            .toFloat()
                                            .coerceIn(0.04f, 1f)
                                    },
                                    color = if (bajo) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50)),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (listaFiltrada.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.Inventory2,
                text = if (soloStockBajo) {
                    if (en) "All products are well stocked" else "Todos los productos tienen buen stock"
                } else {
                    if (en) "No products yet" else "Aún no hay productos"
                },
                modifier = Modifier.align(Alignment.Center),
            )
        }

        ExtendedFloatingActionButton(
            onClick = {
                productoEnEdicion = null
                mostrarDialogo = true
            },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text(if (en) "Add product" else "Agregar producto") },
            shape = RoundedCornerShape(18.dp),
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
        )
    }

    if (mostrarDialogo) {
        var nombre by remember { mutableStateOf(productoEnEdicion?.nombre ?: "") }
        var precio by remember { mutableStateOf(productoEnEdicion?.precio?.toString() ?: "") }
        var stock by remember { mutableStateOf(productoEnEdicion?.stock?.toString() ?: "") }
        var unidad by remember { mutableStateOf(productoEnEdicion?.unidad ?: "kg") }

        val canSave = nombre.isNotBlank() && (precio.toDoubleOrNull() != null) && (stock.toDoubleOrNull() != null)

        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            icon = { Icon(Icons.Outlined.Eco, contentDescription = null) },
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    if (productoEnEdicion == null) {
                        if (en) "New Product" else "Nuevo Producto"
                    } else {
                        if (en) "Edit Product" else "Editar Producto"
                    },
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text(if (en) "Name" else "Nombre") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = precio,
                        onValueChange = { precio = it },
                        label = { Text(if (en) "Price ($)" else "Precio ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = stock,
                        onValueChange = { stock = it },
                        label = { Text(if (en) "Available Stock" else "Existencias") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = unidad,
                        onValueChange = { unidad = it },
                        label = { Text(if (en) "Unit (kg, pza, manojo)" else "Unidad (kg, pza, manojo)") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = canSave,
                    onClick = {
                        state.agregarOEditarProducto(
                            Producto(
                                id = productoEnEdicion?.id ?: 0,
                                nombre = nombre.trim(),
                                precio = precio.toDouble(),
                                stock = stock.toDouble(),
                                unidad = unidad.ifBlank { "kg" },
                            ),
                        )
                        mostrarDialogo = false
                        onNotify(if (en) "Inventory updated" else "Inventario actualizado")
                    },
                ) {
                    Text(if (en) "Save" else "Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) {
                    Text(if (en) "Cancel" else "Cancelar")
                }
            },
        )
    }
}

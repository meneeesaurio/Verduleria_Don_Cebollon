package org.utl.verduleria_don_cebollon.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.utl.verduleria_don_cebollon.model.DonCebollinState
import org.utl.verduleria_don_cebollon.model.Proveedor
import org.utl.verduleria_don_cebollon.ui.components.EmptyState
import org.utl.verduleria_don_cebollon.ui.components.IconBadge
import org.utl.verduleria_don_cebollon.ui.components.donCardBorder
import org.utl.verduleria_don_cebollon.ui.components.SwipeToDeleteItem

@Composable
fun ProveedoresScreen(
    state: DonCebollinState,
    onNotify: (String) -> Unit,
) {
    var proveedorEnEdicion by remember { mutableStateOf<Proveedor?>(null) }
    var mostrarDialogo by remember { mutableStateOf(value = false) }
    val en = state.isEnglish

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(items = state.proveedores, key = { it.id }) { prov ->
                SwipeToDeleteItem(
                    onDelete = {
                        state.eliminarProveedor(prov)
                        onNotify(if (en) "Supplier deleted" else "Proveedor eliminado")
                    },
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                proveedorEnEdicion = prov
                                mostrarDialogo = true
                            },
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
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconBadge(icon = Icons.Outlined.LocalShipping)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = prov.nombre,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                ) {
                                    Text(
                                        text = prov.suministro,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        Icons.Outlined.Phone,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = prov.telefono,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        Icons.Outlined.CalendarMonth,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                        tint = MaterialTheme.colorScheme.tertiary,
                                    )
                                    Text(
                                        text = prov.diaEntrega,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (state.proveedores.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.LocalShipping,
                text = if (en) "No suppliers yet" else "Aún no hay proveedores",
                modifier = Modifier.align(Alignment.Center),
            )
        }

        ExtendedFloatingActionButton(
            onClick = {
                proveedorEnEdicion = null
                mostrarDialogo = true
            },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text(if (en) "Add supplier" else "Agregar proveedor") },
            shape = RoundedCornerShape(18.dp),
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
        )
    }

    if (mostrarDialogo) {
        var nombre by remember { mutableStateOf(proveedorEnEdicion?.nombre ?: "") }
        var suministro by remember { mutableStateOf(proveedorEnEdicion?.suministro ?: "") }
        var telefono by remember { mutableStateOf(proveedorEnEdicion?.telefono ?: "") }
        var diaEntrega by remember { mutableStateOf(proveedorEnEdicion?.diaEntrega ?: "") }

        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            icon = { Icon(Icons.Outlined.LocalShipping, contentDescription = null) },
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    if (proveedorEnEdicion == null) {
                        if (en) "New Supplier" else "Nuevo Proveedor"
                    } else {
                        if (en) "Edit Supplier" else "Editar Proveedor"
                    },
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text(if (en) "Supplier Name" else "Nombre del proveedor") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = suministro,
                        onValueChange = { suministro = it },
                        label = { Text(if (en) "Supplied Produce" else "Mercancía que surte") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { telefono = it },
                        label = { Text(if (en) "Phone" else "Teléfono") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = diaEntrega,
                        onValueChange = { diaEntrega = it },
                        label = { Text(if (en) "Delivery Days" else "Días de entrega") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = nombre.isNotBlank() && suministro.isNotBlank(),
                    onClick = {
                        state.agregarOEditarProveedor(
                            Proveedor(
                                id = proveedorEnEdicion?.id ?: 0,
                                nombre = nombre.trim(),
                                suministro = suministro.trim(),
                                telefono = telefono.trim(),
                                diaEntrega = diaEntrega.ifBlank { "Por definir" },
                            ),
                        )
                        mostrarDialogo = false
                        onNotify(if (en) "Supplier saved" else "Proveedor guardado")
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

package org.utl.verduleria_don_cebollon.model

import android.util.Log
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.utl.verduleria_don_cebollon.data.AppDatabase
import org.utl.verduleria_don_cebollon.data.CuentasDatabase
import org.utl.verduleria_don_cebollon.data.DatosIniciales
import org.utl.verduleria_don_cebollon.data.producto.ProductoRepository
import org.utl.verduleria_don_cebollon.data.proveedor.ProveedorRepository
import org.utl.verduleria_don_cebollon.data.usuario.Usuario
import org.utl.verduleria_don_cebollon.data.usuario.UsuarioRepository
import org.utl.verduleria_don_cebollon.data.venta.DetalleVenta
import org.utl.verduleria_don_cebollon.data.venta.Venta
import org.utl.verduleria_don_cebollon.data.venta.VentaConDetalles
import org.utl.verduleria_don_cebollon.data.venta.VentaRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.utl.verduleria_don_cebollon.data.producto.Producto as ProductoEntity
import org.utl.verduleria_don_cebollon.data.proveedor.Proveedor as ProveedorEntity



data class Producto(
    val id: Int,
    val nombre: String,
    val precio: Double,
    val stock: Double,
    val unidad: String,
    val stockMinimo: Double = 5.0,
)

data class Proveedor(
    val id: Int,
    val nombre: String,
    val suministro: String,
    val telefono: String,
    val diaEntrega: String,
)

data class DetalleTicket(
    val nombre: String,
    val cantidad: Double,
    val unidad: String,
    val precioUnitario: Double,
    val productoId: Int? = null,
) {
    val subtotal: Double get() = cantidad * precioUnitario
}

data class TicketVenta(
    val id: Int,
    val folio: String,
    val fecha: String,
    val items: List<DetalleTicket>,
) {
    val total: Double get() = items.sumOf { it.subtotal }
}

class DonCebollinState(
    systemDark: Boolean,
    cuentasDb: CuentasDatabase,
    private val abrirBaseDeUsuario: (usuarioId: Int, sembrarEjemplo: Boolean) -> AppDatabase,
    private val scope: CoroutineScope,
) {
    var isDarkTheme by mutableStateOf(systemDark)
    var isEnglish by mutableStateOf(value = false)
    var currentUser by mutableStateOf<String?>(null)

    private val usuarioRepo = UsuarioRepository(cuentasDb.usuarioDao())

    private class Sesion(
        val db: AppDatabase,
        val productos: ProductoRepository,
        val proveedores: ProveedorRepository,
        val ventas: VentaRepository,
        val jobs: List<Job>,
    )

    private var sesion: Sesion? = null

    private var productosDb: List<ProductoEntity> = emptyList()
    private var proveedoresDb: List<ProveedorEntity> = emptyList()
    private var ventasDb by mutableStateOf<List<VentaConDetalles>>(emptyList())

    var productos by mutableStateOf<List<Producto>>(emptyList())
        private set
    var proveedores by mutableStateOf<List<Proveedor>>(emptyList())
        private set

    val tickets: List<TicketVenta> by derivedStateOf {
        ventasDb.map { it.aTicket(isEnglish) }
    }


    fun iniciarSesion(usuario: String, contrasena: String, onResult: (Boolean) -> Unit) {
        val u = usuario.trim()
        scope.launch {
            val ok = try {
                val cuenta = if (u.isNotEmpty()) usuarioRepo.validar(u, contrasena) else null
                if (cuenta != null) abrirSesion(cuenta)
                cuenta != null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "No se pudo iniciar sesión", e)
                false
            }
            onResult(ok)
        }
    }

    fun registrarUsuario(usuario: String, contrasena: String, onResult: (Boolean) -> Unit) {
        val u = usuario.trim()
        if (u.isBlank() || contrasena.isBlank()) {
            onResult(false)
            return
        }
        scope.launch {
            val ok = try {
                val cuenta = usuarioRepo.registrar(u, contrasena)
                if (cuenta != null) abrirSesion(cuenta)
                cuenta != null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "No se pudo registrar el usuario", e)
                false
            }
            onResult(ok)
        }
    }

    private suspend fun abrirSesion(cuenta: Usuario) {
        cerrarSesion()
        val db = withContext(Dispatchers.IO) {
            abrirBaseDeUsuario(cuenta.id, cuenta.nombre == DatosIniciales.USUARIO_DEMO)
                .also { it.openHelper.writableDatabase }
        }
        val productoRepo = ProductoRepository(db.productoDao())
        val proveedorRepo = ProveedorRepository(db.proveedorDao())
        val ventaRepo = VentaRepository(db.ventaDao())
        val jobs = listOf(
            scope.launch {
                productoRepo.obtenerTodos().collect { lista ->
                    productosDb = lista
                    productos = lista.map { it.aModelo() }
                }
            },
            scope.launch {
                proveedorRepo.obtenerTodos().collect { lista ->
                    proveedoresDb = lista
                    proveedores = lista.map { it.aModelo() }
                }
            },
            scope.launch {
                ventaRepo.obtenerTodas().collect { lista -> ventasDb = lista }
            },
        )
        sesion = Sesion(db, productoRepo, proveedorRepo, ventaRepo, jobs)
        currentUser = cuenta.nombre
    }

    fun cerrarSesion() {
        sesion?.jobs?.forEach { it.cancel() }
        sesion = null
        currentUser = null
        productosDb = emptyList()
        proveedoresDb = emptyList()
        ventasDb = emptyList()
        productos = emptyList()
        proveedores = emptyList()
    }


    fun restaurarDatos(onListo: () -> Unit = {}) {
        val s = sesion ?: return
        lanzar {
            s.db.restaurarDatosDePrueba()
            onListo()
        }
    }


    fun agregarOEditarProducto(producto: Producto) {
        val s = sesion ?: return
        lanzar {
            val actual = productosDb.firstOrNull { it.id == producto.id }
            if (actual != null) {
                s.productos.actualizar(
                    actual.copy(
                        nombre = producto.nombre,
                        precio = producto.precio,
                        existencia = producto.stock,
                        unidad = producto.unidad,
                    ),
                )
            } else {
                s.productos.insertar(
                    ProductoEntity(
                        nombre = producto.nombre,
                        precio = producto.precio,
                        unidad = producto.unidad,
                        existencia = producto.stock,
                        stockMinimo = producto.stockMinimo,
                    ),
                )
            }
        }
    }

    fun eliminarProducto(producto: Producto) {
        val s = sesion ?: return
        lanzar {
            productosDb.firstOrNull { it.id == producto.id }?.let { s.productos.eliminar(it) }
        }
    }


    fun agregarOEditarProveedor(proveedor: Proveedor) {
        val s = sesion ?: return
        lanzar {
            val actual = proveedoresDb.firstOrNull { it.id == proveedor.id }
            if (actual != null) {
                s.proveedores.actualizar(
                    actual.copy(
                        nombre = proveedor.nombre,
                        suministro = proveedor.suministro,
                        telefono = proveedor.telefono,
                        diaEntrega = proveedor.diaEntrega,
                    ),
                )
            } else {
                s.proveedores.insertar(
                    ProveedorEntity(
                        nombre = proveedor.nombre,
                        suministro = proveedor.suministro,
                        telefono = proveedor.telefono,
                        diaEntrega = proveedor.diaEntrega,
                    ),
                )
            }
        }
    }

    fun eliminarProveedor(proveedor: Proveedor) {
        val s = sesion ?: return
        lanzar {
            proveedoresDb.firstOrNull { it.id == proveedor.id }?.let { s.proveedores.eliminar(it) }
        }
    }


    fun registrarVenta(detalles: List<DetalleTicket>, onResult: (String?) -> Unit) {
        if (detalles.isEmpty()) {
            onResult(null)
            return
        }
        val s = sesion ?: run {
            onResult(if (isEnglish) "No active session" else "No hay una sesión activa")
            return
        }
        scope.launch {
            try {
                s.ventas.insertar(
                    Venta(),
                    detalles.map {
                        DetalleVenta(
                            productoId = it.productoId,
                            nombreProducto = it.nombre,
                            precioUnitario = it.precioUnitario,
                            cantidad = it.cantidad,
                            unidad = it.unidad,
                        )
                    },
                )
                onResult(null)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "No se pudo registrar la venta", e)
                onResult(
                    if (isEnglish) "Not enough stock to complete the sale"
                    else e.message ?: "No se pudo registrar la venta",
                )
            }
        }
    }

    fun eliminarTicket(ticket: TicketVenta) {
        val s = sesion ?: return
        lanzar {
            ventasDb.firstOrNull { it.venta.id == ticket.id }?.let { s.ventas.eliminar(it.venta) }
        }
    }


    private fun lanzar(bloque: suspend () -> Unit) {
        scope.launch {
            try {
                bloque()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error al acceder a la base de datos", e)
            }
        }
    }

    private companion object {
        const val TAG = "DonCebollin"
    }
}



private fun ProductoEntity.aModelo() = Producto(
    id = id,
    nombre = nombre,
    precio = precio,
    stock = existencia,
    unidad = unidad,
    stockMinimo = stockMinimo,
)

private fun ProveedorEntity.aModelo() = Proveedor(
    id = id,
    nombre = nombre,
    suministro = suministro,
    telefono = telefono,
    diaEntrega = diaEntrega,
)

private fun VentaConDetalles.aTicket(en: Boolean) = TicketVenta(
    id = venta.id,
    folio = "TK-${venta.id.toString().padStart(3, '0')}",
    fecha = formatearFecha(venta.fecha, en),
    items = detalles.sortedBy { it.id }.map {
        DetalleTicket(
            nombre = it.nombreProducto,
            cantidad = it.cantidad,
            unidad = it.unidad,
            precioUnitario = it.precioUnitario,
            productoId = it.productoId,
        )
    },
)

private fun formatearFecha(millis: Long, en: Boolean): String {
    val fechaHora = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
    val hora = DateTimeFormatter.ofPattern("hh:mm a", Locale.getDefault()).format(fechaHora)
    return if (fechaHora.toLocalDate() == LocalDate.now()) {
        "${if (en) "Today" else "Hoy"}, $hora"
    } else {
        "${DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault()).format(fechaHora)}, $hora"
    }
}

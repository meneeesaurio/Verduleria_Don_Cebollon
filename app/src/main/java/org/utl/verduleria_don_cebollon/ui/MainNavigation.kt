package org.utl.verduleria_don_cebollon.ui

import android.app.Application
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import org.utl.verduleria_don_cebollon.R
import org.utl.verduleria_don_cebollon.model.DonCebollinState
import org.utl.verduleria_don_cebollon.model.DonCebollinViewModel
import org.utl.verduleria_don_cebollon.ui.components.DonCebollinTheme
import org.utl.verduleria_don_cebollon.ui.screens.AjustesScreen
import org.utl.verduleria_don_cebollon.ui.screens.AuthScreen
import org.utl.verduleria_don_cebollon.ui.screens.InventarioScreen
import org.utl.verduleria_don_cebollon.ui.screens.ProveedoresScreen
import org.utl.verduleria_don_cebollon.ui.screens.VentasScreen
import kotlinx.coroutines.launch

private data class NavDestination(
    val labelEs: String,
    val labelEn: String,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector,
)

@Composable
fun DonCebollinApp() {
    val systemDark = isSystemInDarkTheme()
    val application = LocalContext.current.applicationContext as Application
    val viewModel: DonCebollinViewModel = viewModel(
        factory = viewModelFactory {
            initializer { DonCebollinViewModel(application, systemDark) }
        },
    )
    val appState = viewModel.state

    val context = LocalContext.current
    val sesionIniciada = appState.currentUser != null
    val isDark = appState.isDarkTheme
    DisposableEffect(isDark, sesionIniciada) {
        (context as? ComponentActivity)?.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                Color.TRANSPARENT,
                Color.TRANSPARENT,
            ) { sesionIniciada || isDark },
            navigationBarStyle = SystemBarStyle.auto(
                Color.TRANSPARENT,
                Color.TRANSPARENT,
            ) { isDark },
        )
        onDispose { }
    }

    DonCebollinTheme(darkTheme = appState.isDarkTheme) {
        if (appState.currentUser == null) {
            AuthScreen(state = appState)
        } else {
            MainScaffold(state = appState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScaffold(state: DonCebollinState) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val destinations = listOf(
        NavDestination("Ventas", "Sales", Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong),
        NavDestination("Inventario", "Inventory", Icons.Filled.Inventory2, Icons.Outlined.Inventory2),
        NavDestination("Proveedores", "Suppliers", Icons.Filled.LocalShipping, Icons.Outlined.LocalShipping),
        NavDestination("Ajustes", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings),
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    val title = if (state.isEnglish) {
                        destinations[selectedTab].labelEn
                    } else {
                        destinations[selectedTab].labelEs
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.logo_don_cebollin),
                            contentDescription = null,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                        Text(
                            text = "$title · Don Cebollín",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (state.isDarkTheme) {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    titleContentColor = if (state.isDarkTheme) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onPrimary
                    },
                ),
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                destinations.forEachIndexed { index, item ->
                    val selected = selectedTab == index
                    val label = if (state.isEnglish) item.labelEn else item.labelEs
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = if (selected) item.filledIcon else item.outlinedIcon,
                                contentDescription = label,
                            )
                        },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (selectedTab) {
                0 -> VentasScreen(state = state, onNotify = showMessage)
                1 -> InventarioScreen(state = state, onNotify = showMessage)
                2 -> ProveedoresScreen(state = state, onNotify = showMessage)
                3 -> AjustesScreen(
                    state = state,
                    onNotify = showMessage,
                    onLogout = state::cerrarSesion,
                )
            }
        }
    }
}

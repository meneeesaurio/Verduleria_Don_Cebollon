package org.utl.verduleria_don_cebollon.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.utl.verduleria_don_cebollon.R
import org.utl.verduleria_don_cebollon.model.DonCebollinState
import org.utl.verduleria_don_cebollon.ui.components.DonGradiente
import org.utl.verduleria_don_cebollon.ui.theme.DonCrema
import org.utl.verduleria_don_cebollon.ui.theme.DonLima

@Composable
fun AuthScreen(state: DonCebollinState) {
    var isRegisterMode by remember { mutableStateOf(value = false) }
    var usuario by remember { mutableStateOf("doncebollin") }
    var contrasena by remember { mutableStateOf("1234") }
    var verContrasena by remember { mutableStateOf(value = false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                    .background(DonGradiente)
                    .statusBarsPadding()
                    .padding(top = 28.dp, bottom = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.logo_don_cebollin),
                        contentDescription = "Don Cebollín",
                        modifier = Modifier
                            .size(148.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .background(DonCrema)
                            .padding(3.dp)
                            .clip(RoundedCornerShape(29.dp)),
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Don Cebollín",
                        style = MaterialTheme.typography.headlineMedium,
                        color = DonCrema,
                    )
                    Text(
                        text = if (state.isEnglish) "Fresh produce every day" else "Frescura todos los días",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DonLima,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 28.dp, bottom = 24.dp)
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = if (isRegisterMode) "Crear cuenta" else "Bienvenido",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (isRegisterMode) {
                        "Regístrate para administrar tu verdulería"
                    } else {
                        "Inicia sesión para continuar"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedTextField(
                            value = usuario,
                            onValueChange = {
                                usuario = it
                                errorMsg = null
                            },
                            label = { Text("Usuario") },
                            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        OutlinedTextField(
                            value = contrasena,
                            onValueChange = {
                                contrasena = it
                                errorMsg = null
                            },
                            label = { Text("Contraseña") },
                            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { verContrasena = !verContrasena }) {
                                    Icon(
                                        imageVector = if (verContrasena) {
                                            Icons.Outlined.VisibilityOff
                                        } else {
                                            Icons.Outlined.Visibility
                                        },
                                        contentDescription = if (verContrasena) {
                                            "Ocultar contraseña"
                                        } else {
                                            "Mostrar contraseña"
                                        },
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (verContrasena) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        if (errorMsg != null) {
                            Text(
                                text = errorMsg!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }

                        Button(
                            onClick = {
                                if (isRegisterMode) {
                                    state.registrarUsuario(usuario, contrasena) { ok ->
                                        if (!ok) errorMsg = "Usuario inválido o ya registrado"
                                    }
                                } else {
                                    state.iniciarSesion(usuario, contrasena) { ok ->
                                        if (!ok) errorMsg = "Usuario o contraseña incorrectos"
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                        ) {
                            Text(
                                text = if (isRegisterMode) "Crear cuenta" else "Iniciar sesión",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = {
                        isRegisterMode = !isRegisterMode
                        errorMsg = null
                        if (isRegisterMode) {
                            usuario = ""
                            contrasena = ""
                        } else {
                            usuario = "doncebollin"
                            contrasena = "1234"
                        }
                    },
                ) {
                    Text(
                        text = if (isRegisterMode) "Ya tengo cuenta" else "¿Nuevo aquí? Registrar",
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

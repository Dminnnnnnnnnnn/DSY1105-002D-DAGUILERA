package com.duoc.loginapp.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.duoc.loginapp.ui.theme.GuardianPalette
import com.duoc.loginapp.viewmodel.UsuarioViewModel

@Composable
fun CrearContrasenaScreen(
    navController: NavController,
    viewModel: UsuarioViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val usuarioPendiente = uiState.usuarioPendienteGoogle

    var clave by remember { mutableStateOf("") }
    var confirmarClave by remember { mutableStateOf("") }
    var claveVisible by remember { mutableStateOf(false) }
    var confirmarVisible by remember { mutableStateOf(false) }

    val cancelarYVolver = {
        viewModel.cancelarRegistroGoogle()
        navController.popBackStack()
    }

    BackHandler {
        cancelarYVolver()
    }

    LaunchedEffect(uiState.isLoggedIn, uiState.usuarioActual) {
        if (uiState.isLoggedIn && uiState.usuarioActual != null) {
            navController.navigate("main") {
                popUpTo("login") { inclusive = true }
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = GuardianPalette.Background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { cancelarYVolver() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Cancelar registro",
                        tint = GuardianPalette.TextPrimary
                    )
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text(
                        "Crear Contraseña",
                        color = GuardianPalette.TextPrimary,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Paso final para asegurar tu cuenta de Google",
                        color = GuardianPalette.TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Tarjeta con los datos obtenidos de Google
            Card(
                colors = CardDefaults.cardColors(containerColor = GuardianPalette.SurfaceCard),
                border = BorderStroke(1.dp, GuardianPalette.BorderSubtle),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(GuardianPalette.PrimaryCyan, GuardianPalette.SecondaryIndigo)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = usuarioPendiente?.nombre ?: "Usuario Google",
                            color = GuardianPalette.TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = usuarioPendiente?.correo ?: "",
                            color = GuardianPalette.PrimaryCyan,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            Text(
                text = "Define una clave de acceso local. Podrás entrar con tu botón de Google o escribiendo este correo y tu nueva contraseña.",
                color = GuardianPalette.TextSecondary,
                style = MaterialTheme.typography.bodySmall
            )

            OutlinedTextField(
                value = clave,
                onValueChange = {
                    clave = it
                    viewModel.limpiarError()
                },
                label = { Text("Nueva contraseña (mín. 6 caracteres)") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                singleLine = true,
                visualTransformation = if (claveVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { claveVisible = !claveVisible }) {
                        Icon(
                            if (claveVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = null
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = confirmarClave,
                onValueChange = {
                    confirmarClave = it
                    viewModel.limpiarError()
                },
                label = { Text("Confirmar contraseña") },
                leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                singleLine = true,
                visualTransformation = if (confirmarVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { confirmarVisible = !confirmarVisible }) {
                        Icon(
                            if (confirmarVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = null
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            uiState.errorMessage?.let { error ->
                Text(
                    text = error,
                    color = GuardianPalette.CrimsonAlert,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = { viewModel.confirmarContrasenaGoogle(clave, confirmarClave) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !uiState.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = GuardianPalette.PrimaryCyan),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (uiState.isLoading) "Guardando..." else "Guardar Contraseña y Entrar",
                    color = GuardianPalette.Background,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
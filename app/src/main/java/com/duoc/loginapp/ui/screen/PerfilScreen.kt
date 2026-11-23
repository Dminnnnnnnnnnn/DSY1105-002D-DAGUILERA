package com.duoc.loginapp.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.duoc.loginapp.ui.theme.GuardianPalette

@Composable
fun PerfilScreen(
    nombre: String,
    correo: String,
    rol: String,
    onVerCamaras: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    var verifDosPasos by remember { mutableStateOf(true) }
    var notifPush by remember { mutableStateOf(true) }
    var alertasCriticas by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Credencial Operativa", color = GuardianPalette.TextPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        // Tarjeta estilo Credencial Digital con degradado sutil
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            GuardianPalette.SecondaryIndigo.copy(alpha = 0.35f),
                            GuardianPalette.SurfaceCard
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ID // MODO GUARDIÁN", color = GuardianPalette.PrimaryCyan, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = GuardianPalette.EmeraldOnline)
                }
                Spacer(Modifier.height(14.dp))
                Text(nombre, color = GuardianPalette.TextPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                Text(correo, color = GuardianPalette.TextSecondary, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(color = GuardianPalette.PrimaryCyan, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            rol,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            color = GuardianPalette.Background,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text("TURNO: 14:00 - 22:00", color = GuardianPalette.TextPrimary, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onVerCamaras),
                color = GuardianPalette.SurfaceCard,
                border = BorderStroke(1.dp, GuardianPalette.BorderSubtle),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Icon(Icons.Default.Videocam, contentDescription = null, tint = GuardianPalette.PrimaryCyan)
                    Spacer(Modifier.height(8.dp))
                    Text("12 Cámaras", color = GuardianPalette.TextPrimary, fontWeight = FontWeight.Bold)
                    Text("Ver asignadas", color = GuardianPalette.TextMuted, style = MaterialTheme.typography.labelSmall)
                }
            }

            Surface(
                modifier = Modifier.weight(1f),
                color = GuardianPalette.SurfaceCard,
                border = BorderStroke(1.dp, GuardianPalette.BorderSubtle),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Icon(Icons.Default.TaskAlt, contentDescription = null, tint = GuardianPalette.EmeraldOnline)
                    Spacer(Modifier.height(8.dp))
                    Text("3 Alertas", color = GuardianPalette.TextPrimary, fontWeight = FontWeight.Bold)
                    Text("Resueltas hoy", color = GuardianPalette.TextMuted, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = GuardianPalette.SurfaceCard),
            border = BorderStroke(1.dp, GuardianPalette.BorderSubtle),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column {
                FilaSwitchPerfil(Icons.Default.Security, "Autenticación en 2 pasos", verifDosPasos) { verifDosPasos = it }
                HorizontalDivider(color = GuardianPalette.BorderSubtle)
                FilaSwitchPerfil(Icons.Default.NotificationsActive, "Notificaciones en tiempo real", notifPush) { notifPush = it }
                HorizontalDivider(color = GuardianPalette.BorderSubtle)
                FilaSwitchPerfil(Icons.Default.GppMaybe, "Sonido en alertas críticas", alertasCriticas) { alertasCriticas = it }
            }
        }

        Button(
            onClick = onCerrarSesion,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GuardianPalette.CrimsonAlert.copy(alpha = 0.2f)),
            border = BorderStroke(1.dp, GuardianPalette.CrimsonAlert),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = GuardianPalette.CrimsonAlert)
            Spacer(Modifier.width(8.dp))
            Text("Finalizar Turno y Salir", color = GuardianPalette.CrimsonAlert, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FilaSwitchPerfil(icono: ImageVector, texto: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, contentDescription = null, tint = GuardianPalette.PrimaryCyan)
        Spacer(Modifier.width(12.dp))
        Text(texto, color = GuardianPalette.TextPrimary, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
package com.duoc.loginapp.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.duoc.loginapp.model.*
import com.duoc.loginapp.ui.theme.GuardianPalette
import com.duoc.loginapp.viewmodel.UsuarioViewModel

@Composable
fun MainGuardianScreen(
    viewModel: UsuarioViewModel,
    onLogout: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var tabSeleccionada by remember { mutableIntStateOf(0) }
    var camaraSeleccionada by remember { mutableStateOf(GuardianMockData.camarasIniciales.first()) }
    val eventos = remember { mutableStateListOf(*GuardianMockData.eventosIniciales.toTypedArray()) }
    var alertasPendientes by remember { mutableIntStateOf(2) }

    val nombreGuardia = uiState.usuarioActual?.nombre ?: "Guardián"
    val correoGuardia = uiState.usuarioActual?.correo ?: "guardian@modoguardian.cl"
    val rolGuardia = uiState.usuarioActual?.rol?.name ?: "OPERADOR"

    Scaffold(
        containerColor = GuardianPalette.Background,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = GuardianPalette.SurfaceCard,
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, GuardianPalette.BorderSubtle),
                    shadowElevation = 12.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val items = listOf(
                            Triple("Inicio", Icons.Default.Dashboard, 0),
                            Triple("Cámaras", Icons.Default.Videocam, 1),
                            Triple("Eventos", Icons.Default.Timeline, 2),
                            Triple("Alertas", Icons.Default.NotificationsActive, 3),
                            Triple("Perfil", Icons.Default.Badge, 4)
                        )
                        items.forEach { (titulo, icono, index) ->
                            val seleccionado = tabSeleccionada == index
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (seleccionado) GuardianPalette.PrimaryCyan.copy(alpha = 0.18f)
                                        else Color.Transparent
                                    )
                                    .clickable { tabSeleccionada = index }
                                    .padding(horizontal = if (seleccionado) 14.dp else 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box {
                                    Icon(
                                        imageVector = icono,
                                        contentDescription = titulo,
                                        tint = if (seleccionado) GuardianPalette.PrimaryCyan else GuardianPalette.TextMuted,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    if (index == 3 && alertasPendientes > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .align(Alignment.TopEnd)
                                                .clip(CircleShape)
                                                .background(GuardianPalette.CrimsonAlert)
                                        )
                                    }
                                }
                                if (seleccionado) {
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = titulo,
                                        color = GuardianPalette.PrimaryCyan,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (tabSeleccionada) {
                0 -> InicioScreen(
                    nombreGuardia = nombreGuardia,
                    camaras = GuardianMockData.camarasIniciales,
                    eventos = eventos,
                    onVerCamara = { cam ->
                        camaraSeleccionada = cam
                        tabSeleccionada = 1
                    },
                    onVerTodasCamaras = { tabSeleccionada = 1 },
                    onVerHistorial = { tabSeleccionada = 2 },
                    onVerAlertas = { tabSeleccionada = 3 },
                    onReportarIncidencia = { titulo, zona ->
                        eventos.add(
                            0,
                            EventoItem(
                                id = System.currentTimeMillis().toString(),
                                titulo = titulo,
                                subtitulo = "$zona • Reporte manual",
                                hora = "Ahora",
                                bloqueHorario = "14:00 - 15:00",
                                nivel = NivelEvento.ALERTA,
                                etiqueta = "REPORTADA",
                                camaraId = "MANUAL"
                            )
                        )
                        alertasPendientes++
                    }
                )
                1 -> CamarasScreen(
                    camaras = GuardianMockData.camarasIniciales,
                    camaraActiva = camaraSeleccionada,
                    onSeleccionarCamara = { camaraSeleccionada = it },
                    onBack = { tabSeleccionada = 0 }
                )
                2 -> EventosScreen(eventos = eventos)
                3 -> AlertasScreen(
                    onBack = { tabSeleccionada = 0 },
                    onResolverAlerta = { if (alertasPendientes > 0) alertasPendientes-- }
                )
                4 -> PerfilScreen(
                    nombre = nombreGuardia,
                    correo = correoGuardia,
                    rol = rolGuardia,
                    onVerCamaras = { tabSeleccionada = 1 },
                    onCerrarSesion = {
                        viewModel.cerrarSesion()
                        onLogout()
                    }
                )
            }
        }
    }
}
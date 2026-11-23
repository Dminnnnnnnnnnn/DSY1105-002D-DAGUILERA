package com.duoc.loginapp.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.duoc.loginapp.model.CamaraItem
import com.duoc.loginapp.model.EventoItem
import com.duoc.loginapp.model.NivelEvento
import com.duoc.loginapp.ui.theme.GuardianPalette

@Composable
fun InicioScreen(
    nombreGuardia: String,
    camaras: List<CamaraItem>,
    eventos: List<EventoItem>,
    onVerCamara: (CamaraItem) -> Unit,
    onVerTodasCamaras: () -> Unit,
    onVerHistorial: () -> Unit,
    onVerAlertas: () -> Unit,
    onReportarIncidencia: (String, String) -> Unit
) {
    var mostrarDialogoReporte by remember { mutableStateOf(false) }
    var tituloReporte by remember { mutableStateOf("") }
    var zonaReporte by remember { mutableStateOf("Perímetro Norte") }
    var rondaRegistrada by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Top Bar limpio con botón "+ Reporte" integrado arriba
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "TURNO ACTIVO • ZONA SUR",
                        color = GuardianPalette.PrimaryCyan,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Hola, $nombreGuardia",
                        color = GuardianPalette.TextPrimary,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledIconButton(
                        onClick = onVerAlertas,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = GuardianPalette.SurfaceElevated
                        )
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = "Alertas", tint = GuardianPalette.TextPrimary)
                    }
                    FilledIconButton(
                        onClick = { mostrarDialogoReporte = true },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = GuardianPalette.PrimaryCyan
                        )
                    ) {
                        Icon(Icons.Default.AddAlert, contentDescription = "Reportar", tint = GuardianPalette.Background)
                    }
                }
            }
        }

        // 2. Tarjeta Hero con Anillo Circular (91%) + Métricas apiladas a la derecha
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GuardianPalette.SurfaceCard),
                border = BorderStroke(1.dp, GuardianPalette.BorderSubtle),
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Anillo circular de operatividad
                    Box(modifier = Modifier.size(110.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = GuardianPalette.SurfaceElevated,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = GuardianPalette.PrimaryCyan,
                                startAngle = -90f,
                                sweepAngle = 360f * 0.91f,
                                useCenter = false,
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "91%",
                                color = GuardianPalette.TextPrimary,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                "OPERATIVO",
                                color = GuardianPalette.TextMuted,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    Spacer(Modifier.width(18.dp))

                    // Métricas laterales
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilaMetricaCompacta("Total Cámaras", "12", GuardianPalette.TextPrimary)
                        FilaMetricaCompacta("En Línea", "11", GuardianPalette.EmeraldOnline)
                        FilaMetricaCompacta("En Mantención", "01", GuardianPalette.AmberWarning)
                    }
                }
            }
        }

        // 3. Acciones Rápidas (2 bloques tácticos)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TarjetaAccionRapida(
                    titulo = "Reportar Incidente",
                    subtitulo = "Alerta manual",
                    icono = Icons.Default.WarningAmber,
                    accent = GuardianPalette.CrimsonAlert,
                    modifier = Modifier.weight(1f)
                ) { mostrarDialogoReporte = true }

                TarjetaAccionRapida(
                    titulo = if (rondaRegistrada) "Ronda Verificada" else "Registrar Ronda",
                    subtitulo = if (rondaRegistrada) "Checkpoint OK" else "Sector Sur",
                    icono = Icons.Default.QrCodeScanner,
                    accent = GuardianPalette.EmeraldOnline,
                    modifier = Modifier.weight(1f)
                ) { rondaRegistrada = true }
            }
        }

        // 4. Carrusel Horizontal de Cámaras (distinto al grid 2x2 del profesor)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Monitoreo Directo",
                    color = GuardianPalette.TextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onVerTodasCamaras) {
                    Text("Abrir panel →", color = GuardianPalette.PrimaryCyan)
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(camaras) { cam ->
                    Card(
                        modifier = Modifier
                            .width(195.dp)
                            .clickable { onVerCamara(cam) },
                        colors = CardDefaults.cardColors(containerColor = GuardianPalette.SurfaceCard),
                        border = BorderStroke(
                            1.dp,
                            if (cam.enLinea) GuardianPalette.PrimaryCyan.copy(alpha = 0.4f)
                            else GuardianPalette.BorderSubtle
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(cam.id, color = GuardianPalette.PrimaryCyan, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (cam.enLinea) GuardianPalette.EmeraldOnline else GuardianPalette.CrimsonAlert)
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Icon(
                                if (cam.enLinea) Icons.Default.Videocam else Icons.Default.VideocamOff,
                                contentDescription = null,
                                tint = if (cam.enLinea) GuardianPalette.TextPrimary else GuardianPalette.TextMuted,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(cam.nombre, color = GuardianPalette.TextPrimary, fontWeight = FontWeight.Bold)
                            Text("${cam.zona} • ${cam.hora}", color = GuardianPalette.TextMuted, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // 5. Actividad Reciente sin caja pesada
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Bitácora Reciente",
                    color = GuardianPalette.TextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onVerHistorial) {
                    Text("Ver todo", color = GuardianPalette.PrimaryCyan)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                eventos.take(3).forEach { ev ->
                    val color = when (ev.nivel) {
                        NivelEvento.CRITICA -> GuardianPalette.CrimsonAlert
                        NivelEvento.ALERTA -> GuardianPalette.AmberWarning
                        NivelEvento.EXITO -> GuardianPalette.EmeraldOnline
                        NivelEvento.EVENTO -> GuardianPalette.PrimaryCyan
                    }
                    Surface(
                        color = GuardianPalette.SurfaceCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GuardianPalette.BorderSubtle)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ev.titulo, color = GuardianPalette.TextPrimary, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                Text(ev.subtitulo, color = GuardianPalette.TextSecondary, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(ev.hora, color = GuardianPalette.TextMuted, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoReporte) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoReporte = false },
            containerColor = GuardianPalette.SurfaceCard,
            title = { Text("Reportar Incidencia", color = GuardianPalette.TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = tituloReporte,
                        onValueChange = { tituloReporte = it },
                        label = { Text("Detalle de la novedad") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = zonaReporte,
                        onValueChange = { zonaReporte = it },
                        label = { Text("Ubicación / Sector") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (tituloReporte.isNotBlank()) {
                            onReportarIncidencia(tituloReporte, zonaReporte)
                            tituloReporte = ""
                            mostrarDialogoReporte = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GuardianPalette.PrimaryCyan)
                ) { Text("Registrar", color = GuardianPalette.Background, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoReporte = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun FilaMetricaCompacta(etiqueta: String, valor: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(GuardianPalette.SurfaceElevated)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(etiqueta, color = GuardianPalette.TextSecondary, style = MaterialTheme.typography.bodySmall)
        Text(valor, color = color, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun TarjetaAccionRapida(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    accent: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = GuardianPalette.SurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, GuardianPalette.BorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(titulo, color = GuardianPalette.TextPrimary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text(subtitulo, color = GuardianPalette.TextMuted, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
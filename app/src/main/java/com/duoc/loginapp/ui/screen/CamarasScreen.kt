package com.duoc.loginapp.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.duoc.loginapp.model.CamaraItem
import com.duoc.loginapp.ui.theme.GuardianPalette

@Composable
fun CamarasScreen(
    camaras: List<CamaraItem>,
    camaraActiva: CamaraItem,
    onSeleccionarCamara: (CamaraItem) -> Unit,
    onBack: () -> Unit
) {
    var grabando by remember(camaraActiva) { mutableStateOf(camaraActiva.grabando) }
    var microfonoActivo by remember { mutableStateOf(false) }
    var reflectorActivo by remember { mutableStateOf(false) }
    var mensajeAccion by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = GuardianPalette.TextPrimary)
                }
                Column {
                    Text(camaraActiva.nombre, color = GuardianPalette.TextPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${camaraActiva.id} • ${camaraActiva.zona}", color = GuardianPalette.PrimaryCyan, style = MaterialTheme.typography.labelSmall)
                }
            }

            Surface(
                color = if (camaraActiva.enLinea) GuardianPalette.EmeraldOnline.copy(alpha = 0.15f) else GuardianPalette.CrimsonAlert.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (camaraActiva.enLinea) "SEÑAL: ${camaraActiva.senal.uppercase()}" else "OFFLINE",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    color = if (camaraActiva.enLinea) GuardianPalette.EmeraldOnline else GuardianPalette.CrimsonAlert,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(camaras) { cam ->
                FilterChip(
                    selected = cam.id == camaraActiva.id,
                    onClick = { onSeleccionarCamara(cam) },
                    label = { Text("${cam.id} ${cam.nombre}") }
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(235.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(if (reflectorActivo) Color(0xFF0F2537) else Color(0xFF07101C))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val hudColor = GuardianPalette.PrimaryCyan.copy(alpha = 0.25f)
                drawLine(hudColor, Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), 1f)
                drawLine(hudColor, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), 1f)
                drawCircle(
                    color = GuardianPalette.PrimaryCyan.copy(alpha = 0.5f),
                    radius = 36.dp.toPx(),
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "HUD // ${camaraActiva.hora}",
                    color = GuardianPalette.PrimaryCyan,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    if (grabando) "● REC 1080P" else "STANDBY",
                    color = if (grabando) GuardianPalette.CrimsonAlert else GuardianPalette.TextSecondary,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!camaraActiva.enLinea) {
                Text(
                    "ENLACE DE VIDEO INTERRUMPIDO",
                    modifier = Modifier.align(Alignment.Center),
                    color = GuardianPalette.AmberWarning,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("ALMACENAMIENTO: ${camaraActiva.almacenamiento}", color = GuardianPalette.TextSecondary, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall)
                Text("60 FPS", color = GuardianPalette.PrimaryCyan, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall)
            }
        }

        mensajeAccion?.let {
            Text(it, color = GuardianPalette.PrimaryCyan, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TileControlCamara(
                    titulo = if (grabando) "Detener Grabación" else "Iniciar Grabación",
                    estado = if (grabando) "Grabando..." else "En espera",
                    icono = if (grabando) Icons.Default.StopCircle else Icons.Default.FiberManualRecord,
                    activo = grabando,
                    colorActivo = GuardianPalette.CrimsonAlert,
                    modifier = Modifier.weight(1f)
                ) {
                    grabando = !grabando
                    mensajeAccion = if (grabando) "Grabación respaldada en nube" else "Grabación finalizada"
                }

                TileControlCamara(
                    titulo = "Capturar Evidencia",
                    estado = "Snapshot HD",
                    icono = Icons.Default.CameraAlt,
                    activo = false,
                    modifier = Modifier.weight(1f)
                ) {
                    mensajeAccion = "Fotografía guardada en bitácora (${camaraActiva.id})"
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TileControlCamara(
                    titulo = "Intercomunicador",
                    estado = if (microfonoActivo) "Micrófono abierto" else "Silenciado",
                    icono = if (microfonoActivo) Icons.Default.Mic else Icons.Default.MicOff,
                    activo = microfonoActivo,
                    modifier = Modifier.weight(1f)
                ) {
                    microfonoActivo = !microfonoActivo
                    mensajeAccion = if (microfonoActivo) "Canal de voz activo" else "Audio cerrado"
                }

                TileControlCamara(
                    titulo = "Foco Disuasivo",
                    estado = if (reflectorActivo) "Encendido" else "Apagado",
                    icono = if (reflectorActivo) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                    activo = reflectorActivo,
                    modifier = Modifier.weight(1f)
                ) {
                    reflectorActivo = !reflectorActivo
                    mensajeAccion = if (reflectorActivo) "Luz perimetral activada" else "Luz apagada"
                }
            }
        }
    }
}

@Composable
private fun TileControlCamara(
    titulo: String,
    estado: String,
    icono: ImageVector,
    activo: Boolean,
    colorActivo: Color = GuardianPalette.PrimaryCyan,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = if (activo) colorActivo.copy(alpha = 0.16f) else GuardianPalette.SurfaceCard,
        border = BorderStroke(1.dp, if (activo) colorActivo else GuardianPalette.BorderSubtle),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icono, contentDescription = null, tint = if (activo) colorActivo else GuardianPalette.TextSecondary)
            Spacer(Modifier.height(10.dp))
            Text(titulo, color = GuardianPalette.TextPrimary, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Text(estado, color = if (activo) colorActivo else GuardianPalette.TextMuted, style = MaterialTheme.typography.labelSmall)
        }
    }
}
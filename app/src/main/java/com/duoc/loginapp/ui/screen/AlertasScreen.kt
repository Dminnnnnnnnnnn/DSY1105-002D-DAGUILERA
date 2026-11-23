package com.duoc.loginapp.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.duoc.loginapp.ui.theme.GuardianPalette

@Composable
fun AlertasScreen(
    onBack: () -> Unit,
    onResolverAlerta: () -> Unit
) {
    var estadoAlerta by remember { mutableStateOf("PENDIENTE") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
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
                Text("Protocolo de Alerta", color = GuardianPalette.TextPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }

            Surface(
                color = if (estadoAlerta == "PENDIENTE") GuardianPalette.CrimsonAlert else GuardianPalette.EmeraldOnline,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    estadoAlerta,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = GuardianPalette.SurfaceCard),
            border = BorderStroke(1.dp, GuardianPalette.CrimsonAlert.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(84.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = GuardianPalette.SurfaceElevated,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = GuardianPalette.CrimsonAlert,
                            startAngle = -90f,
                            sweepAngle = 360f * 0.78f,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Text("01:46", color = GuardianPalette.TextPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text("INTRUSIÓN DETECTADA", color = GuardianPalette.CrimsonAlert, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Text("Perímetro Norte • CAM-04", color = GuardianPalette.TextPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("Detección IA: 92% coincidencia humana", color = GuardianPalette.EmeraldOnline, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CeldaAlerta("CLASIFICACIÓN", "Intrusión Perimetral", Modifier.weight(1f))
                CeldaAlerta("SECTOR", "Norte - Bloque B", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CeldaAlerta("DISPOSITIVO", "Cámara CAM-04", Modifier.weight(1f))
                CeldaAlerta("DURACIÓN CLIP", "12 segundos", Modifier.weight(1f))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    estadoAlerta = "ENVIADA"
                    onResolverAlerta()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GuardianPalette.CrimsonAlert),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Confirmar", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = {
                    estadoAlerta = "DESCARTADA"
                    onResolverAlerta()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                border = BorderStroke(1.dp, GuardianPalette.AmberWarning),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Falsa Alarma", color = GuardianPalette.AmberWarning, fontWeight = FontWeight.Bold)
            }
        }

        OutlinedButton(
            onClick = { estadoAlerta = "CENTRAL EN LÍNEA" },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.PhoneInTalk, contentDescription = null, tint = GuardianPalette.PrimaryCyan)
            Spacer(Modifier.width(8.dp))
            Text("Contactar Central de Operaciones", color = GuardianPalette.TextPrimary)
        }
    }
}

@Composable
private fun CeldaAlerta(titulo: String, valor: String, modifier: Modifier) {
    Surface(
        modifier = modifier,
        color = GuardianPalette.SurfaceCard,
        border = BorderStroke(1.dp, GuardianPalette.BorderSubtle),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(titulo, color = GuardianPalette.TextMuted, style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(4.dp))
            Text(valor, color = GuardianPalette.TextPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
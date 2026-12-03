package com.duoc.loginapp.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.duoc.loginapp.model.EventoItem
import com.duoc.loginapp.model.NivelEvento
import com.duoc.loginapp.ui.theme.GuardianPalette

@Composable
fun EventosScreen(eventos: List<EventoItem>) {
    var filtroTab by remember { mutableStateOf("Todos") }
    var busqueda by remember { mutableStateOf("") }
    var exportado by remember { mutableStateOf(false) }

    val eventosFiltrados = eventos.filter { ev ->
        val coincideTab = when (filtroTab) {
            "Alertas" -> ev.nivel == NivelEvento.ALERTA || ev.nivel == NivelEvento.CRITICA
            "Eventos" -> ev.nivel == NivelEvento.EVENTO
            "Accesos" -> ev.nivel == NivelEvento.EXITO
            else -> true
        }
        val coincideTexto = busqueda.isBlank() ||
                ev.titulo.contains(busqueda, ignoreCase = true) ||
                ev.subtitulo.contains(busqueda, ignoreCase = true)
        coincideTab && coincideTexto
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Línea de Tiempo", color = GuardianPalette.TextPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    if (exportado) "Reporte PDF exportado ✓" else "Turno 14:00 - 22:00 • Avance 62%",
                    color = if (exportado) GuardianPalette.EmeraldOnline else GuardianPalette.PrimaryCyan,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            FilledTonalButton(
                onClick = { exportado = true },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("PDF")
            }
        }

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            placeholder = { Text("Filtrar eventos...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        val tabs = listOf("Todos", "Alertas", "Eventos", "Accesos")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tabs) { tab ->
                FilterChip(
                    selected = filtroTab == tab,
                    onClick = { filtroTab = tab },
                    label = { Text(tab) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(eventosFiltrados) { ev ->
                val color = when (ev.nivel) {
                    NivelEvento.CRITICA -> GuardianPalette.CrimsonAlert
                    NivelEvento.ALERTA -> GuardianPalette.AmberWarning
                    NivelEvento.EXITO -> GuardianPalette.EmeraldOnline
                    NivelEvento.EVENTO -> GuardianPalette.PrimaryCyan
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.width(54.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(ev.hora, color = GuardianPalette.TextSecondary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(46.dp)
                                .background(GuardianPalette.BorderSubtle)
                        )
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = GuardianPalette.SurfaceCard),
                        border = BorderStroke(1.dp, GuardianPalette.BorderSubtle),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(ev.titulo, color = GuardianPalette.TextPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text(ev.camaraId, color = color, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(ev.subtitulo, color = GuardianPalette.TextSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
package com.duoc.loginapp.model

enum class NivelEvento { ALERTA, CRITICA, EXITO, EVENTO }

data class CamaraItem(
    val id: String,
    val nombre: String,
    val zona: String,
    val enLinea: Boolean,
    val grabando: Boolean,
    val hora: String,
    val senal: String,
    val almacenamiento: String
)

data class EventoItem(
    val id: String,
    val titulo: String,
    val subtitulo: String,
    val hora: String,
    val bloqueHorario: String,
    val nivel: NivelEvento,
    val etiqueta: String,
    val camaraId: String
)

object GuardianMockData {
    val camarasIniciales = listOf(
        CamaraItem("CAM-01", "Entrada Principal", "Zona Sur", true, true, "14:32:11", "Excelente", "Nube + Local"),
        CamaraItem("CAM-02", "Perímetro Norte", "Sector B", true, true, "14:31:58", "Buena", "Nube + Local"),
        CamaraItem("CAM-03", "Bodega A", "Almacén", false, false, "--:--:--", "Sin enlace", "Solo Local"),
        CamaraItem("CAM-04", "Estacionamiento", "Acceso Vehicular", true, true, "14:32:05", "Excelente", "Nube + Local")
    )

    val eventosIniciales = listOf(
        EventoItem("1", "Movimiento no autorizado", "Perímetro Norte • Sensor PIR-04", "14:32", "14:00 - 15:00", NivelEvento.CRITICA, "CRÍTICA", "CAM-02"),
        EventoItem("2", "Acceso autorizado", "Entrada Principal • Credencial #4892", "14:19", "14:00 - 15:00", NivelEvento.EXITO, "EXITO", "CAM-01"),
        EventoItem("3", "Cámara desconectada", "Bodega A • Error de enlace", "14:05", "14:00 - 15:00", NivelEvento.ALERTA, "ALERTA", "CAM-03"),
        EventoItem("4", "Puerta abierta fuera de horario", "Almacén Central • Puerta D-02", "13:45", "13:00 - 14:00", NivelEvento.CRITICA, "PENDIENTE", "CAM-03"),
        EventoItem("5", "Ronda completada", "Guardián • Ruta Sur (8 checkpoints)", "13:22", "13:00 - 14:00", NivelEvento.EVENTO, "EVENTO", "CAM-04")
    )
}
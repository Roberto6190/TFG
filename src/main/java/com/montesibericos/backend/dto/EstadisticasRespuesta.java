package com.montesibericos.backend.dto;

import java.time.LocalDate;
import java.util.Map;

// Resumen de la actividad de caza de un usuario (para la pantalla de estadisticas)
public record EstadisticasRespuesta(
        int totalJornadas,
        int totalPiezas,
        LocalDate ultimaJornada,                 // null si todavia no ha salido a cazar
        Map<String, Long> piezasPorEspecie,      // de mas a menos piezas
        Map<String, Long> piezasPorTipoTrofeo,   // de mas a menos piezas
        Map<String, Long> jornadasPorMes         // clave "2026-12", de mas antiguo a mas reciente
) {
}

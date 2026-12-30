package com.montesibericos.backend.dto;

import java.time.LocalDate;

// Lo que le devolvemos a la app sobre la luna de un día
public record LunaRespuesta(
        LocalDate fecha,
        String fase,                // "Luna llena", "Cuarto creciente"...
        int iluminacionPorcentaje,  // 0 = luna nueva, 100 = luna llena
        double edadDias             // días desde la última luna nueva (0 a 29,5)
) {
}

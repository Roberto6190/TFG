package com.montesibericos.backend.dto;

// Lo que le devolvemos a la app: el tiempo de ahora y el resumen del día
public record ClimaRespuesta(
        double latitud,
        double longitud,
        Double temperatura,         // °C ahora
        Double vientoKmh,           // km/h ahora
        Double precipitacionMm,     // mm ahora
        Integer codigoTiempo,       // código WMO que da Open-Meteo
        String descripcion,         // el código en palabras
        Double temperaturaMaxima,   // °C máxima de hoy
        Double temperaturaMinima,   // °C mínima de hoy
        Double precipitacionTotalMm // mm de lluvia previstos hoy
) {
}

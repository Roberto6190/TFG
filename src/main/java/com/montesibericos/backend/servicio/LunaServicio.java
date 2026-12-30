package com.montesibericos.backend.servicio;

import com.montesibericos.backend.dto.LunaRespuesta;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

// La fase lunar se calcula con matemáticas, sin ninguna API externa.
// Parte de una luna nueva conocida (6 de enero de 2000) y cuenta ciclos de 29,53 días.
// Falla como mucho un día, de sobra para planificar una jornada.
@Service
public class LunaServicio {

    private static final double CICLO_DIAS = 29.530588853;
    private static final Instant LUNA_NUEVA_REFERENCIA = Instant.parse("2000-01-06T18:14:00Z");

    public LunaRespuesta obtenerFase(LocalDate fecha) {
        // Calculamos al mediodía (UTC) para que el resultado sea estable durante todo el día
        Instant mediodia = fecha.atTime(12, 0).toInstant(ZoneOffset.UTC);
        double dias = Duration.between(LUNA_NUEVA_REFERENCIA, mediodia).toSeconds() / 86400.0;

        double edad = dias % CICLO_DIAS;
        if (edad < 0) {
            edad += CICLO_DIAS;
        }

        double iluminacion = (1 - Math.cos(2 * Math.PI * edad / CICLO_DIAS)) / 2 * 100;

        return new LunaRespuesta(
                fecha,
                nombreFase(edad),
                (int) Math.round(iluminacion),
                Math.round(edad * 10) / 10.0
        );
    }

    // El ciclo se reparte en 8 fases
    private String nombreFase(double edad) {
        if (edad < 1.84566) return "Luna nueva";
        if (edad < 5.53699) return "Luna creciente";
        if (edad < 9.22831) return "Cuarto creciente";
        if (edad < 12.91963) return "Gibosa creciente";
        if (edad < 16.61096) return "Luna llena";
        if (edad < 20.30228) return "Gibosa menguante";
        if (edad < 23.99361) return "Cuarto menguante";
        if (edad < 27.68493) return "Luna menguante";
        return "Luna nueva";
    }
}

package com.montesibericos.backend.servicio;

import com.montesibericos.backend.dto.LunaRespuesta;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

// Prueba unitaria: no necesita base de datos ni arrancar Spring
class LunaServicioTest {

    private final LunaServicio servicio = new LunaServicio();

    @Test
    void lunaLlenaEl24Diciembre2026() {
        LunaRespuesta r = servicio.obtenerFase(LocalDate.of(2026, 12, 24));
        assertThat(r.fase()).isEqualTo("Luna llena");
        assertThat(r.iluminacionPorcentaje()).isEqualTo(100);
    }

    @Test
    void lunaNuevaEl8Enero2027() {
        LunaRespuesta r = servicio.obtenerFase(LocalDate.of(2027, 1, 8));
        assertThat(r.fase()).isEqualTo("Luna nueva");
        assertThat(r.iluminacionPorcentaje()).isEqualTo(0);
    }

    @Test
    void cuartoCrecienteEl15Enero2027() {
        LunaRespuesta r = servicio.obtenerFase(LocalDate.of(2027, 1, 15));
        assertThat(r.fase()).isEqualTo("Cuarto creciente");
        assertThat(r.iluminacionPorcentaje()).isEqualTo(51);
    }

    @Test
    void cuartoMenguanteEl30Diciembre2026() {
        LunaRespuesta r = servicio.obtenerFase(LocalDate.of(2026, 12, 30));
        assertThat(r.fase()).isEqualTo("Cuarto menguante");
        assertThat(r.iluminacionPorcentaje()).isEqualTo(62);
    }

    @Test
    void laRespuestaIncluyeLaFechaPedida() {
        LocalDate fecha = LocalDate.of(2026, 12, 24);
        assertThat(servicio.obtenerFase(fecha).fecha()).isEqualTo(fecha);
    }

    @Test
    void cualquierFechaDaValoresCoherentes() {
        // Recorre 30 años de fechas (de 10 en 10 dias), incluidas fechas anteriores a la referencia del año 2000
        for (LocalDate fecha = LocalDate.of(1990, 1, 1); fecha.isBefore(LocalDate.of(2030, 1, 1)); fecha = fecha.plusDays(10)) {
            LunaRespuesta r = servicio.obtenerFase(fecha);
            assertThat(r.edadDias()).isBetween(0.0, 29.6);
            assertThat(r.iluminacionPorcentaje()).isBetween(0, 100);
            assertThat(r.fase()).isNotBlank();
        }
    }
}

package com.montesibericos.backend.servicio;

import com.montesibericos.backend.dto.EstadisticasRespuesta;
import com.montesibericos.backend.repositorio.JornadaRepositorio;
import com.montesibericos.backend.repositorio.PiezaCobradaRepositorio;
import com.montesibericos.backend.tablas.Jornada;
import com.montesibericos.backend.tablas.PiezaCobrada;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EstadisticasServicioTest {

    @Mock
    private JornadaRepositorio jornadaRepositorio;

    @Mock
    private PiezaCobradaRepositorio piezaCobradaRepositorio;

    @InjectMocks
    private EstadisticasServicio servicio;

    private Jornada jornada(int anio, int mes, int dia) {
        Jornada j = new Jornada();
        j.setFechaJornada(LocalDate.of(anio, mes, dia));
        return j;
    }

    private PiezaCobrada pieza(String especie, String trofeo) {
        PiezaCobrada p = new PiezaCobrada();
        p.setEspecie(especie);
        p.setTipoTrofeo(trofeo);
        return p;
    }

    @Test
    void cuentaJornadasPiezasEspeciesTrofeosYMeses() {
        when(jornadaRepositorio.findByUsuario_IdUsuario(1L)).thenReturn(List.of(
                jornada(2026, 11, 15), jornada(2026, 12, 20), jornada(2026, 12, 28)));
        when(piezaCobradaRepositorio.findByJornada_Usuario_IdUsuario(1L)).thenReturn(List.of(
                pieza("Jabali", "Bronce"), pieza("Jabali", "Selectivo"),
                pieza("Corzo", "Oro"), pieza("Jabali", "Bronce")));

        EstadisticasRespuesta r = servicio.obtenerDeUsuario(1L);

        assertThat(r.totalJornadas()).isEqualTo(3);
        assertThat(r.totalPiezas()).isEqualTo(4);
        assertThat(r.ultimaJornada()).isEqualTo(LocalDate.of(2026, 12, 28));
        // De mas a menos piezas
        assertThat(r.piezasPorEspecie()).containsExactly(entry("Jabali", 3L), entry("Corzo", 1L));
        assertThat(r.piezasPorTipoTrofeo()).containsEntry("Bronce", 2L)
                .containsEntry("Selectivo", 1L).containsEntry("Oro", 1L);
        assertThat(r.piezasPorTipoTrofeo().keySet().iterator().next()).isEqualTo("Bronce");
        // De mas antiguo a mas reciente
        assertThat(r.jornadasPorMes()).containsExactly(entry("2026-11", 1L), entry("2026-12", 2L));
    }

    @Test
    void sinDatosTodoEstaAVacioOACero() {
        when(jornadaRepositorio.findByUsuario_IdUsuario(2L)).thenReturn(List.of());
        when(piezaCobradaRepositorio.findByJornada_Usuario_IdUsuario(2L)).thenReturn(List.of());

        EstadisticasRespuesta r = servicio.obtenerDeUsuario(2L);

        assertThat(r.totalJornadas()).isEqualTo(0);
        assertThat(r.totalPiezas()).isEqualTo(0);
        assertThat(r.ultimaJornada()).isNull();
        assertThat(r.piezasPorEspecie()).isEmpty();
        assertThat(r.piezasPorTipoTrofeo()).isEmpty();
        assertThat(r.jornadasPorMes()).isEmpty();
    }
}

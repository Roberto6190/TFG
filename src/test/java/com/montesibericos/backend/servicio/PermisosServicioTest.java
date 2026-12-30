package com.montesibericos.backend.servicio;

import com.montesibericos.backend.repositorio.PermisosRepositorio;
import com.montesibericos.backend.tablas.Notificacion;
import com.montesibericos.backend.tablas.Permisos;
import com.montesibericos.backend.tablas.Usuario;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Prueba de la logica de avisos de caducidad, con repositorio y notificaciones simulados
@ExtendWith(MockitoExtension.class)
class PermisosServicioTest {

    @Mock
    private PermisosRepositorio permisosRepositorio;

    @Mock
    private NotificacionServicio notificacionServicio;

    @InjectMocks
    private PermisosServicio servicio;

    private Permisos permisoQueCaducaEn(int dias) {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(1L);

        Permisos permiso = new Permisos();
        permiso.setUsuario(usuario);
        permiso.setTipoPermiso("Licencia_Caza");
        permiso.setFechaExpedicion(LocalDate.now().minusYears(1));
        permiso.setFechaCaducidad(LocalDate.now().plusDays(dias));
        return permiso;
    }

    private void elRepositorioDevuelve(Permisos... permisos) {
        when(permisosRepositorio.findByFechaCaducidadBetween(any(), any())).thenReturn(List.of(permisos));
    }

    private Notificacion notificacionCreada() {
        ArgumentCaptor<Notificacion> captor = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificacionServicio).crear(captor.capture());
        return captor.getValue();
    }

    @Test
    void avisaCuandoFaltan30Dias() {
        Permisos permiso = permisoQueCaducaEn(30);
        elRepositorioDevuelve(permiso);

        int avisos = servicio.comprobarCaducidades();

        assertThat(avisos).isEqualTo(1);
        Notificacion aviso = notificacionCreada();
        assertThat(aviso.getTipo()).isEqualTo("Permiso_Caducidad");
        assertThat(aviso.getUsuario()).isSameAs(permiso.getUsuario());
        assertThat(aviso.getMensaje()).contains("licencia de caza").contains("30");
        assertThat(permiso.getNotificacionTreintaDias()).isEqualTo(1);
        assertThat(permiso.getNotificacionVeinteDias()).isEqualTo(0);
        verify(permisosRepositorio).save(permiso);
    }

    @Test
    void conSieteDiasAvisaUnaVezYMarcaLasFranjasMasLejanas() {
        Permisos permiso = permisoQueCaducaEn(7);
        elRepositorioDevuelve(permiso);

        int avisos = servicio.comprobarCaducidades();

        assertThat(avisos).isEqualTo(1);
        // Franja de 10 dias: se marcan 10, 20 y 30, pero no 5 ni 1
        assertThat(permiso.getNotificacionDiezDias()).isEqualTo(1);
        assertThat(permiso.getNotificacionVeinteDias()).isEqualTo(1);
        assertThat(permiso.getNotificacionTreintaDias()).isEqualTo(1);
        assertThat(permiso.getNotificacionCincoDias()).isEqualTo(0);
        assertThat(permiso.getNotificacionUnoDia()).isEqualTo(0);
    }

    @Test
    void conUnDiaMarcaTodasLasFranjas() {
        Permisos permiso = permisoQueCaducaEn(1);
        elRepositorioDevuelve(permiso);

        servicio.comprobarCaducidades();

        assertThat(permiso.getNotificacionUnoDia()).isEqualTo(1);
        assertThat(permiso.getNotificacionCincoDias()).isEqualTo(1);
        assertThat(permiso.getNotificacionDiezDias()).isEqualTo(1);
        assertThat(permiso.getNotificacionVeinteDias()).isEqualTo(1);
        assertThat(permiso.getNotificacionTreintaDias()).isEqualTo(1);
        assertThat(notificacionCreada().getMensaje()).doesNotContain("dentro de");
    }

    @Test
    void siCaducaHoyElMensajeLoDice() {
        elRepositorioDevuelve(permisoQueCaducaEn(0));

        servicio.comprobarCaducidades();

        assertThat(notificacionCreada().getMensaje()).contains("hoy");
    }

    @Test
    void noRepiteElMismoAviso() {
        Permisos permiso = permisoQueCaducaEn(30);
        elRepositorioDevuelve(permiso);

        int primera = servicio.comprobarCaducidades();
        int segunda = servicio.comprobarCaducidades();

        assertThat(primera).isEqualTo(1);
        assertThat(segunda).isEqualTo(0);
        verify(notificacionServicio, times(1)).crear(any(Notificacion.class));
    }

    @Test
    void sinPermisosProximosNoCreaNada() {
        elRepositorioDevuelve();

        assertThat(servicio.comprobarCaducidades()).isEqualTo(0);
        verify(notificacionServicio, never()).crear(any());
    }

    @Test
    void alCambiarLaFechaDeCaducidadLosAvisosEmpiezanDeCero() {
        Permisos existente = permisoQueCaducaEn(5);
        existente.setNotificacionUnoDia(1);
        existente.setNotificacionCincoDias(1);
        existente.setNotificacionDiezDias(1);
        existente.setNotificacionVeinteDias(1);
        existente.setNotificacionTreintaDias(1);
        when(permisosRepositorio.findById(7L)).thenReturn(Optional.of(existente));

        Permisos renovado = permisoQueCaducaEn(365);
        servicio.actualizar(7L, renovado);

        assertThat(existente.getFechaCaducidad()).isEqualTo(renovado.getFechaCaducidad());
        assertThat(existente.getNotificacionUnoDia()).isEqualTo(0);
        assertThat(existente.getNotificacionCincoDias()).isEqualTo(0);
        assertThat(existente.getNotificacionDiezDias()).isEqualTo(0);
        assertThat(existente.getNotificacionVeinteDias()).isEqualTo(0);
        assertThat(existente.getNotificacionTreintaDias()).isEqualTo(0);
    }

    @Test
    void siLaFechaNoCambiaLosAvisosSeConservan() {
        Permisos existente = permisoQueCaducaEn(5);
        existente.setNotificacionCincoDias(1);
        existente.setNotificacionTreintaDias(1);
        when(permisosRepositorio.findById(7L)).thenReturn(Optional.of(existente));

        Permisos mismosDatos = permisoQueCaducaEn(5);
        mismosDatos.setNota("solo cambio la nota");
        servicio.actualizar(7L, mismosDatos);

        assertThat(existente.getNota()).isEqualTo("solo cambio la nota");
        assertThat(existente.getNotificacionCincoDias()).isEqualTo(1);
        assertThat(existente.getNotificacionTreintaDias()).isEqualTo(1);
    }
}

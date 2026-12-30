package com.montesibericos.backend.servicio;

import com.montesibericos.backend.dto.LikeRespuesta;
import com.montesibericos.backend.repositorio.MeGustaRepositorio;
import com.montesibericos.backend.repositorio.PublicacionRepositorio;
import com.montesibericos.backend.tablas.MeGusta;
import com.montesibericos.backend.tablas.Publicacion;
import com.montesibericos.backend.tablas.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MeGustaServicioTest {

    @Mock
    private MeGustaRepositorio meGustaRepositorio;

    @Mock
    private PublicacionServicio publicacionServicio;

    @Mock
    private PublicacionRepositorio publicacionRepositorio;

    @InjectMocks
    private MeGustaServicio servicio;

    private Usuario usuario;
    private Publicacion publicacion;

    @BeforeEach
    void preparar() {
        usuario = new Usuario();
        usuario.setIdUsuario(1L);
        publicacion = new Publicacion();
        publicacion.setIdPublicacion(10L);
        when(publicacionServicio.obtenerPorId(10L)).thenReturn(publicacion);
    }

    private void comprobarEstado(Throwable error, int estadoEsperado) {
        assertThat(error).isInstanceOf(ResponseStatusException.class);
        assertThat(((ResponseStatusException) error).getStatusCode().value()).isEqualTo(estadoEsperado);
    }

    @Test
    void darMeGustaGuardaElLikeYActualizaElContador() {
        when(meGustaRepositorio.existsByPublicacion_IdPublicacionAndUsuario_IdUsuario(10L, 1L)).thenReturn(false);
        when(meGustaRepositorio.countByPublicacion_IdPublicacion(10L)).thenReturn(1L);

        LikeRespuesta r = servicio.darMeGusta(10L, usuario);

        assertThat(r.likes()).isEqualTo(1);
        assertThat(r.meGusta()).isTrue();
        assertThat(publicacion.getLikes()).isEqualTo(1);
        verify(meGustaRepositorio).saveAndFlush(any(MeGusta.class));
        verify(publicacionRepositorio).save(publicacion);
    }

    @Test
    void noSePuedeDarMeGustaDosVeces() {
        when(meGustaRepositorio.existsByPublicacion_IdPublicacionAndUsuario_IdUsuario(10L, 1L)).thenReturn(true);

        Throwable error = catchThrowable(() -> servicio.darMeGusta(10L, usuario));

        comprobarEstado(error, 409);
        verify(meGustaRepositorio, never()).saveAndFlush(any());
    }

    @Test
    void quitarMeGustaLoBorraYActualizaElContador() {
        MeGusta meGusta = new MeGusta();
        when(meGustaRepositorio.findByPublicacion_IdPublicacionAndUsuario_IdUsuario(10L, 1L))
                .thenReturn(Optional.of(meGusta));
        when(meGustaRepositorio.countByPublicacion_IdPublicacion(10L)).thenReturn(0L);

        LikeRespuesta r = servicio.quitarMeGusta(10L, usuario);

        assertThat(r.likes()).isEqualTo(0);
        assertThat(r.meGusta()).isFalse();
        verify(meGustaRepositorio).delete(meGusta);
    }

    @Test
    void noSePuedeQuitarUnMeGustaQueNoSeHaDado() {
        when(meGustaRepositorio.findByPublicacion_IdPublicacionAndUsuario_IdUsuario(10L, 1L))
                .thenReturn(Optional.empty());

        Throwable error = catchThrowable(() -> servicio.quitarMeGusta(10L, usuario));

        comprobarEstado(error, 404);
        verify(meGustaRepositorio, never()).delete(any());
    }
}

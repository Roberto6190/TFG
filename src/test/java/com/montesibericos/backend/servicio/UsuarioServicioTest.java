package com.montesibericos.backend.servicio;

import com.montesibericos.backend.repositorio.UsuarioRepositorio;
import com.montesibericos.backend.tablas.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Prueba unitaria con "doble" del repositorio: no toca la base de datos de verdad
@ExtendWith(MockitoExtension.class)
class UsuarioServicioTest {

    @Mock
    private UsuarioRepositorio usuarioRepositorio;

    // BCrypt de verdad (coste bajo para que los tests vayan rapidos)
    @Spy
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    @InjectMocks
    private UsuarioServicio servicio;

    private Usuario usuario;

    @BeforeEach
    void preparar() {
        usuario = new Usuario();
        usuario.setIdUsuario(1L);
        usuario.setPasswordHash(passwordEncoder.encode("Prueba1234"));
    }

    private void comprobarEstado(Throwable error, int estadoEsperado) {
        assertThat(error).isInstanceOf(ResponseStatusException.class);
        assertThat(((ResponseStatusException) error).getStatusCode().value()).isEqualTo(estadoEsperado);
    }

    @Test
    void registrarGuardaLaContrasenaEncriptada() {
        Usuario nuevo = new Usuario();
        nuevo.setPasswordHash("Prueba1234");
        when(usuarioRepositorio.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario guardado = servicio.registrar(nuevo);

        assertThat(guardado.getPasswordHash()).isNotEqualTo("Prueba1234");
        assertThat(passwordEncoder.matches("Prueba1234", guardado.getPasswordHash())).isTrue();
    }

    @Test
    void cambiaLaContrasenaSiLaActualEsCorrecta() {
        when(usuarioRepositorio.findById(1L)).thenReturn(Optional.of(usuario));

        servicio.cambiarPassword(1L, "Prueba1234", "Nueva12345");

        assertThat(passwordEncoder.matches("Nueva12345", usuario.getPasswordHash())).isTrue();
        assertThat(passwordEncoder.matches("Prueba1234", usuario.getPasswordHash())).isFalse();
        verify(usuarioRepositorio).save(usuario);
    }

    @Test
    void rechazaSiLaContrasenaActualEsIncorrecta() {
        when(usuarioRepositorio.findById(1L)).thenReturn(Optional.of(usuario));

        Throwable error = catchThrowable(() -> servicio.cambiarPassword(1L, "mal12345", "Nueva12345"));

        comprobarEstado(error, 400);
        verify(usuarioRepositorio, never()).save(any());
    }

    @Test
    void rechazaUnaContrasenaNuevaDemasiadoCorta() {
        when(usuarioRepositorio.findById(1L)).thenReturn(Optional.of(usuario));

        Throwable error = catchThrowable(() -> servicio.cambiarPassword(1L, "Prueba1234", "abc"));

        comprobarEstado(error, 400);
        verify(usuarioRepositorio, never()).save(any());
    }

    @Test
    void rechazaUnaContrasenaNuevaIgualALaActual() {
        when(usuarioRepositorio.findById(1L)).thenReturn(Optional.of(usuario));

        Throwable error = catchThrowable(() -> servicio.cambiarPassword(1L, "Prueba1234", "Prueba1234"));

        comprobarEstado(error, 400);
        verify(usuarioRepositorio, never()).save(any());
    }

    @Test
    void rechazaSiFaltanCampos() {
        Throwable sinNueva = catchThrowable(() -> servicio.cambiarPassword(1L, "Prueba1234", null));
        Throwable sinActual = catchThrowable(() -> servicio.cambiarPassword(1L, "", "Nueva12345"));

        comprobarEstado(sinNueva, 400);
        comprobarEstado(sinActual, 400);
        verify(usuarioRepositorio, never()).save(any());
    }
}

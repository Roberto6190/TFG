package com.montesibericos.backend.servicio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

// Prueba de la subida de fotos usando una carpeta temporal (se borra sola al terminar)
class ArchivoServicioTest {

    // Un PNG real de 1 pixel
    private static final byte[] PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==");

    @TempDir
    Path carpeta;

    private ArchivoServicio servicio;

    @BeforeEach
    void preparar() {
        servicio = new ArchivoServicio();
        ReflectionTestUtils.setField(servicio, "directorio", carpeta.toString());
    }

    private MockMultipartFile archivo(String nombre, byte[] contenido) {
        return new MockMultipartFile("archivo", nombre, "image/png", contenido);
    }

    private void comprobarEstado(Throwable error, int estadoEsperado) {
        assertThat(error).isInstanceOf(ResponseStatusException.class);
        assertThat(((ResponseStatusException) error).getStatusCode().value()).isEqualTo(estadoEsperado);
    }

    @Test
    void guardaUnPngYSePuedeVolverALeer() throws Exception {
        String nombre = servicio.guardar(archivo("foto.png", PNG));

        assertThat(nombre).endsWith(".png");
        assertThat(Files.exists(carpeta.resolve(nombre))).isTrue();

        Resource recurso = servicio.cargar(nombre);
        assertThat(recurso.exists()).isTrue();
        assertThat(recurso.contentLength()).isEqualTo(PNG.length);
    }

    @Test
    void reconoceUnJpgPorSusPrimerosBytes() {
        byte[] jpg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 16, 'J', 'F', 'I', 'F', 0};

        // El nombre que dice el cliente da igual: manda el contenido
        String nombre = servicio.guardar(archivo("lo-que-sea.png", jpg));

        assertThat(nombre).endsWith(".jpg");
    }

    @Test
    void reconoceUnWebpPorSusPrimerosBytes() {
        byte[] webp = "RIFF1234WEBPVP8 ".getBytes(StandardCharsets.US_ASCII);

        String nombre = servicio.guardar(archivo("foto.webp", webp));

        assertThat(nombre).endsWith(".webp");
    }

    @Test
    void rechazaUnTextoDisfrazadoDeImagen() {
        byte[] texto = "esto no es una imagen".getBytes(StandardCharsets.UTF_8);

        Throwable error = catchThrowable(() -> servicio.guardar(archivo("falso.png", texto)));

        comprobarEstado(error, 400);
    }

    @Test
    void rechazaUnArchivoVacio() {
        Throwable error = catchThrowable(() -> servicio.guardar(archivo("vacio.png", new byte[0])));

        comprobarEstado(error, 400);
    }

    @Test
    void rechazaLasImagenesDeMasDe5MB() {
        byte[] grande = new byte[5 * 1024 * 1024 + 1];
        System.arraycopy(PNG, 0, grande, 0, 8);

        Throwable error = catchThrowable(() -> servicio.guardar(archivo("grande.png", grande)));

        comprobarEstado(error, 413);
    }

    @Test
    void noDejaLeerFicherosQueNoSeanFotosNuestras() {
        // Intentos de salirse de la carpeta o pedir otro tipo de fichero
        for (String nombre : new String[]{"../pom.xml", "pom.xml", "..\\pom.xml", "foto.png",
                "00000000-0000-0000-0000-000000000000.png"}) {
            Throwable error = catchThrowable(() -> servicio.cargar(nombre));
            comprobarEstado(error, 404);
        }
    }

    @Test
    void elTipoDeContenidoDependeDeLaExtension() {
        assertThat(servicio.tipoContenido("a.png")).isEqualTo(MediaType.IMAGE_PNG);
        assertThat(servicio.tipoContenido("a.jpg")).isEqualTo(MediaType.IMAGE_JPEG);
        assertThat(servicio.tipoContenido("a.webp")).isEqualTo(MediaType.parseMediaType("image/webp"));
    }
}

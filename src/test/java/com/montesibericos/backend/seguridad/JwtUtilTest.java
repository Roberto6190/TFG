package com.montesibericos.backend.seguridad;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

// Prueba unitaria del token JWT. Las claves de aqui son inventadas, solo para tests (no son las reales).
class JwtUtilTest {

    private static final String CLAVE_PRUEBA =
            "clave-inventada-solo-para-tests-0123456789-abcdefghijklmnopqrstuvwxyz";
    private static final String OTRA_CLAVE =
            "otra-clave-inventada-distinta-9876543210-zyxwvutsrqponmlkjihgfedcba";

    private final JwtUtil jwtUtil = new JwtUtil(CLAVE_PRUEBA, 86_400_000L);

    @Test
    void elTokenGuardaElEmailYElRol() {
        String token = jwtUtil.generarToken("pablo.ruiz@test.com", "CAZADOR");

        assertThat(jwtUtil.esValido(token)).isTrue();
        assertThat(jwtUtil.obtenerEmail(token)).isEqualTo("pablo.ruiz@test.com");
        assertThat(jwtUtil.obtenerRol(token)).isEqualTo("CAZADOR");
    }

    @Test
    void unTokenFirmadoConOtraClaveNoEsValido() {
        String tokenAjeno = new JwtUtil(OTRA_CLAVE, 86_400_000L).generarToken("pablo.ruiz@test.com", "ADMIN");

        assertThat(jwtUtil.esValido(tokenAjeno)).isFalse();
    }

    @Test
    void unTokenCaducadoNoEsValido() {
        // Duracion negativa: el token nace ya caducado
        String tokenCaducado = new JwtUtil(CLAVE_PRUEBA, -1_000L).generarToken("pablo.ruiz@test.com", "CAZADOR");

        assertThat(jwtUtil.esValido(tokenCaducado)).isFalse();
    }

    @Test
    void textoCualquieraNoEsUnToken() {
        assertThat(jwtUtil.esValido("esto-no-es-un-token")).isFalse();
        assertThat(jwtUtil.esValido("")).isFalse();
    }
}

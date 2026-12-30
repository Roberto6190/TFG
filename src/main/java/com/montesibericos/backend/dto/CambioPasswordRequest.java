package com.montesibericos.backend.dto;

import lombok.Data;

// Lo que manda la app para cambiar la contraseña
@Data
public class CambioPasswordRequest {

    private String passwordActual;

    private String passwordNueva;
}

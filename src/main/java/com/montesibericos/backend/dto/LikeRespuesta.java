package com.montesibericos.backend.dto;

// Lo que devuelve la API al dar o quitar un me gusta: la app solo tiene que pintar estos datos
public record LikeRespuesta(
        Long idPublicacion,
        int likes,          // total de me gusta que tiene ahora la publicacion
        boolean meGusta     // true = el usuario de la sesion le ha dado me gusta
) {
}

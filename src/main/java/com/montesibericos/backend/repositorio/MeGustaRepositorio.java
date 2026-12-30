package com.montesibericos.backend.repositorio;

import com.montesibericos.backend.tablas.MeGusta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MeGustaRepositorio extends JpaRepository<MeGusta, Long> {

    // ¿Este usuario ya dio me gusta a esta publicacion?
    boolean existsByPublicacion_IdPublicacionAndUsuario_IdUsuario(Long idPublicacion, Long idUsuario);

    Optional<MeGusta> findByPublicacion_IdPublicacionAndUsuario_IdUsuario(Long idPublicacion, Long idUsuario);

    // Cuantos me gusta tiene una publicacion
    long countByPublicacion_IdPublicacion(Long idPublicacion);

    // Todos los me gusta de un usuario
    List<MeGusta> findByUsuario_IdUsuario(Long idUsuario);
}

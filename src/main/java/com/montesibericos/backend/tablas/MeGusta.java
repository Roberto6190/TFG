package com.montesibericos.backend.tablas;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

// Un "me gusta" = un usuario marca una publicacion. La pareja (publicacion, usuario) es unica en la BD.
@Data
@Entity
@Table(name = "ME_GUSTA")
public class MeGusta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDMEGUSTA")
    private Long idMeGusta;

    @ManyToOne
    @JoinColumn(name = "IDPUBLICACION", nullable = false)
    private Publicacion publicacion;

    @ManyToOne
    @JoinColumn(name = "IDUSUARIO", nullable = false)
    private Usuario usuario;

    @Column(name = "FECHA_ME_GUSTA", nullable = false)
    private LocalDateTime fechaMeGusta;
}

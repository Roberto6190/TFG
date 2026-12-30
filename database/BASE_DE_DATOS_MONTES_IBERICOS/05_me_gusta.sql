-- =====================================================================
-- MONTES IBERICOS - 04_me_gusta.sql
-- Tabla de "me gusta": un usuario solo puede dar un me gusta a cada publicacion.
-- Si la base de datos ya existe, ejecutar solo este script.
-- Si se crea desde cero, ejecutar 00, 01, 02, 03 y despues este.
-- =====================================================================

CREATE TABLE ME_GUSTA (
                          IDMEGUSTA      NUMBER GENERATED ALWAYS AS IDENTITY NOT NULL,
                          IDPUBLICACION  NUMBER NOT NULL,
                          IDUSUARIO      NUMBER NOT NULL,
                          FECHA_ME_GUSTA TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
                          PRIMARY KEY (IDMEGUSTA),
    -- Lo importante: el mismo usuario no puede repetir me gusta en la misma publicacion
                          CONSTRAINT UQ_ME_GUSTA UNIQUE (IDPUBLICACION, IDUSUARIO),
                          CONSTRAINT FK_MEGUSTA_PUBLICACION FOREIGN KEY (IDPUBLICACION)
                              REFERENCES PUBLICACION (IDPUBLICACION) ON DELETE CASCADE,
                          CONSTRAINT FK_MEGUSTA_USUARIO FOREIGN KEY (IDUSUARIO)
                              REFERENCES USUARIO (IDUSUARIO) ON DELETE CASCADE
);

CREATE INDEX IDX_MEGUSTA_USUARIO ON ME_GUSTA (IDUSUARIO);

-- PUBLICACION.LIKES pasa a ser el contador que mantiene el servidor.
-- Lo dejamos coherente con la tabla nueva (las publicaciones de prueba quedan a 0).
UPDATE PUBLICACION p
SET LIKES = (SELECT COUNT(*) FROM ME_GUSTA m WHERE m.IDPUBLICACION = p.IDPUBLICACION);

COMMIT;

-- =====================================================================
-- MONTES IBERICOS - 01_crear_tablas.sql
-- Esquema sincronizado con la base de datos real (Oracle XE 21c)
-- Generado a partir de DBMS_METADATA.GET_DDL el 2026-12-30.
-- Ejecutar conectado como el usuario del esquema (admin_montes_ibericos).
-- Orden de creacion pensado para respetar las claves foraneas.
-- IMPORTANTE: no escribir contrasenas ni claves en este fichero (repo publico).
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1) USUARIO
-- ---------------------------------------------------------------------
CREATE TABLE USUARIO (
                         IDUSUARIO        NUMBER GENERATED ALWAYS AS IDENTITY NOT NULL,
                         DNI              VARCHAR2(255),
                         EMAIL            VARCHAR2(200) NOT NULL,
                         NOMBRE           VARCHAR2(20)  NOT NULL,
                         PASSWORD_HASH    VARCHAR2(500) NOT NULL,
                         PRIMER_APELLIDO  VARCHAR2(50)  NOT NULL,
                         ROL              VARCHAR2(20)  NOT NULL,
                         SEGUNDO_APELLIDO VARCHAR2(50),
                         TELEFONO         VARCHAR2(255) NOT NULL,
                         CONSTRAINT VALIDACION_EMAIL CHECK (REGEXP_LIKE(Email, '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$')),
                         CONSTRAINT VALIDACION_TEL   CHECK (REGEXP_LIKE(Telefono, '^[6-9][0-9]{8}$')),
                         CONSTRAINT VALIDACION_ROL   CHECK (Rol IN ('CAZADOR','ADMIN')),
                         CONSTRAINT VALIDACION_DNI   CHECK (
                             REGEXP_LIKE(DNI, '^[0-9]{8}[ABCDEFGHJKLMNPQRSTVWXYZ]$')
                                 OR
                             REGEXP_LIKE(DNI, '^[XYZ][0-9]{7}[ABCDEFGHJKLMNPQRSTVWXYZ]$')
                             ),
                         PRIMARY KEY (IDUSUARIO),
                         UNIQUE (EMAIL)
);

-- ---------------------------------------------------------------------
-- 2) RECECHO
-- ---------------------------------------------------------------------
CREATE TABLE RECECHO (
                         IDRECECHO   NUMBER GENERATED ALWAYS AS IDENTITY NOT NULL,
                         DESCRIPCION VARCHAR2(500),
                         IMAGEN      VARCHAR2(200),
                         MUNICIPIO   VARCHAR2(200),
                         PROVINCIA   VARCHAR2(200) NOT NULL,
                         PRECIO      NUMBER NOT NULL,
                         DIFICULTAD  VARCHAR2(50)  NOT NULL,
                         CONSTRAINT VALIDACION_PRECIO     CHECK (Precio >= 0),
                         CONSTRAINT VALIDACION_DIFICULTAD CHECK (Dificultad IN ('Fácil', 'Medio', 'Difícil')),
                         PRIMARY KEY (IDRECECHO)
);

-- ---------------------------------------------------------------------
-- 3) OFERTA
-- ---------------------------------------------------------------------
CREATE TABLE OFERTA (
                        IDOFERTA    NUMBER GENERATED ALWAYS AS IDENTITY NOT NULL,
                        PRECIO      NUMBER(8,2) DEFAULT 0 NOT NULL,
                        DESCRIPCION VARCHAR2(1000) NOT NULL,
                        DIFICULTAD  VARCHAR2(30)   NOT NULL,
                        IMAGEN_URL  VARCHAR2(500),
                        NOMBRE      VARCHAR2(200)  NOT NULL,
                        TIPO_OFERTA VARCHAR2(20)   NOT NULL,
                        CONSTRAINT VALIDACION_PRECIO_OFERTA      CHECK (Precio >= 0),
                        CONSTRAINT VALIDACION_DIFICULTAD_OFERTA  CHECK (Dificultad IN ('Facil', 'Medio', 'Dificil')),
                        CONSTRAINT VALIDACION_TIPO_OFERTA        CHECK (Tipo_Oferta IN ('Rececho', 'Ropa', 'Equipamiento', 'Otro')),
                        PRIMARY KEY (IDOFERTA)
);

-- ---------------------------------------------------------------------
-- 4) ARMAS
-- ---------------------------------------------------------------------
CREATE TABLE ARMAS (
                       IDARMAS      NUMBER GENERATED ALWAYS AS IDENTITY NOT NULL,
                       IDUSUARIO    NUMBER NOT NULL,
                       MARCA        VARCHAR2(100) NOT NULL,
                       MODELO       VARCHAR2(100) NOT NULL,
                       CALIBRE      VARCHAR2(30)  NOT NULL,
                       NUMERO_SERIE VARCHAR2(30)  NOT NULL,
                       NOTAS        VARCHAR2(255),
                       TIPO_ARMA    VARCHAR2(20)  NOT NULL,
                       CONSTRAINT VALIDACION_SERIE     CHECK (REGEXP_LIKE (Numero_Serie, '^[A-Z0-9]+$')),
                       CONSTRAINT VALIDACION_TIPO_ARMA CHECK (Tipo_Arma IN ('Rifle', 'Escopeta', 'Carabina', 'Pistola')),
                       PRIMARY KEY (IDARMAS),
                       UNIQUE (NUMERO_SERIE),
                       CONSTRAINT FK_ARMA_USUARIO FOREIGN KEY (IDUSUARIO)
                           REFERENCES USUARIO (IDUSUARIO) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 5) PERMISOS
-- ---------------------------------------------------------------------
CREATE TABLE PERMISOS (
                          IDPERMISO                NUMBER GENERATED ALWAYS AS IDENTITY NOT NULL,
                          IDUSUARIO                NUMBER NOT NULL,
                          NOTA                     VARCHAR2(255),
                          FECHA_CADUCIDAD          DATE NOT NULL,
                          FECHA_EXPEDICION         DATE NOT NULL,
                          NOTIFICACION_UNODIA      NUMBER(1,0) DEFAULT 0 NOT NULL,
                          NOTIFICACION_CINCODIAS   NUMBER(1,0) DEFAULT 0 NOT NULL,
                          NOTIFICACION_DIEZDIAS    NUMBER(1,0) DEFAULT 0 NOT NULL,
                          NOTIFICACION_VEINTEDIAS  NUMBER(1,0) DEFAULT 0 NOT NULL,
                          NOTIFICACION_TREINTADIAS NUMBER(1,0) DEFAULT 0 NOT NULL,
                          RENOVACION_AUTO          NUMBER(1,0) DEFAULT 0 NOT NULL,
                          TIPO_PERMISO             VARCHAR2(30) NOT NULL,
                          CONSTRAINT VALIDACION_TIPO_PERMISO CHECK (Tipo_Permiso IN ('Licencia_Caza', 'Seguro_Caza', 'Permiso_Armas', 'Otro')),
                          CONSTRAINT VALIDACION_RENOVACION   CHECK (Renovacion_Auto IN (0,1)),
                          CONSTRAINT VALIDACION_FECHAS       CHECK (Fecha_Caducidad > Fecha_Expedicion),
                          PRIMARY KEY (IDPERMISO),
                          CONSTRAINT FK_PERMISO_USUARIO FOREIGN KEY (IDUSUARIO)
                              REFERENCES USUARIO (IDUSUARIO) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 6) JORNADA
-- ---------------------------------------------------------------------
CREATE TABLE JORNADA (
                         IDJORNADA     NUMBER GENERATED ALWAYS AS IDENTITY NOT NULL,
                         IDUSUARIO     NUMBER NOT NULL,
                         IDRECECHO     NUMBER,
                         FECHA_JORNADA DATE NOT NULL,
                         HORA_INICIO   VARCHAR2(5),
                         HORA_FIN      VARCHAR2(5),
                         NOTAS         VARCHAR2(500),
                         SINCRONIZADA  NUMBER(1,0) DEFAULT 1 NOT NULL,
                         CONSTRAINT VALIDACION_HORA_INICIO CHECK (REGEXP_LIKE(Hora_Inicio, '^([01][0-9]|2[0-3]):[0-5][0-9]$')),
                         CONSTRAINT VALIDACION_HORA_FIN    CHECK (REGEXP_LIKE(Hora_Fin, '^([01][0-9]|2[0-3]):[0-5][0-9]$')),
                         PRIMARY KEY (IDJORNADA),
                         CONSTRAINT FK_JORNADA_USUARIO FOREIGN KEY (IDUSUARIO)
                             REFERENCES USUARIO (IDUSUARIO) ON DELETE CASCADE,
                         CONSTRAINT FK_JORNADA_RECECHO FOREIGN KEY (IDRECECHO)
                             REFERENCES RECECHO (IDRECECHO) ON DELETE SET NULL
);

-- ---------------------------------------------------------------------
-- 7) PIEZA_COBRADA
-- ---------------------------------------------------------------------
CREATE TABLE PIEZA_COBRADA (
                               IDPIEZA     NUMBER GENERATED ALWAYS AS IDENTITY NOT NULL,
                               IDJORNADA   NUMBER NOT NULL,
                               ESPECIE     VARCHAR2(100) NOT NULL,
                               SEXO        VARCHAR2(10)  NOT NULL,
                               FOTO_URL    VARCHAR2(500),
                               NOTAS       VARCHAR2(500),
                               TIPO_TROFEO VARCHAR2(20)  NOT NULL,
                               LATITUD     VARCHAR2(255),
                               LONGITUD    VARCHAR2(255),
                               CONSTRAINT VALIDACION_SEXO        CHECK (Sexo IN ('Macho','Hembra')),
                               CONSTRAINT VALIDACION_TIPO_TROFEO CHECK (Tipo_Trofeo IN ('Selectivo', 'Representativo', 'Bronce', 'Plata', 'Oro')),
                               PRIMARY KEY (IDPIEZA),
                               CONSTRAINT FK_PIEZA_JORNADA FOREIGN KEY (IDJORNADA)
                                   REFERENCES JORNADA (IDJORNADA) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 8) PUBLICACION
-- ---------------------------------------------------------------------
CREATE TABLE PUBLICACION (
                             IDPUBLICACION     NUMBER GENERATED ALWAYS AS IDENTITY NOT NULL,
                             IDUSUARIO         NUMBER NOT NULL,
                             DESCRIPCION       CLOB,
                             FECHA_PUBLICACION TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
                             IMAGEN_URL        VARCHAR2(500),
                             LIKES             NUMBER DEFAULT 0 NOT NULL,
                             CONSTRAINT VALIDACION_LIKES CHECK (Likes >= 0),
                             PRIMARY KEY (IDPUBLICACION),
                             CONSTRAINT FK_PUBLICACION_USUARIO FOREIGN KEY (IDUSUARIO)
                                 REFERENCES USUARIO (IDUSUARIO) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 9) COMENTARIO
-- ---------------------------------------------------------------------
CREATE TABLE COMENTARIO (
                            IDCOMENTARIO     NUMBER GENERATED ALWAYS AS IDENTITY NOT NULL,
                            IDPUBLICACION    NUMBER NOT NULL,
                            IDUSUARIO        NUMBER NOT NULL,
                            CONTENIDO        VARCHAR2(500) NOT NULL,
                            FECHA_COMENTARIO TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
                            PRIMARY KEY (IDCOMENTARIO),
                            CONSTRAINT FK_COMENTARIO_PUBLICACION FOREIGN KEY (IDPUBLICACION)
                                REFERENCES PUBLICACION (IDPUBLICACION) ON DELETE CASCADE,
                            CONSTRAINT FK_COMENTARIO_USUARIO FOREIGN KEY (IDUSUARIO)
                                REFERENCES USUARIO (IDUSUARIO) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 10) RESERVA
-- ---------------------------------------------------------------------
CREATE TABLE RESERVA (
                         IDRESERVA     NUMBER GENERATED ALWAYS AS IDENTITY NOT NULL,
                         IDUSUARIO     NUMBER NOT NULL,
                         IDRECECHO     NUMBER NOT NULL,
                         FECHA_RESERVA DATE NOT NULL,
                         ESTADO        VARCHAR2(30) DEFAULT 'Pendiente' NOT NULL,
                         NOTAS         VARCHAR2(500),
                         CONSTRAINT VALIDACION_ESTADO CHECK (Estado IN ('Pendiente', 'Confirmada', 'Cancelada')),
                         PRIMARY KEY (IDRESERVA),
                         CONSTRAINT FK_RESERVA_USUARIO FOREIGN KEY (IDUSUARIO)
                             REFERENCES USUARIO (IDUSUARIO) ON DELETE CASCADE,
                         CONSTRAINT FK_RESERVA_RECECHO FOREIGN KEY (IDRECECHO)
                             REFERENCES RECECHO (IDRECECHO) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 11) NOTIFICACION
-- (el nombre VALIDACIO_TIPO_NOTIFICACION tiene una N de menos, pero es
--  el que existe en la base de datos real; se deja igual a proposito)
-- ---------------------------------------------------------------------
CREATE TABLE NOTIFICACION (
                              IDNOTIFICACION NUMBER GENERATED ALWAYS AS IDENTITY NOT NULL,
                              IDUSUARIO      NUMBER NOT NULL,
                              ENVIADA_EMAIL  NUMBER(1,0) DEFAULT 0 NOT NULL,
                              ENVIADA_PUSH   NUMBER(1,0) DEFAULT 0 NOT NULL,
                              FECHA_ENVIO    TIMESTAMP(6) DEFAULT SYSTIMESTAMP NOT NULL,
                              LEIDA          NUMBER(1,0) DEFAULT 0 NOT NULL,
                              MENSAJE        VARCHAR2(500) NOT NULL,
                              TITULO         VARCHAR2(200) NOT NULL,
                              TIPO           VARCHAR2(30)  NOT NULL,
                              CONSTRAINT VALIDACIO_TIPO_NOTIFICACION  CHECK (Tipo IN ('Permiso_Caducidad', 'Reserva', 'Social', 'Sistema')),
                              CONSTRAINT VALIDACION_LEIDA_NOTIFICACION CHECK (Leida IN (0,1)),
                              CONSTRAINT VALIDACION_PUSH_NOTIFICACION  CHECK (Enviada_Push IN (0,1)),
                              CONSTRAINT VALIDACION_EMAIL_NOTIFICACION CHECK (Enviada_Email IN (0,1)),
                              PRIMARY KEY (IDNOTIFICACION),
                              CONSTRAINT FK_NOTIFICACION_USUARIO FOREIGN KEY (IDUSUARIO)
                                  REFERENCES USUARIO (IDUSUARIO) ON DELETE CASCADE
);

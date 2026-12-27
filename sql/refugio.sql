-- =====================================================================
--  Refugio "Patitas Traviesas" - Script de creación de base de datos
--  Compatible con MySQL 8.0+ y MariaDB 10.4+ (XAMPP)
-- =====================================================================

DROP DATABASE IF EXISTS refugio_patitas;
CREATE DATABASE refugio_patitas
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE refugio_patitas;

-- ---------------------------------------------------------------------
--  Tabla: especie (catálogo de especies)
-- ---------------------------------------------------------------------
CREATE TABLE especie (
    id      INT          NOT NULL AUTO_INCREMENT,
    nombre  VARCHAR(40)  NOT NULL,
    CONSTRAINT pk_especie PRIMARY KEY (id),
    CONSTRAINT uq_especie_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  Tabla: animal
--  estado: DISPONIBLE | EN_PROCESO | ADOPTADO
-- ---------------------------------------------------------------------
CREATE TABLE animal (
    id          INT          NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(60)  NOT NULL,
    especie_id  INT          NOT NULL,
    edad        INT          NOT NULL,
    estado      VARCHAR(20)  NOT NULL DEFAULT 'DISPONIBLE',
    CONSTRAINT pk_animal PRIMARY KEY (id),
    CONSTRAINT fk_animal_especie FOREIGN KEY (especie_id)
        REFERENCES especie (id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_animal_edad   CHECK (edad BETWEEN 0 AND 30),
    CONSTRAINT ck_animal_estado CHECK (estado IN ('DISPONIBLE', 'EN_PROCESO', 'ADOPTADO'))
) ENGINE = InnoDB;

CREATE INDEX ix_animal_estado ON animal (estado);

-- ---------------------------------------------------------------------
--  Tabla: solicitud (solicitudes de adopción)
--  estado: PENDIENTE | APROBADA | RECHAZADA
--  ON DELETE RESTRICT: un animal con solicitudes no se puede borrar.
-- ---------------------------------------------------------------------
CREATE TABLE solicitud (
    id                 INT           NOT NULL AUTO_INCREMENT,
    animal_id          INT           NOT NULL,
    nombre             VARCHAR(60)   NOT NULL,
    apellido           VARCHAR(60)   NOT NULL,
    documento          VARCHAR(8)    NOT NULL,
    telefono           VARCHAR(20)   NOT NULL,
    fecha_solicitud    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_resolucion   DATETIME      NULL,
    observaciones      VARCHAR(500)  NULL,
    estado             VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    CONSTRAINT pk_solicitud PRIMARY KEY (id),
    CONSTRAINT fk_solicitud_animal FOREIGN KEY (animal_id)
        REFERENCES animal (id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_solicitud_estado CHECK (estado IN ('PENDIENTE', 'APROBADA', 'RECHAZADA'))
) ENGINE = InnoDB;

CREATE INDEX ix_solicitud_estado    ON solicitud (estado);
CREATE INDEX ix_solicitud_documento ON solicitud (documento);

-- =====================================================================
--  Datos de prueba
-- =====================================================================
INSERT INTO especie (id, nombre) VALUES
    (1, 'Perro'),
    (2, 'Gato'),
    (3, 'Conejo'),
    (4, 'Ave'),
    (5, 'Otro');

INSERT INTO animal (id, nombre, especie_id, edad, estado) VALUES
    (1,  'Firulais',  1, 3,  'ADOPTADO'),
    (2,  'Michi',     2, 2,  'EN_PROCESO'),
    (3,  'Rocky',     1, 5,  'DISPONIBLE'),
    (4,  'Luna',      2, 1,  'DISPONIBLE'),
    (5,  'Tambor',    3, 1,  'DISPONIBLE'),
    (6,  'Piolín',    4, 2,  'ADOPTADO'),
    (7,  'Negrita',   1, 8,  'DISPONIBLE'),
    (8,  'Garfield',  2, 6,  'EN_PROCESO'),
    (9,  'Toby',      1, 0,  'DISPONIBLE'),
    (10, 'Pelusa',    2, 4,  'DISPONIBLE'),
    (11, 'Manchita',  1, 2,  'DISPONIBLE'),
    (12, 'Nemo',      5, 1,  'DISPONIBLE');

INSERT INTO solicitud (animal_id, nombre, apellido, documento, telefono,
                       fecha_solicitud, fecha_resolucion, observaciones, estado) VALUES
    -- Firulais: una rechazada y luego una aprobada
    (1, 'Carlos',   'Gómez',     '30111222', '11 4567-8901',
        '2026-09-02 10:15:00', '2026-09-05 12:00:00', 'Vive en departamento chico.', 'RECHAZADA'),
    (1, 'María',    'López',     '28999888', '11 5555-1234',
        '2026-09-10 16:40:00', '2026-09-14 09:30:00', 'Casa con patio grande.', 'APROBADA'),
    -- Piolín: aprobada
    (6, 'Juan',     'Pérez',     '35444555', '351 456-7788',
        '2026-10-01 11:00:00', '2026-10-03 18:20:00', NULL, 'APROBADA'),
    -- Michi y Garfield: pendientes (por eso están EN_PROCESO)
    (2, 'Ana',      'Martínez',  '40123456', '11 3333-2222',
        '2026-10-28 09:05:00', NULL, 'Ya tiene otro gato castrado.', 'PENDIENTE'),
    (8, 'Lucía',    'Fernández', '38765432', '+54 9 11 6000-1111',
        '2026-11-01 14:30:00', NULL, NULL, 'PENDIENTE'),
    -- Rocky: tuvo una solicitud rechazada, volvió a estar disponible
    (3, 'Pedro',    'Sánchez',   '33222111', '223 444-5566',
        '2026-10-15 17:45:00', '2026-10-17 10:00:00', 'No respondió las llamadas.', 'RECHAZADA');

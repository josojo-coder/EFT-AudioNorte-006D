CREATE DATABASE IF NOT EXISTS audionorte
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE audionorte;

DROP TABLE IF EXISTS grabacion;
DROP TABLE IF EXISTS mezcla;
DROP TABLE IF EXISTS orden_audio;
DROP TABLE IF EXISTS tipo_orden;
DROP TABLE IF EXISTS artista;

CREATE TABLE tipo_orden (
    id_tipo INT PRIMARY KEY,
    nombre VARCHAR(20) NOT NULL,
    CONSTRAINT uq_tipo_nombre UNIQUE (nombre),
    CONSTRAINT ck_tipo_nombre CHECK (nombre IN ('Grabacion', 'Mezcla'))
) ENGINE=InnoDB;

CREATE TABLE artista (
    id_artista INT PRIMARY KEY AUTO_INCREMENT,
    codigo VARCHAR(8) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    CONSTRAINT uq_artista_codigo UNIQUE (codigo),
    CONSTRAINT uq_artista_correo UNIQUE (correo),
    CONSTRAINT ck_artista_codigo CHECK (codigo REGEXP '^ENT-[0-9]{4}$'),
    CONSTRAINT ck_artista_nombre CHECK (TRIM(nombre) <> ''),
    CONSTRAINT ck_artista_correo CHECK (correo LIKE '%@%.%')
) ENGINE=InnoDB;

CREATE TABLE orden_audio (
    id_orden INT PRIMARY KEY AUTO_INCREMENT,
    codigo VARCHAR(8) NOT NULL,
    descripcion VARCHAR(200) NOT NULL,
    cantidad_sesiones INT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
    artista_id INT NOT NULL,
    tipo_id INT NOT NULL,
    pistas INT NULL,
    formato VARCHAR(10) NULL,
    genero VARCHAR(20) NULL,
    entrega VARCHAR(20) NULL,
    CONSTRAINT uq_orden_codigo UNIQUE (codigo),
    CONSTRAINT ck_orden_codigo CHECK (codigo REGEXP '^AUD-[0-9]{4}$'),
    CONSTRAINT ck_orden_descripcion CHECK (TRIM(descripcion) <> ''),
    CONSTRAINT ck_orden_sesiones CHECK (cantidad_sesiones BETWEEN 1 AND 100),
    CONSTRAINT ck_orden_estado CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada')),
    CONSTRAINT ck_orden_pistas CHECK (pistas IS NULL OR pistas BETWEEN 1 AND 500),
    CONSTRAINT ck_orden_formato CHECK (formato IS NULL OR formato IN ('mono', 'estereo')),
    CONSTRAINT ck_orden_genero CHECK (genero IS NULL OR genero IN ('voz', 'instrumental')),
    CONSTRAINT ck_orden_entrega CHECK (entrega IS NULL OR entrega IN ('digital', 'masterizada')),
    CONSTRAINT ck_orden_campos_tipo CHECK (
        (tipo_id = 1 AND pistas IS NOT NULL AND formato IS NOT NULL
            AND genero IS NULL AND entrega IS NULL)
        OR
        (tipo_id = 2 AND genero IS NOT NULL AND entrega IS NOT NULL
            AND pistas IS NULL AND formato IS NULL)
    ),
    CONSTRAINT fk_orden_artista FOREIGN KEY (artista_id)
        REFERENCES artista (id_artista)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    -- Sin ON UPDATE CASCADE: MariaDB/MySQL no permite modificar en cascada una
    -- columna que participa en un CHECK (ck_orden_campos_tipo). El catálogo de
    -- tipos es fijo, por lo que la clave nunca cambia.
    CONSTRAINT fk_orden_tipo FOREIGN KEY (tipo_id)
        REFERENCES tipo_orden (id_tipo)
        ON DELETE RESTRICT
) ENGINE=InnoDB;

INSERT INTO tipo_orden (id_tipo, nombre) VALUES
(1, 'Grabacion'),
(2, 'Mezcla');

INSERT INTO artista (id_artista, codigo, nombre, correo) VALUES
(1, 'ENT-0001', 'Luz Austral', 'luz.austral@correo-ficticio.cl'),
(2, 'ENT-0002', 'Quinta Sur', 'contacto@quintasur.cl'),
(3, 'ENT-0003', 'Voz de Cobre', 'vozdecobre@correo-ficticio.cl');

INSERT INTO orden_audio
(id_orden, codigo, descripcion, cantidad_sesiones, estado,
 artista_id, tipo_id, pistas, formato, genero, entrega) VALUES
(1, 'AUD-0001', 'Grabación de EP debut', 2, 'Pendiente',
 1, 1, 10, 'estereo', NULL, NULL),
(2, 'AUD-0002', 'Mezcla instrumental para sincronización', 3, 'En proceso',
 2, 2, NULL, NULL, 'instrumental', 'masterizada'),
(3, 'AUD-0003', 'Grabación de maqueta acústica', 1, 'Finalizada',
 3, 1, 4, 'mono', NULL, NULL),
(4, 'AUD-0004', 'Mezcla de single promocional', 2, 'Pendiente',
 1, 2, NULL, NULL, 'voz', 'digital'),
(5, 'AUD-0005', 'Mezcla de voz para campaña', 1, 'En proceso',
 3, 2, NULL, NULL, 'voz', 'masterizada');

SELECT * FROM tipo_orden;
SELECT * FROM artista ORDER BY id_artista;
SELECT * FROM orden_audio ORDER BY id_orden;

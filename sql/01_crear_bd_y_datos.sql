-- AudioNorte | DSY1102 EFT 2026-2 | MySQL 8 / MariaDB
-- Ejecutar completo en phpMyAdmin o consola antes de iniciar la aplicación.
-- Datos exclusivamente ficticios.

CREATE DATABASE IF NOT EXISTS audionorte
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE audionorte;

DROP TABLE IF EXISTS mezcla;
DROP TABLE IF EXISTS grabacion;
DROP TABLE IF EXISTS orden_audio;
DROP TABLE IF EXISTS artista;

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
    tipo VARCHAR(20) NOT NULL,
    artista_id INT NOT NULL,
    CONSTRAINT uq_orden_codigo UNIQUE (codigo),
    CONSTRAINT ck_orden_codigo CHECK (codigo REGEXP '^AUD-[0-9]{4}$'),
    CONSTRAINT ck_orden_descripcion CHECK (TRIM(descripcion) <> ''),
    CONSTRAINT ck_orden_sesiones CHECK (cantidad_sesiones BETWEEN 1 AND 100),
    CONSTRAINT ck_orden_estado CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada')),
    CONSTRAINT ck_orden_tipo CHECK (tipo IN ('Grabacion', 'Mezcla')),
    CONSTRAINT fk_orden_artista FOREIGN KEY (artista_id)
        REFERENCES artista (id_artista)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE grabacion (
    id_orden INT PRIMARY KEY,
    pistas INT NOT NULL,
    formato VARCHAR(10) NOT NULL,
    CONSTRAINT fk_grabacion_orden FOREIGN KEY (id_orden)
        REFERENCES orden_audio (id_orden)
        ON DELETE CASCADE,
    CONSTRAINT ck_grabacion_pistas CHECK (pistas BETWEEN 1 AND 500),
    CONSTRAINT ck_grabacion_formato CHECK (formato IN ('mono', 'estereo'))
) ENGINE=InnoDB;

CREATE TABLE mezcla (
    id_orden INT PRIMARY KEY,
    genero VARCHAR(20) NOT NULL,
    entrega VARCHAR(20) NOT NULL,
    CONSTRAINT fk_mezcla_orden FOREIGN KEY (id_orden)
        REFERENCES orden_audio (id_orden)
        ON DELETE CASCADE,
    CONSTRAINT ck_mezcla_genero CHECK (genero IN ('voz', 'instrumental')),
    CONSTRAINT ck_mezcla_entrega CHECK (entrega IN ('digital', 'masterizada'))
) ENGINE=InnoDB;

-- Artistas ficticios
INSERT INTO artista (id_artista, codigo, nombre, correo) VALUES
(1, 'ENT-0001', 'Luz Austral', 'luz.austral@correo-ficticio.cl'),
(2, 'ENT-0002', 'Quinta Sur', 'contacto@quintasur.cl'),
(3, 'ENT-0003', 'Voz de Cobre', 'vozdecobre@correo-ficticio.cl');

-- Solicitudes ficticias
INSERT INTO orden_audio
(id_orden, codigo, descripcion, cantidad_sesiones, estado, tipo, artista_id) VALUES
(1, 'AUD-0001', 'Grabación de EP debut', 2, 'Pendiente', 'Grabacion', 1),
(2, 'AUD-0002', 'Mezcla instrumental para sincronización', 3, 'En proceso', 'Mezcla', 2),
(3, 'AUD-0003', 'Grabación de maqueta acústica', 1, 'Finalizada', 'Grabacion', 3),
(4, 'AUD-0004', 'Mezcla de single promocional', 2, 'Pendiente', 'Mezcla', 1),
(5, 'AUD-0005', 'Mezcla de voz para campaña', 1, 'En proceso', 'Mezcla', 3);

-- Subtipos: Grabacion = sesiones × pistas × tarifa (mono 50 / estereo 150)
INSERT INTO grabacion (id_orden, pistas, formato) VALUES
(1, 10, 'estereo'),
(3, 4, 'mono');

-- Subtipos: Mezcla = sesiones × (tarifa género + recargo entrega)
-- voz 2000 / instrumental 3500 · digital 0 / masterizada 500
INSERT INTO mezcla (id_orden, genero, entrega) VALUES
(2, 'instrumental', 'masterizada'),
(4, 'voz', 'digital'),
(5, 'voz', 'masterizada');

SELECT * FROM artista ORDER BY id_artista;
SELECT * FROM orden_audio ORDER BY id_orden;
SELECT * FROM grabacion ORDER BY id_orden;
SELECT * FROM mezcla ORDER BY id_orden;

-- =====================================================================
--  Pastelería Dulce Aysén - Script de base de datos (MySQL 8 / MariaDB 10.5+)
--  Ejecutar completo:  mysql -u root -p < sql/dulce_aysen.sql
-- =====================================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS dulce_aysen
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE dulce_aysen;

DROP TABLE IF EXISTS galletas;
DROP TABLE IF EXISTS cupcakes;
DROP TABLE IF EXISTS torta;
DROP TABLE IF EXISTS encargo;
DROP TABLE IF EXISTS cliente;

-- ---------------------------------------------------------------------
-- Cliente (1) ---- (N) Encargo
-- ---------------------------------------------------------------------
CREATE TABLE cliente (
    rut       VARCHAR(12)  NOT NULL,
    nombre    VARCHAR(80)  NOT NULL,
    telefono  CHAR(9)      NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT chk_cliente_rut CHECK (rut REGEXP '^[0-9]{1,2}\\.[0-9]{3}\\.[0-9]{3}-[0-9K]$'),
    CONSTRAINT chk_cliente_telefono CHECK (telefono REGEXP '^9[0-9]{8}$')
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Encargo: datos comunes a todos los tipos (superclase Encargo)
-- ---------------------------------------------------------------------
CREATE TABLE encargo (
    codigo             CHAR(8)      NOT NULL,
    tipo               VARCHAR(10)  NOT NULL,
    sabor              VARCHAR(10)  NOT NULL,
    dias_anticipacion  TINYINT UNSIGNED NOT NULL,
    estado             VARCHAR(14)  NOT NULL DEFAULT 'SOLICITADO',
    rut_cliente        VARCHAR(12)  NOT NULL,
    CONSTRAINT pk_encargo PRIMARY KEY (codigo),
    CONSTRAINT fk_encargo_cliente FOREIGN KEY (rut_cliente)
        REFERENCES cliente (rut) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_encargo_codigo CHECK (codigo REGEXP '^(TOR|CUP|GAL)-[0-9]{4}$'),
    CONSTRAINT chk_encargo_tipo CHECK (tipo IN ('TORTA', 'CUPCAKES', 'GALLETAS')),
    CONSTRAINT chk_encargo_prefijo CHECK (
           (tipo = 'TORTA'    AND codigo LIKE 'TOR-%')
        OR (tipo = 'CUPCAKES' AND codigo LIKE 'CUP-%')
        OR (tipo = 'GALLETAS' AND codigo LIKE 'GAL-%')),
    CONSTRAINT chk_encargo_sabor CHECK (sabor IN ('VAINILLA', 'CHOCOLATE', 'LUCUMA', 'LIMON', 'FRAMBUESA')),
    CONSTRAINT chk_encargo_dias CHECK (dias_anticipacion BETWEEN 1 AND 30),
    CONSTRAINT chk_encargo_estado CHECK (estado IN ('SOLICITADO', 'EN_ELABORACION', 'DECORADO', 'ENTREGADO'))
) ENGINE = InnoDB;

CREATE INDEX idx_encargo_cliente ON encargo (rut_cliente);
CREATE INDEX idx_encargo_estado ON encargo (estado);

-- ---------------------------------------------------------------------
-- Detalle por tipo (subclases): la clave primaria es a la vez clave foránea
-- ---------------------------------------------------------------------
CREATE TABLE torta (
    codigo     CHAR(8)      NOT NULL,
    porciones  TINYINT UNSIGNED NOT NULL,
    pisos      TINYINT UNSIGNED NOT NULL,
    mensaje    VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_torta PRIMARY KEY (codigo),
    CONSTRAINT fk_torta_encargo FOREIGN KEY (codigo)
        REFERENCES encargo (codigo) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_torta_porciones CHECK (porciones BETWEEN 8 AND 60),
    CONSTRAINT chk_torta_pisos CHECK (pisos BETWEEN 1 AND 4),
    CONSTRAINT chk_torta_mensaje CHECK (CHAR_LENGTH(mensaje) BETWEEN 3 AND 30)
) ENGINE = InnoDB;

CREATE TABLE cupcakes (
    codigo     CHAR(8)      NOT NULL,
    cantidad   TINYINT UNSIGNED NOT NULL,
    cobertura  VARCHAR(11)  NOT NULL,
    CONSTRAINT pk_cupcakes PRIMARY KEY (codigo),
    CONSTRAINT fk_cupcakes_encargo FOREIGN KEY (codigo)
        REFERENCES encargo (codigo) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_cupcakes_cantidad CHECK (cantidad BETWEEN 6 AND 48),
    CONSTRAINT chk_cupcakes_cobertura CHECK (cobertura IN ('BUTTERCREAM', 'GANACHE', 'FONDANT'))
) ENGINE = InnoDB;

CREATE TABLE galletas (
    codigo    CHAR(8)      NOT NULL,
    cantidad  TINYINT UNSIGNED NOT NULL,
    tamano    VARCHAR(8)   NOT NULL,
    tematica  VARCHAR(11)  NOT NULL,
    CONSTRAINT pk_galletas PRIMARY KEY (codigo),
    CONSTRAINT fk_galletas_encargo FOREIGN KEY (codigo)
        REFERENCES encargo (codigo) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_galletas_cantidad CHECK (cantidad BETWEEN 12 AND 120),
    CONSTRAINT chk_galletas_tamano CHECK (tamano IN ('PEQUENA', 'MEDIANA', 'GRANDE')),
    CONSTRAINT chk_galletas_tematica CHECK (tematica IN ('CUMPLEANOS', 'MATRIMONIO', 'BAUTIZO', 'CORPORATIVO'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Datos de ejemplo (el precio no se guarda: se calcula en el modelo)
-- ---------------------------------------------------------------------
INSERT INTO cliente (rut, nombre, telefono) VALUES
    ('12.345.678-5', 'Fernando Muñoz Soto',    '987654321'),
    ('18.765.432-7', 'Camila Riquelme Vera',   '912345678'),
    ('15.234.987-4', 'Panadería Los Ñires SpA', '956781234'),
    ('20.456.123-0', 'Javiera Opazo Cárdenas', '934567890');

INSERT INTO encargo (codigo, tipo, sabor, dias_anticipacion, estado, rut_cliente) VALUES
    ('TOR-0125', 'TORTA',    'LUCUMA',    7,  'EN_ELABORACION', '12.345.678-5'),
    ('TOR-0126', 'TORTA',    'CHOCOLATE', 10, 'SOLICITADO',     '20.456.123-0'),
    ('CUP-0310', 'CUPCAKES', 'VAINILLA',  3,  'DECORADO',       '18.765.432-7'),
    ('CUP-0311', 'CUPCAKES', 'LIMON',     5,  'SOLICITADO',     '15.234.987-4'),
    ('GAL-0042', 'GALLETAS', 'VAINILLA',  8,  'SOLICITADO',     '18.765.432-7'),
    ('GAL-0043', 'GALLETAS', 'FRAMBUESA', 14, 'ENTREGADO',      '15.234.987-4');

INSERT INTO torta (codigo, porciones, pisos, mensaje) VALUES
    ('TOR-0125', 20, 2, 'Feliz cumple Profe Fernando'),
    ('TOR-0126', 30, 3, 'Felices 15 Javiera');

INSERT INTO cupcakes (codigo, cantidad, cobertura) VALUES
    ('CUP-0310', 12, 'FONDANT'),
    ('CUP-0311', 24, 'BUTTERCREAM');

INSERT INTO galletas (codigo, cantidad, tamano, tematica) VALUES
    ('GAL-0042', 24, 'MEDIANA', 'BAUTIZO'),
    ('GAL-0043', 60, 'PEQUENA', 'CORPORATIVO');

-- =====================================================================
-- Taller Mecánico AutoFix - Base de datos (MySQL 8)
-- Crea la base de datos autofix, sus tablas y los datos iniciales.
-- Ejecuta el script completo. No lo modifiques.
-- =====================================================================

DROP DATABASE IF EXISTS autofix;
CREATE DATABASE autofix CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE autofix;

-- Catálogo de tipos
CREATE TABLE tipo_vehiculo (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_vehiculo PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_vehiculo_descripcion UNIQUE (descripcion)
);

-- Registros.
-- modelo, garantia_fabrica, garantia_activa se usan solo para Auto;
-- capacidad_carga se usa solo para Furgón.
CREATE TABLE vehiculo (
    id                    INT           NOT NULL AUTO_INCREMENT,
    id_tipo               INT           NOT NULL,
    marca                 VARCHAR(80)   NOT NULL,
    anio_fabricacion      INT           NOT NULL,
    kilometraje           INT           NOT NULL,
    modelo                VARCHAR(80)   NULL,
    garantia_fabrica      BOOLEAN       NULL,
    garantia_activa       BOOLEAN       NULL,
    capacidad_carga       DECIMAL(10,2) NULL,
    CONSTRAINT pk_vehiculo PRIMARY KEY (id),
    CONSTRAINT fk_vehiculo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_vehiculo (id_tipo),
    CONSTRAINT ck_vehiculo_anio_fabricacion CHECK (anio_fabricacion BETWEEN 1990 AND 2026),
    CONSTRAINT ck_vehiculo_kilometraje CHECK (kilometraje > 0),
    CONSTRAINT ck_vehiculo_capacidad_carga CHECK (capacidad_carga > 0)
);

-- Datos iniciales
INSERT INTO tipo_vehiculo (id_tipo, descripcion) VALUES (1, 'Auto');
INSERT INTO tipo_vehiculo (id_tipo, descripcion) VALUES (2, 'Furgón');

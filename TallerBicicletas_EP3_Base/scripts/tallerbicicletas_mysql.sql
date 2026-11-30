-- =====================================================================
-- taller de bicicletas - Base de datos (MySQL 8)
-- Crea la base de datos tallerbicicletas, sus tablas y los datos iniciales.
-- Ejecuta el script completo. No lo modifiques.
-- =====================================================================

DROP DATABASE IF EXISTS tallerbicicletas;
CREATE DATABASE tallerbicicletas CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE tallerbicicletas;

-- Catálogo de tipos
CREATE TABLE tipo_bicicleta (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_bicicleta PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_bicicleta_descripcion UNIQUE (descripcion)
);

-- Registros.
-- autonomia, bateria_certificada, garantia_extendida se usan solo para Bicicleta Eléctrica;
-- suspensiones se usa solo para Bicicleta de Montaña.
CREATE TABLE bicicleta (
    id                    INT           NOT NULL AUTO_INCREMENT,
    id_tipo               INT           NOT NULL,
    codigo                VARCHAR(80)   NOT NULL,
    anio_fabricacion      INT           NOT NULL,
    peso                  DECIMAL(10,2) NOT NULL,
    autonomia             INT           NULL,
    bateria_certificada   BOOLEAN       NULL,
    garantia_extendida    BOOLEAN       NULL,
    suspensiones          INT           NULL,
    CONSTRAINT pk_bicicleta PRIMARY KEY (id),
    CONSTRAINT fk_bicicleta_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_bicicleta (id_tipo),
    CONSTRAINT ck_bicicleta_anio_fabricacion CHECK (anio_fabricacion BETWEEN 2000 AND 2026),
    CONSTRAINT ck_bicicleta_peso CHECK (peso > 0),
    CONSTRAINT ck_bicicleta_autonomia CHECK (autonomia > 0),
    CONSTRAINT ck_bicicleta_suspensiones CHECK (suspensiones >= 0)
);

-- Datos iniciales
INSERT INTO tipo_bicicleta (id_tipo, descripcion) VALUES (1, 'Bicicleta Eléctrica');
INSERT INTO tipo_bicicleta (id_tipo, descripcion) VALUES (2, 'Bicicleta de Montaña');

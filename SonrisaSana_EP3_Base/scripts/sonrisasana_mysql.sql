-- =====================================================================
-- Clínica Dental SonrisaSana - Base de datos (MySQL 8)
-- Crea la base de datos sonrisasana, sus tablas y los datos iniciales.
-- Ejecuta el script completo. No lo modifiques.
-- =====================================================================

DROP DATABASE IF EXISTS sonrisasana;
CREATE DATABASE sonrisasana CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE sonrisasana;

-- Catálogo de tipos
CREATE TABLE tipo_tratamiento (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_tratamiento PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_tratamiento_descripcion UNIQUE (descripcion)
);

-- Registros.
-- brackets, plan_previo, financiamiento se usan solo para Ortodoncia;
-- corona_porcelana se usa solo para Implante.
CREATE TABLE tratamiento (
    id                    INT           NOT NULL AUTO_INCREMENT,
    id_tipo               INT           NOT NULL,
    descripcion           VARCHAR(80)   NOT NULL,
    sesiones              INT           NOT NULL,
    duracion              INT           NOT NULL,
    brackets              VARCHAR(80)   NULL,
    plan_previo           BOOLEAN       NULL,
    financiamiento        BOOLEAN       NULL,
    corona_porcelana      BOOLEAN       NULL,
    CONSTRAINT pk_tratamiento PRIMARY KEY (id),
    CONSTRAINT fk_tratamiento_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_tratamiento (id_tipo),
    CONSTRAINT ck_tratamiento_sesiones CHECK (sesiones BETWEEN 1 AND 12),
    CONSTRAINT ck_tratamiento_duracion CHECK (duracion > 0)
);

-- Datos iniciales
INSERT INTO tipo_tratamiento (id_tipo, descripcion) VALUES (1, 'Ortodoncia');
INSERT INTO tipo_tratamiento (id_tipo, descripcion) VALUES (2, 'Implante');

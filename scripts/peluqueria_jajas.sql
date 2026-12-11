-- =====================================================================
-- Peluquería JAJAS - Base de datos (MySQL 8)
-- Crea la base de datos peluqueria_jajas, sus tablas y datos de ejemplo.
-- Diseño: cliente (1) ---- (N) cita. Catálogos tipo_cita y estado_cita
-- (listas cerradas). Los datos propios de cada tipo de cita van en
-- columnas que solo se usan según el tipo (el resto queda en NULL).
-- El MER (docs/MER_peluqueria_jajas.png) es coherente con este script.
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS peluqueria_jajas;
CREATE DATABASE peluqueria_jajas CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE peluqueria_jajas;

-- Catálogo de tipos de cita
CREATE TABLE tipo_cita (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_cita PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_cita_descripcion UNIQUE (descripcion)
);

-- Catálogo de estados, en orden
CREATE TABLE estado_cita (
    id_estado    INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_estado_cita PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_cita_descripcion UNIQUE (descripcion)
);

-- Entidad relacionada
CREATE TABLE cliente (
    id        INT          NOT NULL AUTO_INCREMENT,
    nombre    VARCHAR(80)  NOT NULL,
    telefono  CHAR(9)      NOT NULL,
    correo    VARCHAR(80)  NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id)
);

-- Elemento principal.
-- estilo y largo_cm: solo Corte. tecnica y ml_tinte: solo Coloración.
-- producto y sesiones: solo Tratamiento.
CREATE TABLE cita (
    id            INT          NOT NULL AUTO_INCREMENT,
    codigo        CHAR(7)      NOT NULL,
    id_cliente    INT          NOT NULL,
    id_tipo       INT          NOT NULL,
    id_estado     INT          NOT NULL,
    estilista     VARCHAR(60)  NOT NULL,
    fecha         DATE         NOT NULL,
    duracion_min  INT          NOT NULL,
    estilo        VARCHAR(20)  NULL,
    largo_cm      INT          NULL,
    tecnica       VARCHAR(20)  NULL,
    ml_tinte      INT          NULL,
    producto      VARCHAR(30)  NULL,
    sesiones      INT          NULL,
    CONSTRAINT pk_cita PRIMARY KEY (id),
    CONSTRAINT uq_cita_codigo UNIQUE (codigo),
    CONSTRAINT fk_cita_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id),
    CONSTRAINT fk_cita_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_cita (id_tipo),
    CONSTRAINT fk_cita_estado FOREIGN KEY (id_estado) REFERENCES estado_cita (id_estado),
    CONSTRAINT ck_cita_duracion CHECK (duracion_min BETWEEN 15 AND 240),
    CONSTRAINT ck_cita_largo CHECK (largo_cm BETWEEN 1 AND 30),
    CONSTRAINT ck_cita_ml CHECK (ml_tinte BETWEEN 30 AND 300),
    CONSTRAINT ck_cita_sesiones CHECK (sesiones BETWEEN 1 AND 6)
);

-- Catálogos
INSERT INTO tipo_cita (id_tipo, descripcion) VALUES (1, 'Corte');
INSERT INTO tipo_cita (id_tipo, descripcion) VALUES (2, 'Coloración');
INSERT INTO tipo_cita (id_tipo, descripcion) VALUES (3, 'Tratamiento');

INSERT INTO estado_cita (id_estado, descripcion) VALUES (1, 'Agendada');
INSERT INTO estado_cita (id_estado, descripcion) VALUES (2, 'En atención');
INSERT INTO estado_cita (id_estado, descripcion) VALUES (3, 'Finalizada');
INSERT INTO estado_cita (id_estado, descripcion) VALUES (4, 'Pagada');

-- Datos de ejemplo (ficticios)
INSERT INTO cliente (nombre, telefono, correo) VALUES ('Camila Rojas Soto', '912345678', 'camila.rojas@correo.test');
INSERT INTO cliente (nombre, telefono, correo) VALUES ('Diego Fuentes Vera', '987654321', 'diego.fuentes@correo.test');
INSERT INTO cliente (nombre, telefono, correo) VALUES ('Paula Araya Mena', '955512345', 'paula.araya@correo.test');

INSERT INTO cita (codigo, id_cliente, id_tipo, id_estado, estilista, fecha, duracion_min, estilo, largo_cm, tecnica, ml_tinte, producto, sesiones)
VALUES ('CT-0001', 1, 1, 1, 'Valentina', '2026-12-14', 45, 'Degradé', 5, NULL, NULL, NULL, NULL);
INSERT INTO cita (codigo, id_cliente, id_tipo, id_estado, estilista, fecha, duracion_min, estilo, largo_cm, tecnica, ml_tinte, producto, sesiones)
VALUES ('CT-0002', 1, 2, 2, 'Matías', '2026-12-14', 120, NULL, NULL, 'Balayage', 150, NULL, NULL);
INSERT INTO cita (codigo, id_cliente, id_tipo, id_estado, estilista, fecha, duracion_min, estilo, largo_cm, tecnica, ml_tinte, producto, sesiones)
VALUES ('CT-0003', 2, 3, 1, 'Valentina', '2026-12-15', 90, NULL, NULL, NULL, NULL, 'Keratina', 2);
INSERT INTO cita (codigo, id_cliente, id_tipo, id_estado, estilista, fecha, duracion_min, estilo, largo_cm, tecnica, ml_tinte, producto, sesiones)
VALUES ('CT-0004', 3, 1, 4, 'Matías', '2026-12-10', 30, 'Clásico', 3, NULL, NULL, NULL, NULL);

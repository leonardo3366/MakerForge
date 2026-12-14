CREATE DATABASE IF NOT EXISTS makerforge;
USE makerforge;

DROP TABLE IF EXISTS pedido_impresion;
DROP TABLE IF EXISTS cliente_maker;

CREATE TABLE cliente_maker (
    rut VARCHAR(12) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono CHAR(9) NOT NULL
);

CREATE TABLE pedido_impresion (
    codigo_orden VARCHAR(9) PRIMARY KEY,
    tipo_pieza VARCHAR(20) NOT NULL CHECK (tipo_pieza IN ('FDM', 'SLA', 'FIBRA_CARBONO')),
    nombre_pieza VARCHAR(80) NOT NULL,
    peso_gramos DECIMAL(7,2) NOT NULL CHECK (peso_gramos BETWEEN 5.00 AND 5000.00),
    urgente TINYINT(1) DEFAULT 0 NOT NULL CHECK (urgente IN (0, 1)),
    estado VARCHAR(20) DEFAULT 'EN_COLA' NOT NULL CHECK (estado IN ('EN_COLA', 'IMPRIMIENDO', 'DESPACHADO', 'ELIMINADO')),
    rut_cliente VARCHAR(12) NOT NULL,
    material_fdm VARCHAR(20) NULL CHECK (material_fdm IN ('PLA', 'PETG', 'ABS', 'NYLON')),
    porcentaje_relleno TINYINT UNSIGNED NULL CHECK (porcentaje_relleno BETWEEN 10 AND 100),
    tipo_resina VARCHAR(20) NULL CHECK (tipo_resina IN ('ESTANDAR', 'DENTAL', 'ALTA_PRECISION')),
    curado_uv_extendido TINYINT(1) NULL CHECK (curado_uv_extendido IN (0, 1)),
    densidad_refuerzo VARCHAR(20) NULL CHECK (densidad_refuerzo IN ('BAJA', 'MEDIA', 'ALTA')),
    temperatura_camara SMALLINT UNSIGNED NULL CHECK (temperatura_camara BETWEEN 60 AND 120),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente_maker(rut)
);

INSERT INTO cliente_maker (rut, nombre_completo, telefono) VALUES ('11111111-9', 'Camila Valdés Ingeniería', '987654321');
INSERT INTO cliente_maker (rut, nombre_completo, telefono) VALUES ('22222222-6', 'Estudio Arquitectura Norte', '912345678');
INSERT INTO cliente_maker (rut, nombre_completo, telefono) VALUES ('12345678-5', 'Matías Rojas Robótica', '955443322');

INSERT INTO pedido_impresion (codigo_orden, tipo_pieza, nombre_pieza, peso_gramos, urgente, estado, rut_cliente, material_fdm, porcentaje_relleno, tipo_resina, curado_uv_extendido, densidad_refuerzo, temperatura_camara)
VALUES ('MK3D-1001', 'FDM', 'Carcasa Sensor Industrial v2', 320.50, 0, 'IMPRIMIENDO', '11111111-9', 'PETG', 60, NULL, NULL, NULL, NULL);

INSERT INTO pedido_impresion (codigo_orden, tipo_pieza, nombre_pieza, peso_gramos, urgente, estado, rut_cliente, material_fdm, porcentaje_relleno, tipo_resina, curado_uv_extendido, densidad_refuerzo, temperatura_camara)
VALUES ('MK3D-1002', 'SLA', 'Molde Corona Dental Superior', 45.00, 1, 'EN_COLA', '22222222-6', NULL, NULL, 'DENTAL', 1, NULL, NULL);

INSERT INTO pedido_impresion (codigo_orden, tipo_pieza, nombre_pieza, peso_gramos, urgente, estado, rut_cliente, material_fdm, porcentaje_relleno, tipo_resina, curado_uv_extendido, densidad_refuerzo, temperatura_camara)
VALUES ('MK3D-1003', 'FIBRA_CARBONO', 'Brazo Dron Estructural', 180.00, 1, 'EN_COLA', '12345678-5', NULL, NULL, NULL, NULL, 'ALTA', 95);
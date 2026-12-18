CREATE DATABASE IF NOT EXISTS constructora_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE constructora_db;

-- 1. TABLA DE ROLES

CREATE TABLE IF NOT EXISTS roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

-- 2. TABLA DE USUARIOS

CREATE TABLE IF NOT EXISTS usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL,
    estado BOOLEAN DEFAULT TRUE,
    rol_id INT,
    FOREIGN KEY (rol_id) REFERENCES roles(id)
);

-- Insertar roles solamente si no existen

INSERT INTO roles (nombre)
SELECT 'ADMIN' WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE nombre = 'ADMIN'
);

INSERT INTO roles (nombre)
SELECT 'INGENIERO' WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE nombre = 'INGENIERO'
);

INSERT INTO roles (nombre)
SELECT 'BODEGUERO' WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE nombre = 'BODEGUERO'
);

INSERT INTO roles (nombre)
SELECT 'CLIENTE' WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE nombre = 'CLIENTE'
);

-- Usuarios administradores iniciales

INSERT INTO usuarios (nombre, correo, contrasena, estado, rol_id)
SELECT 'Admin', 'admin@constructora.com', '123456', TRUE, id
FROM roles
WHERE nombre = 'ADMIN'
AND NOT EXISTS (
    SELECT 1 FROM usuarios
    WHERE correo = 'admin@constructora.com'
);

INSERT INTO usuarios (nombre, correo, contrasena, estado, rol_id)
SELECT 'Admin2', 'admin2@constructora.com', '123456', TRUE, id
FROM roles
WHERE nombre = 'ADMIN'
AND NOT EXISTS (
    SELECT 1 FROM usuarios
    WHERE correo = 'admin2@constructora.com'
);

-- 3. TABLA DE MATERIALES (YILMAZ)

CREATE TABLE IF NOT EXISTS material (
    id_material BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(50) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    unidad VARCHAR(30),
    precio_referencia DOUBLE NOT NULL DEFAULT 0,
    cantidad_disponible INT NOT NULL DEFAULT 0,
    existencia_minima INT NOT NULL DEFAULT 0,
    ruta_imagen VARCHAR(255),
    PRIMARY KEY (id_material)
) ENGINE=InnoDB;

-- Materiales iniciales: insertar solo si el código no existe

INSERT INTO material
(codigo, nombre, unidad, precio_referencia,
 cantidad_disponible, existencia_minima, ruta_imagen)
SELECT 'MAT-001', 'Cemento Portland 50kg', 'saco', 8.50, 200, 50,
'/img/materiales/cemento.jpg'
WHERE NOT EXISTS (
    SELECT 1 FROM material WHERE codigo = 'MAT-001'
);

INSERT INTO material
(codigo, nombre, unidad, precio_referencia,
 cantidad_disponible, existencia_minima, ruta_imagen)
SELECT 'MAT-002', 'Arena fina', 'm3', 25.00, 80, 20,
'/img/materiales/arena.jpg'
WHERE NOT EXISTS (
    SELECT 1 FROM material WHERE codigo = 'MAT-002'
);

INSERT INTO material
(codigo, nombre, unidad, precio_referencia,
 cantidad_disponible, existencia_minima, ruta_imagen)
SELECT 'MAT-003', 'Varilla de acero 3/8"', 'unidad', 6.75, 15, 60,
'/img/materiales/varilla.jpg'
WHERE NOT EXISTS (
    SELECT 1 FROM material WHERE codigo = 'MAT-003'
);

INSERT INTO material
(codigo, nombre, unidad, precio_referencia,
 cantidad_disponible, existencia_minima, ruta_imagen)
SELECT 'MAT-004', 'Bloque de concreto 15cm', 'unidad', 1.20, 40, 150,
'/img/materiales/bloque.jpg'
WHERE NOT EXISTS (
    SELECT 1 FROM material WHERE codigo = 'MAT-004'
);

INSERT INTO material
(codigo, nombre, unidad, precio_referencia,
 cantidad_disponible, existencia_minima, ruta_imagen)
SELECT 'MAT-005', 'Pintura látex blanca', 'galón', 32.00, 3, 10,
'/img/materiales/pintura.jpg'
WHERE NOT EXISTS (
    SELECT 1 FROM material WHERE codigo = 'MAT-005'
);

-- 4. TABLA DE CLIENTES (MILTON)

CREATE TABLE IF NOT EXISTS clientes (
    id_cliente BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(255),
    identificacion VARCHAR(255) UNIQUE,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    telefono VARCHAR(255),
    correo VARCHAR(255),
    direccion VARCHAR(255),
    PRIMARY KEY (id_cliente)
) ENGINE=InnoDB;

-- 5. TABLA DE OBRAS (MILTON)

CREATE TABLE IF NOT EXISTS obras (
    id_obra BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(255),
    ubicacion VARCHAR(255),
    fecha_inicio DATE,
    fecha_fin_estimada DATE,
    estado VARCHAR(255),
    presupuesto DECIMAL(15,2) NOT NULL,
    ingeniero VARCHAR(255) NOT NULL,
    id_cliente BIGINT NOT NULL,
    PRIMARY KEY (id_obra),
    CONSTRAINT fk_obras_clientes
        FOREIGN KEY (id_cliente)
        REFERENCES clientes(id_cliente)
) ENGINE=InnoDB;

-- 6. TABLA DE SOLICITUDES PARA MATERIALES (Christian)
CREATE TABLE IF NOT EXISTS solicitud_material (
    id_solicitud BIGINT NOT NULL AUTO_INCREMENT,
    id_obra BIGINT NOT NULL,
    id_material BIGINT NOT NULL,
    cantidad INT NOT NULL,
    costo_unitario DOUBLE NOT NULL,
    fecha_solicitud DATE NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    observaciones VARCHAR(255),
    PRIMARY KEY (id_solicitud),
    CONSTRAINT fk_solicitud_obra FOREIGN KEY (id_obra) REFERENCES obras(id_obra),
    CONSTRAINT fk_solicitud_material FOREIGN KEY (id_material) REFERENCES material(id_material)
) ENGINE=InnoDB;

-- 7. TABLA DE ENTRADAS PARA MATERIALES (Christian)
CREATE TABLE IF NOT EXISTS entrada_material (
    id_entrada BIGINT NOT NULL AUTO_INCREMENT,
    id_material BIGINT NOT NULL,
    proveedor VARCHAR(150) NOT NULL,
    cantidad INT NOT NULL,
    costo_total DOUBLE NOT NULL,
    fecha_entrada DATE NOT NULL,
    PRIMARY KEY (id_entrada),
    CONSTRAINT fk_entrada_material FOREIGN KEY (id_material) REFERENCES material(id_material)
) ENGINE=InnoDB;

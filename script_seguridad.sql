-- =====================================================================
-- Proyecto Constructora (Grupo 7) - Script de seguridad
-- HU-03 (Autenticacion y roles) y HU-04 (Recuperacion de contrasena)
--
-- * Se puede ejecutar varias veces sin errores (idempotente).
-- * Ejecutar COMPLETO (Workbench: Ctrl+Shift+Enter).
-- * Crea la base constructora_db si no existe y trabaja SOLO en ella.
--
-- Usuarios de prueba (contrasena en texto plano):
--   ADMIN      admin@constructora.com       Admin123*
--   INGENIERO  ingeniero@constructora.com   Ingeniero123*
--   BODEGUERO  bodeguero@constructora.com   Bodeguero123*
--   CLIENTE    cliente@constructora.com     Cliente123*
-- =====================================================================

CREATE DATABASE IF NOT EXISTS constructora_db;
USE constructora_db;

-- ---------------------------------------------------------------------
-- 1) Tabla usuario
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuario (
    id_usuario       INT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo  VARCHAR(100) NOT NULL,
    correo           VARCHAR(100) NOT NULL UNIQUE,
    password         VARCHAR(100) NOT NULL,
    rol              VARCHAR(20)  NOT NULL,
    activo           BOOLEAN      NOT NULL DEFAULT TRUE,
    reset_token      VARCHAR(100) NULL,
    token_expiracion DATETIME     NULL,
    CONSTRAINT chk_usuario_rol CHECK (rol IN ('ADMIN','INGENIERO','BODEGUERO','CLIENTE'))
);

-- ---------------------------------------------------------------------
-- 2) Si la tabla ya existia sin los campos de recuperacion, se agregan
--    (MySQL no soporta ADD COLUMN IF NOT EXISTS, por eso se valida antes)
-- ---------------------------------------------------------------------
SET @sql = (SELECT IF(COUNT(*) = 0,
    'ALTER TABLE usuario ADD COLUMN reset_token VARCHAR(100) NULL',
    'SELECT 1')
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'usuario' AND column_name = 'reset_token');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (SELECT IF(COUNT(*) = 0,
    'ALTER TABLE usuario ADD COLUMN token_expiracion DATETIME NULL',
    'SELECT 1')
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'usuario' AND column_name = 'token_expiracion');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ---------------------------------------------------------------------
-- 3) Usuarios de prueba (contrasenas cifradas con BCrypt)
--    Si el correo ya existe no se duplica ni genera error ni advertencia.
-- ---------------------------------------------------------------------
INSERT INTO usuario (nombre_completo, correo, password, rol, activo) VALUES
('Administrador General', 'admin@constructora.com',
 '$2a$10$2SPHTcnt.ATsyzEcb0wp4.OttfVJ8wA4Ni0Z/r2wPIZ1twZYYYHUq', 'ADMIN', 1),
('Ingeniero de Obra', 'ingeniero@constructora.com',
 '$2a$10$dG.PnEYzkhm1n3SGzGZ1MuIpJyoRkX5Cd4hwnpAYv/z7rif4/HxUi', 'INGENIERO', 1),
('Encargado de Bodega', 'bodeguero@constructora.com',
 '$2a$10$49ipq8KZt/Un1wdZ7HRbueWS69QfE0ZH3F7cIkFab5rf/sNfglSom', 'BODEGUERO', 1),
('Cliente de Prueba', 'cliente@constructora.com',
 '$2a$10$qMRGb5Or0X4oTGs9U9YpMO7aFn4md9w4fKTlx2kI0RNVrypSM8DIW', 'CLIENTE', 1)
ON DUPLICATE KEY UPDATE id_usuario = id_usuario;

-- Garantiza que los 4 usuarios de prueba tengan siempre las credenciales
-- indicadas arriba, aunque ya existieran con otra contrasena.
UPDATE usuario SET password = '$2a$10$2SPHTcnt.ATsyzEcb0wp4.OttfVJ8wA4Ni0Z/r2wPIZ1twZYYYHUq', rol = 'ADMIN',     activo = 1 WHERE correo = 'admin@constructora.com';
UPDATE usuario SET password = '$2a$10$dG.PnEYzkhm1n3SGzGZ1MuIpJyoRkX5Cd4hwnpAYv/z7rif4/HxUi', rol = 'INGENIERO', activo = 1 WHERE correo = 'ingeniero@constructora.com';
UPDATE usuario SET password = '$2a$10$49ipq8KZt/Un1wdZ7HRbueWS69QfE0ZH3F7cIkFab5rf/sNfglSom', rol = 'BODEGUERO', activo = 1 WHERE correo = 'bodeguero@constructora.com';
UPDATE usuario SET password = '$2a$10$qMRGb5Or0X4oTGs9U9YpMO7aFn4md9w4fKTlx2kI0RNVrypSM8DIW', rol = 'CLIENTE',   activo = 1 WHERE correo = 'cliente@constructora.com';

-- ---------------------------------------------------------------------
-- 4) Verificacion: debe mostrar 4 filas
-- ---------------------------------------------------------------------
SELECT id_usuario, nombre_completo, correo, rol, activo FROM usuario ORDER BY id_usuario;
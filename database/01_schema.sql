-- =====================================================================
-- GolazoReservas - Script de base de datos MySQL 8
-- Nota: el backend crea/actualiza las tablas automaticamente (ddl-auto=update).
-- Este script se entrega como documentacion del modelo y para instalacion manual.
-- =====================================================================
CREATE DATABASE IF NOT EXISTS golazo_reservas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE golazo_reservas;

CREATE TABLE IF NOT EXISTS usuarios (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombres VARCHAR(80) NOT NULL,
  apellidos VARCHAR(80) NOT NULL,
  dni VARCHAR(8) NOT NULL UNIQUE,
  celular VARCHAR(9) NOT NULL,
  correo VARCHAR(120) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL COMMENT 'Hash BCrypt',
  rol VARCHAR(20) NOT NULL COMMENT 'ADMIN | CLIENTE',
  activo BIT NOT NULL DEFAULT 1,
  fecha_registro DATETIME(6)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS canchas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(60) NOT NULL UNIQUE,
  tipo VARCHAR(20) NOT NULL COMMENT 'FUTBOL_7 | FUTBOL_5 | LOSA_MULTIUSOS',
  capacidad INT NOT NULL,
  tarifa_hora DECIMAL(10,2) NOT NULL,
  hora_apertura TIME NOT NULL,
  hora_cierre TIME NOT NULL,
  estado VARCHAR(20) NOT NULL COMMENT 'ACTIVA | MANTENIMIENTO | INACTIVA',
  descripcion VARCHAR(500)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS reservas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  codigo VARCHAR(20) NOT NULL UNIQUE,
  usuario_id BIGINT NULL,
  cliente_presencial VARCHAR(120),
  cancha_id BIGINT NOT NULL,
  fecha DATE NOT NULL,
  hora_inicio TIME NOT NULL,
  hora_fin TIME NOT NULL,
  jugadores INT NOT NULL,
  nombre_equipo VARCHAR(60),
  observaciones VARCHAR(300),
  total DECIMAL(10,2) NOT NULL,
  adelanto DECIMAL(10,2) NOT NULL,
  saldo DECIMAL(10,2) NOT NULL,
  estado VARCHAR(20) NOT NULL COMMENT 'PENDIENTE_PAGO | PAGO_EN_REVISION | CONFIRMADA | CANCELADA | COMPLETADA',
  estado_pago VARCHAR(20) NOT NULL COMMENT 'PENDIENTE | ADELANTO | PAGADO',
  origen VARCHAR(10) NOT NULL COMMENT 'WEB | MANUAL',
  expira_en DATETIME(6),
  fecha_creacion DATETIME(6),
  version BIGINT,
  CONSTRAINT fk_reserva_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
  CONSTRAINT fk_reserva_cancha FOREIGN KEY (cancha_id) REFERENCES canchas(id),
  INDEX idx_reserva_cancha_fecha (cancha_id, fecha)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pagos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  reserva_id BIGINT NOT NULL,
  monto DECIMAL(10,2) NOT NULL,
  medio VARCHAR(20) NOT NULL COMMENT 'EFECTIVO | TRANSFERENCIA | YAPE | PLIN',
  numero_operacion VARCHAR(20),
  fecha_pago DATE NOT NULL,
  estado VARCHAR(20) NOT NULL COMMENT 'EN_REVISION | VALIDADO | RECHAZADO',
  motivo_rechazo VARCHAR(250),
  validado_por VARCHAR(120),
  fecha_validacion DATETIME(6),
  fecha_registro DATETIME(6),
  CONSTRAINT fk_pago_reserva FOREIGN KEY (reserva_id) REFERENCES reservas(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS bloqueos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  cancha_id BIGINT NOT NULL,
  fecha DATE NOT NULL,
  hora_inicio TIME NOT NULL,
  hora_fin TIME NOT NULL,
  motivo VARCHAR(200) NOT NULL,
  creado_por VARCHAR(120),
  fecha_creacion DATETIME(6),
  CONSTRAINT fk_bloqueo_cancha FOREIGN KEY (cancha_id) REFERENCES canchas(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS historial_estados (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  entidad VARCHAR(20) NOT NULL COMMENT 'RESERVA | PAGO',
  entidad_id BIGINT NOT NULL,
  estado_anterior VARCHAR(30),
  estado_nuevo VARCHAR(30) NOT NULL,
  usuario VARCHAR(120) NOT NULL,
  detalle VARCHAR(250),
  fecha DATETIME(6)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS parametros (
  clave VARCHAR(50) PRIMARY KEY,
  valor VARCHAR(50) NOT NULL,
  descripcion VARCHAR(200)
) ENGINE=InnoDB;

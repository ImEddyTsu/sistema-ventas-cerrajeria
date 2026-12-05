-- =====================================================================
--  Sistema de ventas para cerrajeria - estructura de la base de datos
--
--  Crea la base "sistemacerrajeria" con todas sus tablas, la
--  configuracion inicial de la empresa y un usuario administrador:
--      usuario: admin      contrasena: admin123
--  (la contrasena se guarda cifrada al iniciar sesion la primera vez;
--  cambiala desde el menu lateral -> Contrasena).
--
--  Instalacion nueva: ejecuta este archivo y despues, si quieres datos
--  de ejemplo, sql/datos_ejemplo.sql.
--  Los demas scripts de sql/ solo actualizan bases creadas con
--  versiones anteriores del sistema.
-- =====================================================================
CREATE DATABASE IF NOT EXISTS sistemacerrajeria CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE sistemacerrajeria;

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
CREATE TABLE IF NOT EXISTS `bitacora` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `fecha` datetime NOT NULL DEFAULT current_timestamp(),
  `usuario` varchar(200) DEFAULT NULL,
  `accion` varchar(60) NOT NULL,
  `detalle` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `ix_bitacora_fecha` (`fecha`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE IF NOT EXISTS `clientes` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `dni` varchar(20) NOT NULL,
  `nombre` varchar(200) NOT NULL,
  `telefono` varchar(25) NOT NULL,
  `direccion` varchar(200) NOT NULL,
  `Razon` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE IF NOT EXISTS `config` (
  `Id` int(11) NOT NULL,
  `nombre` varchar(200) NOT NULL,
  `ruc` varchar(20) NOT NULL,
  `telefono` varchar(40) NOT NULL,
  `direccion` varchar(200) NOT NULL,
  `razon` varchar(200) NOT NULL,
  `iva_porcentaje` decimal(5,2) NOT NULL DEFAULT 16.00,
  `precios_con_iva` tinyint(1) NOT NULL DEFAULT 1,
  `comision_debito` decimal(5,2) NOT NULL DEFAULT 0.00,
  `comision_credito` decimal(5,2) NOT NULL DEFAULT 0.00,
  `formato_comprobante` varchar(10) NOT NULL DEFAULT 'Carta',
  PRIMARY KEY (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE IF NOT EXISTS `cotizacion_detalle` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `id_cotizacion` int(11) NOT NULL,
  `codigo` varchar(30) NOT NULL,
  `descripcion` varchar(255) NOT NULL,
  `cantidad` int(11) NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `ix_cotizacion_detalle` (`id_cotizacion`),
  CONSTRAINT `fk_cotizacion_detalle` FOREIGN KEY (`id_cotizacion`) REFERENCES `cotizaciones` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE IF NOT EXISTS `cotizaciones` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `fecha` datetime NOT NULL DEFAULT current_timestamp(),
  `id_cliente` int(11) DEFAULT NULL,
  `cliente` varchar(200) NOT NULL,
  `vendedor` varchar(200) DEFAULT NULL,
  `total` decimal(10,2) NOT NULL DEFAULT 0.00,
  `vigencia_dias` int(11) NOT NULL DEFAULT 15,
  `estado` varchar(20) NOT NULL DEFAULT 'Pendiente',
  `id_venta` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE IF NOT EXISTS `detalle` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `cod_pro` varchar(30) NOT NULL,
  `cantidad` int(11) NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  `id_venta` int(11) NOT NULL,
  `FK_Productos` int(11) DEFAULT NULL,
  `costo` decimal(10,2) NOT NULL DEFAULT 0.00,
  `tipo` varchar(10) NOT NULL DEFAULT 'Producto',
  `descripcion` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK_Venta` (`id_venta`),
  KEY `Fk_PRODUCTOS` (`FK_Productos`),
  CONSTRAINT `FK_Venta` FOREIGN KEY (`id_venta`) REFERENCES `ventas` (`id`),
  CONSTRAINT `Fk_PRODUCTOS` FOREIGN KEY (`FK_Productos`) REFERENCES `productos` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE IF NOT EXISTS `entrada_detalle` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `id_entrada` int(11) NOT NULL,
  `codigo` varchar(30) NOT NULL,
  `descripcion` varchar(255) NOT NULL,
  `cantidad` int(11) NOT NULL,
  `costo` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `ix_entrada_detalle` (`id_entrada`),
  CONSTRAINT `fk_entrada_detalle` FOREIGN KEY (`id_entrada`) REFERENCES `entradas` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE IF NOT EXISTS `entradas` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `fecha` datetime NOT NULL DEFAULT current_timestamp(),
  `proveedor` varchar(200) NOT NULL,
  `usuario` varchar(200) DEFAULT NULL,
  `total` decimal(10,2) NOT NULL DEFAULT 0.00,
  `nota` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE IF NOT EXISTS `ordenes` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `creada` datetime NOT NULL DEFAULT current_timestamp(),
  `id_cliente` int(11) DEFAULT NULL,
  `cliente` varchar(200) NOT NULL,
  `telefono` varchar(40) DEFAULT NULL,
  `direccion` varchar(255) DEFAULT NULL,
  `codigo_servicio` varchar(30) NOT NULL,
  `servicio` varchar(255) NOT NULL,
  `precio` decimal(10,2) NOT NULL DEFAULT 0.00,
  `fecha_programada` datetime NOT NULL,
  `tecnico` varchar(200) DEFAULT NULL,
  `estado` varchar(20) NOT NULL DEFAULT 'Pendiente',
  `notas` varchar(500) DEFAULT NULL,
  `id_venta` int(11) DEFAULT NULL,
  `creada_por` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `ix_ordenes_fecha` (`fecha_programada`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE IF NOT EXISTS `pagos` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `id_venta` int(11) NOT NULL,
  `fecha` datetime NOT NULL DEFAULT current_timestamp(),
  `forma` varchar(30) NOT NULL,
  `monto` decimal(10,2) NOT NULL,
  `recibido` decimal(10,2) NOT NULL DEFAULT 0.00,
  `cambio` decimal(10,2) NOT NULL DEFAULT 0.00,
  `autorizacion` varchar(40) DEFAULT NULL,
  `ultimos4` varchar(4) DEFAULT NULL,
  `comision` decimal(10,2) NOT NULL DEFAULT 0.00,
  `es_abono` tinyint(1) NOT NULL DEFAULT 0,
  `usuario` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `ix_pagos_venta` (`id_venta`),
  KEY `ix_pagos_fecha` (`fecha`),
  CONSTRAINT `fk_pagos_venta` FOREIGN KEY (`id_venta`) REFERENCES `ventas` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE IF NOT EXISTS `productos` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `codigo` varchar(30) NOT NULL,
  `nombre` varchar(255) NOT NULL,
  `proveedor` varchar(200) NOT NULL,
  `stock` int(11) NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  `fecha` datetime NOT NULL DEFAULT current_timestamp(),
  `costo` decimal(10,2) NOT NULL DEFAULT 0.00,
  `codigo_barras` varchar(60) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE IF NOT EXISTS `proovedor` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `ruc` varchar(25) NOT NULL,
  `nombre` varchar(200) NOT NULL,
  `telefono` varchar(60) NOT NULL,
  `direccion` varchar(200) NOT NULL,
  `fecha` datetime NOT NULL DEFAULT current_timestamp(),
  `razon` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE IF NOT EXISTS `servicios` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `codigo` varchar(30) NOT NULL,
  `nombre` varchar(255) NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  `fecha` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_servicios_codigo` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE IF NOT EXISTS `usuarios` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `nombre` varchar(200) NOT NULL,
  `correo` varchar(200) NOT NULL,
  `pass` varchar(200) NOT NULL,
  `rol` varchar(20) NOT NULL DEFAULT 'Vendedor',
  `intentos` int(11) NOT NULL DEFAULT 0,
  `bloqueado_hasta` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_usuarios_correo` (`correo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE IF NOT EXISTS `ventas` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `cliente` varchar(200) NOT NULL,
  `vendedor` varchar(200) NOT NULL,
  `total` decimal(10,2) NOT NULL,
  `fecha` datetime NOT NULL DEFAULT current_timestamp(),
  `id_cliente` int(11) DEFAULT NULL,
  `subtotal` decimal(10,2) NOT NULL DEFAULT 0.00,
  `descuento` decimal(10,2) NOT NULL DEFAULT 0.00,
  `iva` decimal(10,2) NOT NULL DEFAULT 0.00,
  `saldo` decimal(10,2) NOT NULL DEFAULT 0.00,
  `estado` varchar(20) NOT NULL DEFAULT 'Pagada',
  `cancelada_por` varchar(200) DEFAULT NULL,
  `fecha_cancelacion` datetime DEFAULT NULL,
  `motivo_cancelacion` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- ------------------------------------------------------- Datos iniciales
INSERT INTO config (Id, nombre, ruc, telefono, direccion, razon)
SELECT 1, 'Mi Cerrajería', 'XAXX010101000', '000 000 0000', 'Dirección del negocio', 'Razón social'
WHERE NOT EXISTS (SELECT 1 FROM config);

INSERT INTO usuarios (nombre, correo, pass, rol)
SELECT 'Administrador', 'admin', 'admin123', 'Administrador'
WHERE NOT EXISTS (SELECT 1 FROM usuarios);

-- Cliente generico para ventas de mostrador
INSERT INTO clientes (dni, nombre, telefono, direccion, Razon)
SELECT 'XAXX010101000', 'Público en general', 'N/A', 'Venta de mostrador', 'Público en general'
WHERE NOT EXISTS (SELECT 1 FROM clientes WHERE dni = 'XAXX010101000');

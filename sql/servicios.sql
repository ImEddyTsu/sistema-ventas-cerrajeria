-- =====================================================================
--  Catalogo de servicios (separado de productos)
--
--  Crea la tabla "servicios" y mueve a ella los servicios que estaban
--  guardados como productos (codigo SRV-xxx). Los servicios no tienen
--  stock ni proveedor: solo codigo, nombre y precio.
--
--  Se puede ejecutar varias veces sin duplicar nada. Las ventas que ya
--  existan siguen mostrando el nombre del servicio, porque el detalle de
--  venta busca el codigo en productos y en servicios.
-- =====================================================================
USE sistemacerrajeria;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS servicios (
    id     INT(11)       NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(30)   NOT NULL,
    nombre VARCHAR(255)  NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    fecha  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_servicios_codigo (codigo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Copia los servicios que estaban en productos (sin el prefijo "Servicio: ")
INSERT INTO servicios (codigo, nombre, precio)
SELECT p.codigo,
       CASE WHEN p.nombre LIKE 'Servicio: %' THEN CONCAT(UPPER(SUBSTRING(p.nombre, 11, 1)), SUBSTRING(p.nombre, 12))
            ELSE p.nombre END,
       p.precio
FROM productos p
WHERE p.codigo LIKE 'SRV-%'
  AND NOT EXISTS (SELECT 1 FROM servicios s WHERE s.codigo = p.codigo);

-- Y los quita de productos
DELETE FROM productos
WHERE codigo LIKE 'SRV-%'
  AND codigo IN (SELECT codigo FROM servicios);

-- El proveedor "Cerrajería Cazares (servicios)" solo existia para los servicios
DELETE FROM proovedor
WHERE nombre = 'Cerrajería Cazares (servicios)'
  AND NOT EXISTS (SELECT 1 FROM productos p WHERE p.proveedor = 'Cerrajería Cazares (servicios)');

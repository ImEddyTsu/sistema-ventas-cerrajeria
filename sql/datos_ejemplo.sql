-- =====================================================================
--  Datos de ejemplo para "sistemacerrajeria"
--  Proveedores, clientes, productos de cerrajeria y servicios.
--
--  Ejecutar DESPUES de servicios.sql (que crea la tabla "servicios").
--
--  Se puede ejecutar varias veces: cada registro se inserta solo si no
--  existe ya (proveedor por RFC, cliente por identificacion, producto o
--  servicio por codigo). No borra ni modifica nada de lo que ya tienes.
--
--  Todos los nombres, RFC, telefonos y direcciones son ficticios.
-- =====================================================================
USE sistemacerrajeria;
SET NAMES utf8mb4;

-- ------------------------------------------------------------ Proveedores
INSERT INTO proovedor (ruc, nombre, telefono, direccion, razon)
SELECT * FROM (
    SELECT 'DCP150310AB2' AS ruc, 'Distribuidora de Cerraduras del Pacífico' AS nombre, '6695550101' AS telefono,
           'Av. Gabriel Leyva 1450, Centro, Mazatlán, Sin.' AS direccion, 'Distribuidora de Cerraduras del Pacífico S.A. de C.V.' AS razon
    UNION ALL SELECT 'HLN180722K45', 'Herrajes y Llaves del Noroeste', '6675550102',
           'Blvd. Francisco I. Madero 820, Culiacán, Sin.', 'Herrajes y Llaves del Noroeste S. de R.L. de C.V.'
    UNION ALL SELECT 'SSO120115QW7', 'Suministros de Seguridad Occidente', '3335550103',
           'Av. Vallarta 3120, Guadalajara, Jal.', 'Suministros de Seguridad Occidente S.A. de C.V.'
    UNION ALL SELECT 'IHC170904PL3', 'Importadora de Herramienta Cerrajera', '5555550104',
           'Calz. de Tlalpan 2201, Ciudad de México', 'Importadora de Herramienta Cerrajera S.A. de C.V.'
    UNION ALL SELECT 'CFB200218MN9', 'Cajas Fuertes y Blindaje del Norte', '8185550105',
           'Av. Constitución 950, Monterrey, N.L.', 'Cajas Fuertes y Blindaje del Norte S.A. de C.V.'
    UNION ALL SELECT 'ECA190611TR1', 'Electrónica y Control de Acceso Sinaloa', '6695550106',
           'Av. Ejército Mexicano 1800, Mazatlán, Sin.', 'Electrónica y Control de Acceso Sinaloa S.A. de C.V.'
) AS nuevos
WHERE NOT EXISTS (SELECT 1 FROM proovedor p WHERE p.ruc = nuevos.ruc);

-- --------------------------------------------------------------- Clientes
INSERT INTO clientes (dni, nombre, telefono, direccion, Razon)
SELECT * FROM (
    SELECT 'XAXX010101000' AS dni, 'Público en general' AS nombre, 'N/A' AS telefono,
           'Venta de mostrador' AS direccion, 'Público en general' AS razon
    UNION ALL SELECT 'GALJ850312AB1', 'Juan Carlos García López', '6695550201',
           'Calle Río Presidio 214, Col. Ferrocarrilera, Mazatlán', 'Juan Carlos García López'
    UNION ALL SELECT 'RAMM900725CD2', 'María Fernanda Ramírez Medina', '6695550202',
           'Av. Insurgentes 1033, Col. Juárez, Mazatlán', 'María Fernanda Ramírez Medina'
    UNION ALL SELECT 'SOTL780214LM6', 'Luis Alberto Sotelo Tirado', '6695550203',
           'Calle Aquiles Serdán 1520, Centro, Mazatlán', 'Luis Alberto Sotelo Tirado'
    UNION ALL SELECT 'VEGA920430QR8', 'Andrea Vega Guzmán', '6695550204',
           'Calle Ángel Flores 410, Centro, Mazatlán', 'Andrea Vega Guzmán'
    UNION ALL SELECT 'HBD110506EF3', 'Hotel Brisa Dorada', '6695550205',
           'Av. del Mar 2450, Zona Dorada, Mazatlán', 'Hotelera Brisa Dorada S.A. de C.V.'
    UNION ALL SELECT 'ICP140820GH4', 'Inmobiliaria Costa Pacífico', '6695550206',
           'Av. Camarón Sábalo 512, Mazatlán', 'Inmobiliaria Costa Pacífico S.A. de C.V.'
    UNION ALL SELECT 'CRP160302JK5', 'Condominio Residencial Las Palmas', '6695550207',
           'Calle Las Gaviotas 88, Mazatlán', 'Condominio Residencial Las Palmas A.C.'
    UNION ALL SELECT 'FDP120909NP7', 'Farmacias del Puerto', '6695550208',
           'Av. Rafael Buelna 305, Mazatlán', 'Farmacias del Puerto S.A. de C.V.'
    UNION ALL SELECT 'TMM150617ST9', 'Taller Mecánico Moreno', '6695550209',
           'Av. Juan Pablo II 2150, Mazatlán', 'Taller Mecánico Moreno'
) AS nuevos
WHERE NOT EXISTS (SELECT 1 FROM clientes c WHERE c.dni = nuevos.dni);

-- -------------------------------------------------------------- Productos
INSERT INTO productos (codigo, nombre, proveedor, stock, precio)
SELECT * FROM (
    -- Cerraduras y chapas
    SELECT 'CER-001' AS codigo, 'Cerradura de sobreponer derecha 4 pernos' AS nombre,
           'Distribuidora de Cerraduras del Pacífico' AS proveedor, 18 AS stock, 420.00 AS precio
    UNION ALL SELECT 'CER-002', 'Cerradura de embutir para puerta de madera', 'Distribuidora de Cerraduras del Pacífico', 12, 560.00
    UNION ALL SELECT 'CER-003', 'Chapa de pomo para recámara (latón satinado)', 'Distribuidora de Cerraduras del Pacífico', 25, 285.00
    UNION ALL SELECT 'CER-004', 'Chapa de manija para baño con seguro', 'Distribuidora de Cerraduras del Pacífico', 20, 310.00
    UNION ALL SELECT 'CER-005', 'Cerrojo de doble cilindro', 'Distribuidora de Cerraduras del Pacífico', 15, 395.00
    UNION ALL SELECT 'CER-006', 'Cilindro de repuesto 60 mm con 3 llaves', 'Distribuidora de Cerraduras del Pacífico', 30, 220.00
    -- Llaves
    UNION ALL SELECT 'LLV-001', 'Llave virgen sencilla de latón', 'Herrajes y Llaves del Noroeste', 300, 25.00
    UNION ALL SELECT 'LLV-002', 'Llave virgen de doble paleta', 'Herrajes y Llaves del Noroeste', 150, 40.00
    UNION ALL SELECT 'LLV-003', 'Llave automotriz virgen con chip transponder', 'Herrajes y Llaves del Noroeste', 40, 350.00
    UNION ALL SELECT 'LLV-004', 'Carcasa de control para llave automotriz (3 botones)', 'Herrajes y Llaves del Noroeste', 25, 280.00
    -- Candados y accesorios
    UNION ALL SELECT 'CAN-001', 'Candado de latón 40 mm', 'Suministros de Seguridad Occidente', 40, 145.00
    UNION ALL SELECT 'CAN-002', 'Candado de acero laminado 50 mm', 'Suministros de Seguridad Occidente', 30, 210.00
    UNION ALL SELECT 'CAN-003', 'Candado de combinación 4 dígitos', 'Suministros de Seguridad Occidente', 4, 175.00
    UNION ALL SELECT 'CAN-004', 'Cadena de acero templado 1.2 m', 'Suministros de Seguridad Occidente', 3, 320.00
    UNION ALL SELECT 'ACC-001', 'Cierrapuertas hidráulico', 'Suministros de Seguridad Occidente', 10, 690.00
    -- Herramienta e insumos
    UNION ALL SELECT 'HER-001', 'Juego de ganzúas profesional 24 piezas', 'Importadora de Herramienta Cerrajera', 6, 950.00
    UNION ALL SELECT 'HER-002', 'Extractor de llaves rotas (juego de 10)', 'Importadora de Herramienta Cerrajera', 8, 380.00
    UNION ALL SELECT 'HER-003', 'Lubricante de grafito en polvo 10 g', 'Importadora de Herramienta Cerrajera', 60, 65.00
    -- Cajas fuertes
    UNION ALL SELECT 'CAJ-001', 'Caja fuerte digital 35 x 25 x 25 cm', 'Cajas Fuertes y Blindaje del Norte', 5, 2850.00
    UNION ALL SELECT 'CAJ-002', 'Gabinete de seguridad para 48 llaves', 'Cajas Fuertes y Blindaje del Norte', 2, 1250.00
    -- Cerraduras electronicas
    UNION ALL SELECT 'ELE-001', 'Cerradura digital con teclado y huella', 'Electrónica y Control de Acceso Sinaloa', 7, 3450.00
    UNION ALL SELECT 'ELE-002', 'Cerradura electromagnética 280 kg', 'Electrónica y Control de Acceso Sinaloa', 6, 1150.00
) AS nuevos
WHERE NOT EXISTS (SELECT 1 FROM productos p WHERE p.codigo = nuevos.codigo);

-- -------------------------------------------------------------- Servicios
INSERT INTO servicios (codigo, nombre, precio)
SELECT * FROM (
    SELECT 'SRV-001' AS codigo, 'Duplicado de llave sencilla' AS nombre, 35.00 AS precio
    UNION ALL SELECT 'SRV-002', 'Duplicado de llave de doble paleta', 60.00
    UNION ALL SELECT 'SRV-003', 'Apertura de puerta residencial', 450.00
    UNION ALL SELECT 'SRV-004', 'Apertura de automóvil', 550.00
    UNION ALL SELECT 'SRV-005', 'Cambio de combinación de cerradura', 250.00
    UNION ALL SELECT 'SRV-006', 'Instalación de cerradura', 350.00
    UNION ALL SELECT 'SRV-007', 'Programación de llave con chip', 750.00
    UNION ALL SELECT 'SRV-008', 'Apertura de caja fuerte', 1200.00
    UNION ALL SELECT 'SRV-009', 'Servicio a domicilio (cargo por visita)', 150.00
) AS nuevos
WHERE NOT EXISTS (SELECT 1 FROM servicios s WHERE s.codigo = nuevos.codigo);

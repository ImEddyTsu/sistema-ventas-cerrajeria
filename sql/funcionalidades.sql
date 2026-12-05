-- =====================================================================
--  Nuevas funcionalidades: formas de pago, credito y abonos, cancelacion
--  de ventas, descuentos e IVA, corte de caja, entradas de mercancia,
--  cotizaciones, ordenes de servicio, bitacora, bloqueo de inicio de
--  sesion, costo y codigo de barras de productos.
--
--  Ejecutar despues de mejoras_bd.sql, servicios.sql y usuarios.sql.
--  Se puede ejecutar varias veces (MariaDB / XAMPP). No borra datos.
-- =====================================================================
USE sistemacerrajeria;
SET NAMES utf8mb4;

-- ---------------------------------------------------------- Productos
-- Costo (para calcular la ganancia) y codigo de barras (para el lector)
ALTER TABLE productos
    ADD COLUMN IF NOT EXISTS costo DECIMAL(10,2) NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS codigo_barras VARCHAR(60) NULL;

-- ------------------------------------------------------------- Ventas
--  subtotal  = suma de los renglones
--  descuento = descuento aplicado a la venta
--  iva       = IVA desglosado (informativo)
--  total     = lo que paga el cliente
--  saldo     = lo que falta por pagar (ventas a credito)
--  estado    = Pagada | Credito | Cancelada
ALTER TABLE ventas
    ADD COLUMN IF NOT EXISTS id_cliente INT NULL,
    ADD COLUMN IF NOT EXISTS subtotal DECIMAL(10,2) NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS descuento DECIMAL(10,2) NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS iva DECIMAL(10,2) NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS saldo DECIMAL(10,2) NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS estado VARCHAR(20) NOT NULL DEFAULT 'Pagada',
    ADD COLUMN IF NOT EXISTS cancelada_por VARCHAR(200) NULL,
    ADD COLUMN IF NOT EXISTS fecha_cancelacion DATETIME NULL,
    ADD COLUMN IF NOT EXISTS motivo_cancelacion VARCHAR(255) NULL;

-- Ventas anteriores: el subtotal es el total y se enlazan con su cliente por nombre
UPDATE ventas SET subtotal = total WHERE subtotal = 0 AND total > 0;
UPDATE ventas v JOIN clientes c ON c.nombre = v.cliente
SET v.id_cliente = c.id
WHERE v.id_cliente IS NULL;

-- Detalle: costo al momento de la venta, tipo y descripcion (por si despues se borra el producto)
ALTER TABLE detalle
    ADD COLUMN IF NOT EXISTS costo DECIMAL(10,2) NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS tipo VARCHAR(10) NOT NULL DEFAULT 'Producto',
    ADD COLUMN IF NOT EXISTS descripcion VARCHAR(255) NULL;

UPDATE detalle d JOIN servicios s ON s.codigo = d.cod_pro SET d.tipo = 'Servicio' WHERE d.tipo <> 'Servicio';
UPDATE detalle d JOIN productos p ON p.codigo = d.cod_pro SET d.descripcion = p.nombre WHERE d.descripcion IS NULL;
UPDATE detalle d JOIN servicios s ON s.codigo = d.cod_pro SET d.descripcion = s.nombre WHERE d.descripcion IS NULL;

-- --------------------------------------------------------------- Pagos
-- Cada venta puede tener uno o varios pagos (pago mixto) y abonos posteriores.
-- Nunca se guarda el numero completo de la tarjeta: solo autorizacion y ultimos 4.
CREATE TABLE IF NOT EXISTS pagos (
    id           INT(11)       NOT NULL AUTO_INCREMENT,
    id_venta     INT(11)       NOT NULL,
    fecha        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    forma        VARCHAR(30)   NOT NULL,
    monto        DECIMAL(10,2) NOT NULL,
    recibido     DECIMAL(10,2) NOT NULL DEFAULT 0,
    cambio       DECIMAL(10,2) NOT NULL DEFAULT 0,
    autorizacion VARCHAR(40)   NULL,
    ultimos4     VARCHAR(4)    NULL,
    comision     DECIMAL(10,2) NOT NULL DEFAULT 0,
    es_abono     TINYINT(1)    NOT NULL DEFAULT 0,
    usuario      VARCHAR(200)  NULL,
    PRIMARY KEY (id),
    KEY ix_pagos_venta (id_venta),
    KEY ix_pagos_fecha (fecha),
    CONSTRAINT fk_pagos_venta FOREIGN KEY (id_venta) REFERENCES ventas (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------- Configuracion
ALTER TABLE config
    ADD COLUMN IF NOT EXISTS iva_porcentaje DECIMAL(5,2) NOT NULL DEFAULT 16,
    ADD COLUMN IF NOT EXISTS precios_con_iva TINYINT(1) NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS comision_debito DECIMAL(5,2) NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS comision_credito DECIMAL(5,2) NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS formato_comprobante VARCHAR(10) NOT NULL DEFAULT 'Carta';

-- ------------------------------------------------- Entradas de mercancia
CREATE TABLE IF NOT EXISTS entradas (
    id        INT(11)       NOT NULL AUTO_INCREMENT,
    fecha     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    proveedor VARCHAR(200)  NOT NULL,
    usuario   VARCHAR(200)  NULL,
    total     DECIMAL(10,2) NOT NULL DEFAULT 0,
    nota      VARCHAR(255)  NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS entrada_detalle (
    id          INT(11)       NOT NULL AUTO_INCREMENT,
    id_entrada  INT(11)       NOT NULL,
    codigo      VARCHAR(30)   NOT NULL,
    descripcion VARCHAR(255)  NOT NULL,
    cantidad    INT(11)       NOT NULL,
    costo       DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id),
    KEY ix_entrada_detalle (id_entrada),
    CONSTRAINT fk_entrada_detalle FOREIGN KEY (id_entrada) REFERENCES entradas (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------- Cotizaciones
CREATE TABLE IF NOT EXISTS cotizaciones (
    id            INT(11)       NOT NULL AUTO_INCREMENT,
    fecha         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_cliente    INT(11)       NULL,
    cliente       VARCHAR(200)  NOT NULL,
    vendedor      VARCHAR(200)  NULL,
    total         DECIMAL(10,2) NOT NULL DEFAULT 0,
    vigencia_dias INT(11)       NOT NULL DEFAULT 15,
    estado        VARCHAR(20)   NOT NULL DEFAULT 'Pendiente',
    id_venta      INT(11)       NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS cotizacion_detalle (
    id             INT(11)       NOT NULL AUTO_INCREMENT,
    id_cotizacion  INT(11)       NOT NULL,
    codigo         VARCHAR(30)   NOT NULL,
    descripcion    VARCHAR(255)  NOT NULL,
    cantidad       INT(11)       NOT NULL,
    precio         DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id),
    KEY ix_cotizacion_detalle (id_cotizacion),
    CONSTRAINT fk_cotizacion_detalle FOREIGN KEY (id_cotizacion) REFERENCES cotizaciones (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------- Ordenes de servicio
CREATE TABLE IF NOT EXISTS ordenes (
    id               INT(11)       NOT NULL AUTO_INCREMENT,
    creada           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_cliente       INT(11)       NULL,
    cliente          VARCHAR(200)  NOT NULL,
    telefono         VARCHAR(40)   NULL,
    direccion        VARCHAR(255)  NULL,
    codigo_servicio  VARCHAR(30)   NOT NULL,
    servicio         VARCHAR(255)  NOT NULL,
    precio           DECIMAL(10,2) NOT NULL DEFAULT 0,
    fecha_programada DATETIME      NOT NULL,
    tecnico          VARCHAR(200)  NULL,
    estado           VARCHAR(20)   NOT NULL DEFAULT 'Pendiente',
    notas            VARCHAR(500)  NULL,
    id_venta         INT(11)       NULL,
    creada_por       VARCHAR(200)  NULL,
    PRIMARY KEY (id),
    KEY ix_ordenes_fecha (fecha_programada)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- -------------------------------------------------------------- Bitacora
CREATE TABLE IF NOT EXISTS bitacora (
    id      INT(11)      NOT NULL AUTO_INCREMENT,
    fecha   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario VARCHAR(200) NULL,
    accion  VARCHAR(60)  NOT NULL,
    detalle VARCHAR(500) NULL,
    PRIMARY KEY (id),
    KEY ix_bitacora_fecha (fecha)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ------------------------------------------- Bloqueo por intentos fallidos
ALTER TABLE usuarios
    ADD COLUMN IF NOT EXISTS intentos INT(11) NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS bloqueado_hasta DATETIME NULL;

-- =====================================================================
--  Mejoras a la base de datos "sistemacerrajeria"
--  Ejecutar una sola vez (por ejemplo en phpMyAdmin > SQL o en MySQL
--  Workbench). Solo amplia columnas: no borra ni modifica datos.
-- =====================================================================
USE sistemacerrajeria;

-- La direccion de los clientes solo admitia 11 caracteres y la razon social 20
ALTER TABLE clientes
    MODIFY direccion VARCHAR(200) NOT NULL,
    MODIFY Razon     VARCHAR(200) NULL;

-- Direccion y razon social de proveedores (antes 30)
ALTER TABLE proovedor
    MODIFY direccion VARCHAR(200) NOT NULL,
    MODIFY razon     VARCHAR(200) NULL;

-- El nombre del proveedor en productos solo admitia 20 caracteres
ALTER TABLE productos
    MODIFY proveedor VARCHAR(200) NOT NULL;

-- El codigo de producto es texto en "productos" pero numero en "detalle":
-- con esto se pueden vender productos con letras en el codigo (ej. LLV-001)
ALTER TABLE detalle
    MODIFY cod_pro VARCHAR(30) NOT NULL;

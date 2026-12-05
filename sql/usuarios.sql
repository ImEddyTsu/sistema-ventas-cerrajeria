-- =====================================================================
--  Roles de usuario
--
--  Agrega la columna "rol" a usuarios:
--    Administrador: puede usar todo, incluidas las secciones Usuarios y
--                   Configuracion.
--    Vendedor:      ventas, inventario, servicios, clientes y proveedores.
--
--  Los usuarios que ya existian quedan como Administrador, para que nadie
--  pierda acceso. Tambien evita que dos usuarios tengan el mismo nombre de
--  usuario. Se puede ejecutar varias veces (MariaDB / XAMPP).
-- =====================================================================
USE sistemacerrajeria;

ALTER TABLE usuarios
    ADD COLUMN IF NOT EXISTS rol VARCHAR(20) NOT NULL DEFAULT 'Vendedor';

-- Solo la primera vez: los usuarios existentes pasan a Administrador
UPDATE usuarios SET rol = 'Administrador'
WHERE NOT EXISTS (SELECT 1 FROM (SELECT id FROM usuarios WHERE rol = 'Administrador') AS a);

CREATE UNIQUE INDEX IF NOT EXISTS uk_usuarios_correo ON usuarios (correo);

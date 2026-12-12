# Sistema de ventas para cerrajería

[![CI](https://github.com/ImEddyTsu/sistema-ventas-cerrajeria/actions/workflows/ci.yml/badge.svg)](https://github.com/ImEddyTsu/sistema-ventas-cerrajeria/actions/workflows/ci.yml)

Aplicación de escritorio para administrar una cerrajería: punto de venta, inventario, servicios a domicilio, cobranza, corte de caja y reportes. Está hecha en **Java (Swing)** con **MySQL/MariaDB**.

Se usa en producción en la cerrajería. Cada cambio pasa por integración continua (**GitHub Actions**, con un pipeline equivalente para **Azure Pipelines**) que compila con **Maven**, corre pruebas unitarias y de integración contra **MariaDB en Docker**, y genera el paquete de instalación. Detalles en [Integración continua y pruebas](#integración-continua-y-pruebas).

![Nueva venta](docs/capturas/nueva-venta.png)

## Funcionalidades

**Ventas**
- Punto de venta que busca por código, por **código de barras** (con lector) o por nombre.
- Cobro con **varias formas de pago** en la misma venta:
  - Efectivo, con cálculo de cambio.
  - Tarjeta de débito o crédito, con número de autorización y últimos 4 dígitos.
  - Transferencia.
- **Descuentos** e **IVA** configurables, con precios con o sin IVA incluido.
- **Ventas a crédito** con abonos y saldo por cliente.
- **Cotizaciones** en PDF que se convierten en venta con un clic.
- Comprobante en PDF tamaño carta o **ticket de 80 mm** para impresora térmica.
- **Cancelación de ventas**: devuelve el stock y deja la venta en el historial con el motivo.

**Operación**
- **Corte de caja** del día por forma de pago y por vendedor:
  - Efectivo esperado en caja.
  - Comisiones de la terminal.
  - Crédito otorgado.
  - Exportación a PDF.
- **Órdenes de servicio a domicilio** con cliente, dirección, fecha y hora, técnico y estado. Al cobrarlas se convierten en venta.
- **Entradas de mercancía** de proveedores: suman al stock y registran el costo.
- Alerta de **stock bajo** y exportación del inventario a Excel.

**Reportes y administración**
- Productos y servicios más vendidos, ventas por vendedor, y ventas y **ganancia por mes**.
- Panel de inicio con indicadores y gráfica de ventas (JFreeChart).
- **Usuarios con roles**:
  - Administrador: acceso completo.
  - Vendedor: sin acceso a configuración, usuarios, reportes ni cancelaciones.
- **Bitácora** de auditoría con inicios de sesión, cambios en catálogos, ventas, cancelaciones y configuración.

**Seguridad**
- Contraseñas guardadas con hash y sal (PBKDF2). Las contraseñas antiguas en texto plano se migran solas.
- Bloqueo temporal del usuario tras 5 intentos fallidos.
- No se guardan números de tarjeta: solo la autorización y, de forma opcional, los últimos 4 dígitos.
- Respaldo de la base de datos a un archivo `.sql` desde la aplicación.

## Capturas

| Cobro con pago mixto | Corte de caja |
|---|---|
| ![Cobro](docs/capturas/cobro.png) | ![Corte de caja](docs/capturas/corte-de-caja.png) |

| Historial de ventas | Reportes |
|---|---|
| ![Historial](docs/capturas/historial.png) | ![Reportes](docs/capturas/reportes.png) |

| Órdenes de servicio | Inventario |
|---|---|
| ![Órdenes](docs/capturas/ordenes.png) | ![Productos](docs/capturas/productos.png) |

## Tecnologías

| | |
|---|---|
| Lenguaje | Java 8, Swing (NetBeans GUI Builder) |
| Base de datos | MySQL / MariaDB (XAMPP) con JDBC |
| PDF | iText 5 |
| Excel | Apache POI |
| Gráficas | JFreeChart |
| Otros | JCalendar, SwingX |
| Construcción | Maven con Maven Wrapper (el proyecto de NetBeans sigue funcionando) |
| Pruebas | JUnit 5, JaCoCo (cobertura) |
| Integración continua | GitHub Actions y Azure Pipelines (agente self-hosted) |
| Contenedores | Docker Compose (MariaDB para desarrollo y pruebas) |

## Arquitectura

```
src/
├── Modelo/      Entidades y acceso a datos (DAO)
│                VentaDAO, ProductosDAO, DocumentosDAO, ReporteDAO, ...
│                Operaciones en transacción, ej.: venta + detalle + stock + pagos
├── Vista/       Pantallas Swing
│                Tema.java / Ui.java: tema visual propio y componentes reutilizables
│                Panel*.java: cada sección del menú; Dialogo*.java: ventanas de cobro y búsqueda
├── Reportes/    Comprobantes, tickets, cotizaciones y corte de caja en PDF; exportación a Excel
└── Img/         Iconos
sql/             Estructura de la base y scripts de actualización
```

- Todas las operaciones con dinero o inventario se hacen en una **transacción**. Por ejemplo, si no hay stock suficiente, no se guarda nada de la venta.
- Consultas con `PreparedStatement` y `try-with-resources`.
- El diseño se aplica al iniciar la ventana, sin modificar el código generado por NetBeans.

## Integración continua y pruebas

Cada push ejecuta el workflow de GitHub Actions [`.github/workflows/ci.yml`](.github/workflows/ci.yml). El mismo proceso corre en Azure Pipelines ([`azure-pipelines.yml`](azure-pipelines.yml)) sobre un agente propio (self-hosted) en Windows.

```
push
  └─ GitHub Actions (Ubuntu) / Azure Pipelines (agente propio en Windows)
       ├─ docker compose up        MariaDB con la estructura y los datos de ejemplo
       ├─ mvn verify -Pintegracion
       │    ├─ compila para Java 8
       │    ├─ pruebas unitarias       IVA, comisiones, contraseñas, pagos, redondeo
       │    └─ pruebas de integración  ventas, crédito, abonos y cancelaciones contra MariaDB
       ├─ publica el resumen de pruebas y la cobertura (JaCoCo)
       └─ publica el paquete de instalación: .jar + config.properties + sql/
```

Las pruebas de integración revisan lo más delicado del sistema:

- Una venta sin stock suficiente **no guarda nada** (rollback de la transacción).
- Una venta pagada descuenta el stock y guarda detalle, costo y pagos.
- Un pago parcial deja la venta a crédito, y los abonos la liquidan.
- Cancelar una venta regresa el inventario y no se puede cancelar dos veces.

### Correrlo en tu equipo

Requisitos: JDK 17 o superior y Docker Desktop. Maven no hace falta: el proyecto trae el Maven Wrapper (`mvnw.cmd` en Windows, `./mvnw` en Linux/Mac).

```bash
mvnw verify                   # compila, pruebas unitarias y genera el .jar
docker compose up -d          # MariaDB en el puerto 3307 con datos de ejemplo
mvnw verify -Pintegracion     # además, las pruebas contra esa base
docker compose down           # apagar la base
```

- El ejecutable queda en `target/sistema-ventas-cerrajeria.jar` y ya incluye todas las librerías: para instalarlo basta copiarlo junto con `config.properties`.
- Las pruebas de integración usan la base de Docker (puerto 3307), **nunca la de XAMPP** (3306).
- El reporte de cobertura queda en `target/site/jacoco/index.html`.

## Instalación

1. Instala **XAMPP** (MySQL/MariaDB) y **NetBeans** con JDK 8 o superior.
2. Crea la base de datos ejecutando `sql/sistemacerrajeria.sql`, ya sea en phpMyAdmin (pestaña *Importar*) o desde la consola:
   ```
   mysql -u root < sql/sistemacerrajeria.sql
   ```
3. Opcional: carga los datos de ejemplo (proveedores, clientes, productos y servicios):
   ```
   mysql -u root < sql/datos_ejemplo.sql
   ```
4. Revisa `config.properties` (usuario y contraseña de MySQL, stock mínimo y carpeta de comprobantes). Los datos de conexión también se pueden pasar al ejecutar, sin tocar el archivo: `java -Ddb.url=... -Ddb.usuario=... -Ddb.clave=... -jar sistema-ventas-cerrajeria.jar`.

   > **Con Docker en lugar de XAMPP:** `docker compose up -d` crea la base con datos de ejemplo. En `config.properties` usa `db.url=jdbc:mysql://localhost:3307/sistemacerrajeria` y `db.clave=cerrajeria`.
5. Abre el proyecto en NetBeans y ejecútalo. Las librerías vienen en `librerias/`.

**Usuario inicial:** `admin` · **Contraseña:** `admin123`. Cámbiala desde el menú lateral, opción *Contraseña*.

> Los scripts `mejoras_bd.sql`, `servicios.sql`, `usuarios.sql` y `funcionalidades.sql` solo sirven para actualizar bases creadas con versiones anteriores. Se pueden ejecutar varias veces sin duplicar nada.

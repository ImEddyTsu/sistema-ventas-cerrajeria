package Modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de integracion de VentaDAO contra una base MariaDB real
 * (la de docker-compose.yml). Se ejecutan con: mvn verify -Pintegracion
 *
 * Revisan que las ventas sean transaccionales: o se guarda todo (venta,
 * detalle, pagos y stock) o no se guarda nada.
 */
class VentaDAOIT {

    private final VentaDAO dao = new VentaDAO();
    private final List<Integer> ventasCreadas = new ArrayList<>();
    private String codigo;

    @BeforeAll
    static void esperarBase() throws InterruptedException {
        // En el pipeline la base puede tardar unos segundos en arrancar
        SQLException ultimo = null;
        for (int i = 0; i < 30; i++) {
            try (Connection con = new ConexionBD().getConnection();
                    ResultSet rs = con.createStatement().executeQuery("SELECT COUNT(*) FROM productos")) {
                return;
            } catch (SQLException e) {
                ultimo = e;
                Thread.sleep(2000);
            }
        }
        throw new IllegalStateException("No hay conexion con la base de pruebas. "
                + "Levantala con: docker compose up -d", ultimo);
    }

    @BeforeEach
    void crearProducto() throws SQLException {
        codigo = "IT-" + System.nanoTime() % 100000000;
        ejecutar("INSERT INTO productos (codigo, nombre, proveedor, stock, precio, costo) VALUES (?, ?, 'Pruebas', 10, 150.00, 90.00)",
                codigo, "Chapa de prueba " + codigo);
    }

    @AfterEach
    void limpiar() throws SQLException {
        for (int id : ventasCreadas) {
            ejecutar("DELETE FROM pagos WHERE id_venta = ?", id);
            ejecutar("DELETE FROM detalle WHERE id_venta = ?", id);
            ejecutar("DELETE FROM ventas WHERE id = ?", id);
        }
        ejecutar("DELETE FROM productos WHERE codigo = ?", codigo);
    }

    @Test
    @DisplayName("Una venta pagada descuenta el stock y guarda detalle y pagos")
    void ventaPagadaDescuentaStock() throws SQLException {
        int id = vender(2, 300.00);

        assertEquals(8, stock());
        assertEquals(Venta.PAGADA, valor("SELECT estado FROM ventas WHERE id = ?", id));
        assertEquals("0.00", valor("SELECT saldo FROM ventas WHERE id = ?", id));
        assertEquals("1", valor("SELECT COUNT(*) FROM detalle WHERE id_venta = ?", id));
        assertEquals("90.00", valor("SELECT costo FROM detalle WHERE id_venta = ?", id));
        assertEquals("1", valor("SELECT COUNT(*) FROM pagos WHERE id_venta = ?", id));
    }

    @Test
    @DisplayName("Si se paga una parte, la venta queda a credito con saldo")
    void ventaACredito() throws SQLException {
        int id = vender(2, 100.00);

        assertEquals(Venta.CREDITO, valor("SELECT estado FROM ventas WHERE id = ?", id));
        assertEquals("200.00", valor("SELECT saldo FROM ventas WHERE id = ?", id));
    }

    @Test
    @DisplayName("Los abonos bajan el saldo y al liquidar la venta queda pagada")
    void abonosLiquidanLaVenta() throws SQLException {
        int id = vender(2, 100.00);   // total $300, saldo $200

        assertEquals(50.00, dao.RegistrarAbono(id, pago(150.00)), 0.001);
        assertEquals(0.00, dao.RegistrarAbono(id, pago(50.00)), 0.001);
        assertEquals(Venta.PAGADA, valor("SELECT estado FROM ventas WHERE id = ?", id));
        assertThrows(SQLException.class, () -> dao.RegistrarAbono(id, pago(1.00)));
    }

    @Test
    @DisplayName("Sin stock suficiente no se guarda nada (rollback)")
    void sinStockNoSeGuardaNada() throws SQLException {
        String ventasAntes = valor("SELECT COUNT(*) FROM ventas");

        SQLException e = assertThrows(SQLException.class, () -> vender(11, 1650.00));

        assertTrue(e.getMessage().contains("Stock insuficiente"));
        assertEquals(10, stock());
        assertEquals(ventasAntes, valor("SELECT COUNT(*) FROM ventas"));
    }

    @Test
    @DisplayName("Cancelar una venta regresa el stock y la deja en el historial")
    void cancelarRegresaStock() throws SQLException {
        int id = vender(3, 450.00);
        assertEquals(7, stock());

        dao.CancelarVenta(id, "Prueba automatica", "pipeline");

        assertEquals(10, stock());
        assertEquals(Venta.CANCELADA, valor("SELECT estado FROM ventas WHERE id = ?", id));
        assertThrows(SQLException.class, () -> dao.CancelarVenta(id, "otra vez", "pipeline"));
    }

    // ------------------------------------------------------------ ayudas

    private int vender(int cantidad, double pagado) throws SQLException {
        Venta v = new Venta();
        v.setCliente("Público en general");
        v.setVendedor("pipeline");
        v.setSubtotal(cantidad * 150.00);
        v.setTotal(cantidad * 150.00);
        Detalle d = new Detalle(0, codigo, cantidad, 150.00, 0);
        int id = dao.GuardarVenta(v, Arrays.asList(d), Arrays.asList(pago(pagado)));
        ventasCreadas.add(id);
        return id;
    }

    private static Pago pago(double monto) {
        Pago p = new Pago();
        p.setForma(Pago.EFECTIVO);
        p.setMonto(monto);
        p.setRecibido(monto);
        p.setUsuario("pipeline");
        return p;
    }

    private int stock() throws SQLException {
        return Integer.parseInt(valor("SELECT stock FROM productos WHERE codigo = ?", codigo));
    }

    private static String valor(String sql, Object... params) throws SQLException {
        try (Connection con = new ConexionBD().getConnection();
                PreparedStatement ps = preparar(con, sql, params);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : null;
        }
    }

    private static void ejecutar(String sql, Object... params) throws SQLException {
        try (Connection con = new ConexionBD().getConnection();
                PreparedStatement ps = preparar(con, sql, params)) {
            ps.executeUpdate();
        }
    }

    private static PreparedStatement preparar(Connection con, String sql, Object... params) throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
        return ps;
    }
}

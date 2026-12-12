package Modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Reglas de ventas y detalle que no necesitan base de datos. */
class VentaTest {

    private static final double CENTAVO = 0.005;

    @Test
    @DisplayName("Lo pagado es el total menos el saldo pendiente")
    void pagadoEsTotalMenosSaldo() {
        Venta v = new Venta();
        v.setTotal(850);
        v.setSaldo(300);
        assertEquals(550, v.getPagado(), CENTAVO);
    }

    @Test
    @DisplayName("Una venta nueva esta pagada y no cancelada")
    void estadoInicial() {
        Venta v = new Venta();
        assertEquals(Venta.PAGADA, v.getEstado());
        assertFalse(v.esCancelada());
        v.setEstado(Venta.CANCELADA);
        assertTrue(v.esCancelada());
    }

    @Test
    @DisplayName("El importe de una linea es cantidad por precio")
    void importeDelDetalle() {
        Detalle d = new Detalle(0, "CHA-01", 3, 45.50, 0);
        assertEquals(136.50, d.getImporte(), CENTAVO);
    }

    @Test
    @DisplayName("Una linea es producto por defecto y puede ser servicio")
    void tipoDeLinea() {
        Detalle d = new Detalle();
        assertFalse(d.esServicio());
        d.setTipo(Detalle.SERVICIO);
        assertTrue(d.esServicio());
    }

    @Test
    @DisplayName("Los importes se redondean a centavos")
    void redondeoACentavos() {
        assertEquals(10.13, VentaDAO.r2(10.125), 0);
        assertEquals(0.30, VentaDAO.r2(0.1 + 0.2), 0);
        assertEquals(99.99, VentaDAO.r2(99.994), 0);
    }

    @Test
    @DisplayName("inicioDelDia regresa la medianoche del dia indicado")
    void inicioDelDia() {
        Date fecha = new GregorianCalendar(2026, Calendar.DECEMBER, 12, 18, 45, 30).getTime();

        Calendar hoy = Calendar.getInstance();
        hoy.setTime(VentaDAO.inicioDelDia(fecha, 0));
        assertEquals(12, hoy.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, hoy.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, hoy.get(Calendar.MINUTE));

        Calendar antes = Calendar.getInstance();
        antes.setTime(VentaDAO.inicioDelDia(fecha, -12));
        assertEquals(30, antes.get(Calendar.DAY_OF_MONTH));
        assertEquals(Calendar.NOVEMBER, antes.get(Calendar.MONTH));
    }

    @Test
    @DisplayName("Si los pagos superan el total, la venta se rechaza antes de tocar la base")
    void pagosMayoresAlTotal() {
        Venta v = new Venta();
        v.setTotal(100);
        Pago p = new Pago();
        p.setMonto(150);

        SQLException e = assertThrows(SQLException.class,
                () -> new VentaDAO().GuardarVenta(v, Collections.<Detalle>emptyList(), Arrays.asList(p)));
        assertTrue(e.getMessage().contains("superan el total"));
    }

    @Test
    @DisplayName("Formato de dinero: $1,234.50")
    void formatoDinero() {
        assertEquals("$1,234.50", Formato.dinero(1234.5));
        assertEquals("$0.00", Formato.dinero(0));
        assertEquals("", Formato.texto(null));
        assertEquals("15", Formato.texto(15));
    }
}

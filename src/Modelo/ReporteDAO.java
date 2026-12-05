package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** Consultas para el corte de caja y los reportes. Nunca cuentan ventas canceladas. */
public class ReporteDAO {

    private final ConexionBD cn = new ConexionBD();

    /** Resultado del corte de caja de un dia. */
    public static class Corte {
        /** Filas {forma, movimientos, cobrado, comision, neto}. */
        public final List<Object[]> porForma = new ArrayList<>();
        public int ventas;
        public double vendido;
        public double descuentos;
        public double cobrado;
        public double efectivo;
        public double comisiones;
        public double abonos;
        public double credito;
        public int canceladas;
        public double montoCancelado;
    }

    /**
     * Corte de caja del dia. Si vendedor no es null solo cuenta lo que cobro
     * ese usuario.
     */
    public Corte CorteDeCaja(Date dia, String vendedor) {
        Corte c = new Corte();
        Timestamp desde = new Timestamp(VentaDAO.inicioDelDia(dia, 0).getTime());
        Timestamp hasta = new Timestamp(VentaDAO.inicioDelDia(dia, 1).getTime());
        String filtroPago = vendedor == null ? "" : " AND p.usuario = ?";
        String filtroVenta = vendedor == null ? "" : " AND v.vendedor = ?";
        try (Connection con = cn.getConnection()) {
            // Dinero recibido por forma de pago (ventas del dia y abonos del dia)
            String sql = "SELECT p.forma, COUNT(*), SUM(p.monto), SUM(p.comision), SUM(CASE WHEN p.es_abono THEN p.monto ELSE 0 END) "
                    + "FROM pagos p JOIN ventas v ON v.id = p.id_venta "
                    + "WHERE p.fecha >= ? AND p.fecha < ? AND v.estado <> 'Cancelada'" + filtroPago
                    + " GROUP BY p.forma ORDER BY SUM(p.monto) DESC";
            try (PreparedStatement ps = preparar(con, sql, desde, hasta, vendedor);
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String forma = rs.getString(1);
                    double monto = rs.getDouble(3);
                    double comision = rs.getDouble(4);
                    c.porForma.add(new Object[]{forma, rs.getInt(2), monto, comision, monto - comision});
                    c.cobrado += monto;
                    c.comisiones += comision;
                    c.abonos += rs.getDouble(5);
                    if (Pago.EFECTIVO.equals(forma)) {
                        c.efectivo += monto;
                    }
                }
            }
            // Ventas anteriores a las formas de pago (no tienen pagos registrados)
            sql = "SELECT COUNT(*), COALESCE(SUM(v.total),0) FROM ventas v WHERE v.fecha >= ? AND v.fecha < ? "
                    + "AND v.estado <> 'Cancelada' AND NOT EXISTS (SELECT 1 FROM pagos p WHERE p.id_venta = v.id)"
                    + " AND v.saldo = 0" + filtroVenta;
            try (PreparedStatement ps = preparar(con, sql, desde, hasta, vendedor);
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    double monto = rs.getDouble(2);
                    c.porForma.add(new Object[]{"Sin forma de pago registrada", rs.getInt(1), monto, 0.0, monto});
                    c.cobrado += monto;
                }
            }
            // Ventas del dia y credito otorgado
            sql = "SELECT COUNT(*), COALESCE(SUM(v.total),0), COALESCE(SUM(v.descuento),0), "
                    + "COALESCE(SUM(v.total - (SELECT COALESCE(SUM(p.monto),0) FROM pagos p WHERE p.id_venta = v.id AND p.es_abono = 0)),0) "
                    + "FROM ventas v WHERE v.fecha >= ? AND v.fecha < ? AND v.estado <> 'Cancelada'" + filtroVenta;
            try (PreparedStatement ps = preparar(con, sql, desde, hasta, vendedor);
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    c.ventas = rs.getInt(1);
                    c.vendido = rs.getDouble(2);
                    c.descuentos = rs.getDouble(3);
                    c.credito = rs.getDouble(4);
                }
            }
            // Ventas sin pagos registrados no son credito
            for (Object[] f : c.porForma) {
                if ("Sin forma de pago registrada".equals(f[0])) {
                    c.credito -= (Double) f[2];
                }
            }
            c.credito = Math.max(0, VentaDAO.r2(c.credito));
            // Canceladas en el dia
            sql = "SELECT COUNT(*), COALESCE(SUM(v.total),0) FROM ventas v WHERE v.fecha_cancelacion >= ? AND v.fecha_cancelacion < ?"
                    + filtroVenta;
            try (PreparedStatement ps = preparar(con, sql, desde, hasta, vendedor);
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    c.canceladas = rs.getInt(1);
                    c.montoCancelado = rs.getDouble(2);
                }
            }
        } catch (SQLException e) {
            System.out.println("CorteDeCaja: " + e);
        }
        return c;
    }

    /** Vendedores que tienen ventas o pagos (para el filtro del corte). */
    public List<String> Vendedores() {
        List<String> lista = new ArrayList<>();
        String sql = "SELECT DISTINCT vendedor FROM ventas UNION SELECT DISTINCT usuario FROM pagos WHERE usuario IS NOT NULL ORDER BY 1";
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(rs.getString(1));
            }
        } catch (SQLException e) {
            System.out.println("Vendedores: " + e);
        }
        return lista;
    }

    /** Filas {tipo, codigo, descripcion, cantidad, importe, ganancia} ordenadas por importe. */
    public List<Object[]> MasVendidos(Date desde, Date hasta) {
        String sql = "SELECT d.tipo, d.cod_pro, MAX(COALESCE(d.descripcion, d.cod_pro)), SUM(d.cantidad), "
                + "SUM(d.cantidad * d.precio), SUM(d.cantidad * (d.precio - d.costo)) "
                + "FROM detalle d JOIN ventas v ON v.id = d.id_venta "
                + "WHERE v.fecha >= ? AND v.fecha < ? AND v.estado <> 'Cancelada' "
                + "GROUP BY d.tipo, d.cod_pro ORDER BY 5 DESC";
        return consultar(sql, desde, hasta, 6);
    }

    /** Filas {vendedor, ventas, total, descuentos, promedio}. */
    public List<Object[]> PorVendedor(Date desde, Date hasta) {
        String sql = "SELECT vendedor, COUNT(*), SUM(total), SUM(descuento), AVG(total) FROM ventas "
                + "WHERE fecha >= ? AND fecha < ? AND estado <> 'Cancelada' GROUP BY vendedor ORDER BY 3 DESC";
        return consultar(sql, desde, hasta, 5);
    }

    /**
     * Filas {mes (1-12), ventas, vendido, costo, ganancia} de un anio.
     * Ganancia = vendido - costo de los productos (los servicios no tienen costo).
     */
    public List<Object[]> PorMes(int anio) {
        List<Object[]> lista = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            lista.add(new Object[]{m, 0, 0.0, 0.0, 0.0});
        }
        String sql = "SELECT MONTH(v.fecha), COUNT(*), SUM(v.total), "
                + "SUM((SELECT COALESCE(SUM(d.cantidad * d.costo),0) FROM detalle d WHERE d.id_venta = v.id)) "
                + "FROM ventas v WHERE YEAR(v.fecha) = ? AND v.estado <> 'Cancelada' GROUP BY MONTH(v.fecha)";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, anio);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int m = rs.getInt(1);
                    double vendido = rs.getDouble(3);
                    double costo = rs.getDouble(4);
                    lista.set(m - 1, new Object[]{m, rs.getInt(2), vendido, costo, vendido - costo});
                }
            }
        } catch (SQLException e) {
            System.out.println("PorMes: " + e);
        }
        return lista;
    }

    private List<Object[]> consultar(String sql, Date desde, Date hasta, int columnas) {
        List<Object[]> lista = new ArrayList<>();
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, new Timestamp(VentaDAO.inicioDelDia(desde, 0).getTime()));
            ps.setTimestamp(2, new Timestamp(VentaDAO.inicioDelDia(hasta, 1).getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] fila = new Object[columnas];
                    for (int i = 0; i < columnas; i++) {
                        Object o = rs.getObject(i + 1);
                        fila[i] = o instanceof java.math.BigDecimal ? ((java.math.BigDecimal) o).doubleValue()
                                : o instanceof Long ? ((Long) o).intValue() : o;
                    }
                    lista.add(fila);
                }
            }
        } catch (SQLException e) {
            System.out.println("Reporte: " + e);
        }
        return lista;
    }

    private static PreparedStatement preparar(Connection con, String sql, Timestamp desde, Timestamp hasta, String vendedor)
            throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setTimestamp(1, desde);
        ps.setTimestamp(2, hasta);
        if (vendedor != null) {
            ps.setString(3, vendedor);
        }
        return ps;
    }
}

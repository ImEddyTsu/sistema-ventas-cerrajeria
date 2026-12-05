package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Acceso a las tablas "ventas", "detalle" y "pagos". */
public class VentaDAO {

    private final ConexionBD cn = new ConexionBD();

    /** Ventas que si cuentan (no canceladas). */
    private static final String VALIDAS = "estado <> '" + Venta.CANCELADA + "'";

    /**
     * Guarda la venta, su detalle y sus pagos, y descuenta el stock de los
     * productos, todo en una sola transaccion: si algo falla (por ejemplo, ya
     * no hay stock) no se guarda nada. Los servicios no tienen stock.
     *
     * Si los pagos no cubren el total, la diferencia queda como saldo
     * pendiente (venta a credito).
     *
     * @return el id (numero) de la venta registrada
     */
    public int GuardarVenta(Venta v, List<Detalle> detalle, List<Pago> pagos) throws SQLException {
        double pagado = 0;
        for (Pago p : pagos) {
            pagado += p.getMonto();
        }
        double saldo = r2(v.getTotal() - pagado);
        if (saldo < 0) {
            throw new SQLException("Los pagos (" + Formato.dinero(pagado) + ") superan el total de la venta.");
        }
        v.setSaldo(saldo);
        v.setEstado(saldo > 0 ? Venta.CREDITO : Venta.PAGADA);

        try (Connection con = cn.getConnection()) {
            con.setAutoCommit(false);
            try {
                int idVenta;
                String sqlVenta = "INSERT INTO ventas (cliente, id_cliente, vendedor, subtotal, descuento, iva, total, saldo, estado) "
                        + "VALUES (?,?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, v.getCliente());
                    if (v.getIdCliente() > 0) {
                        ps.setInt(2, v.getIdCliente());
                    } else {
                        ps.setNull(2, java.sql.Types.INTEGER);
                    }
                    ps.setString(3, v.getVendedor());
                    ps.setDouble(4, r2(v.getSubtotal()));
                    ps.setDouble(5, r2(v.getDescuento()));
                    ps.setDouble(6, r2(v.getIva()));
                    ps.setDouble(7, r2(v.getTotal()));
                    ps.setDouble(8, saldo);
                    ps.setString(9, v.getEstado());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("No se obtuvo el numero de la venta");
                        }
                        idVenta = rs.getInt(1);
                    }
                }

                String sqlDet = "INSERT INTO detalle (cod_pro, cantidad, precio, id_venta, costo, tipo, descripcion) VALUES (?,?,?,?,?,?,?)";
                String sqlStock = "UPDATE productos SET stock = stock - ? WHERE codigo = ? AND stock >= ?";
                try (PreparedStatement det = con.prepareStatement(sqlDet);
                        PreparedStatement stock = con.prepareStatement(sqlStock);
                        PreparedStatement servicio = con.prepareStatement("SELECT nombre FROM servicios WHERE codigo = ?");
                        PreparedStatement producto = con.prepareStatement("SELECT nombre, costo FROM productos WHERE codigo = ?")) {
                    for (Detalle d : detalle) {
                        String nombre = d.getDescripcion();
                        double costo = 0;
                        String tipo = Detalle.SERVICIO;
                        producto.setString(1, d.getCod_pro());
                        try (ResultSet rs = producto.executeQuery()) {
                            if (rs.next()) {
                                tipo = Detalle.PRODUCTO;
                                costo = rs.getDouble("costo");
                                nombre = nombre == null ? rs.getString("nombre") : nombre;
                            }
                        }
                        if (Detalle.SERVICIO.equals(tipo)) {
                            servicio.setString(1, d.getCod_pro());
                            try (ResultSet rs = servicio.executeQuery()) {
                                if (!rs.next()) {
                                    throw new SQLException("No existe el producto o servicio " + d.getCod_pro());
                                }
                                nombre = nombre == null ? rs.getString(1) : nombre;
                            }
                        }
                        d.setTipo(tipo);
                        d.setCosto(costo);
                        d.setDescripcion(nombre);

                        det.setString(1, d.getCod_pro());
                        det.setInt(2, d.getCantidad());
                        det.setDouble(3, d.getPrecio());
                        det.setInt(4, idVenta);
                        det.setDouble(5, costo);
                        det.setString(6, tipo);
                        det.setString(7, nombre);
                        det.executeUpdate();

                        if (d.esServicio()) {
                            continue;
                        }
                        stock.setInt(1, d.getCantidad());
                        stock.setString(2, d.getCod_pro());
                        stock.setInt(3, d.getCantidad());
                        if (stock.executeUpdate() == 0) {
                            throw new SQLException("Stock insuficiente para \"" + nombre + "\"");
                        }
                    }
                }
                for (Pago p : pagos) {
                    p.setIdVenta(idVenta);
                    insertarPago(con, p);
                }
                con.commit();
                v.setId(idVenta);
                return idVenta;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private static void insertarPago(Connection con, Pago p) throws SQLException {
        String sql = "INSERT INTO pagos (id_venta, forma, monto, recibido, cambio, autorizacion, ultimos4, comision, es_abono, usuario) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getIdVenta());
            ps.setString(2, p.getForma());
            ps.setDouble(3, r2(p.getMonto()));
            ps.setDouble(4, r2(p.getRecibido()));
            ps.setDouble(5, r2(p.getCambio()));
            ps.setString(6, vacioANull(p.getAutorizacion()));
            ps.setString(7, vacioANull(p.getUltimos4()));
            ps.setDouble(8, r2(p.getComision()));
            ps.setBoolean(9, p.isAbono());
            ps.setString(10, p.getUsuario());
            ps.executeUpdate();
        }
    }

    /**
     * Cancela una venta: regresa al inventario los productos vendidos y la
     * marca como cancelada (no se borra, sigue en el historial).
     */
    public void CancelarVenta(int idVenta, String motivo, String usuario) throws SQLException {
        try (Connection con = cn.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement("SELECT estado FROM ventas WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, idVenta);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("No existe la venta " + idVenta);
                        }
                        if (Venta.CANCELADA.equals(rs.getString(1))) {
                            throw new SQLException("La venta ya estaba cancelada.");
                        }
                    }
                }
                String sqlDev = "UPDATE productos p JOIN detalle d ON d.cod_pro = p.codigo "
                        + "SET p.stock = p.stock + d.cantidad WHERE d.id_venta = ? AND d.tipo = 'Producto'";
                try (PreparedStatement ps = con.prepareStatement(sqlDev)) {
                    ps.setInt(1, idVenta);
                    ps.executeUpdate();
                }
                String sql = "UPDATE ventas SET estado = ?, saldo = 0, cancelada_por = ?, fecha_cancelacion = NOW(), "
                        + "motivo_cancelacion = ? WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, Venta.CANCELADA);
                    ps.setString(2, usuario);
                    ps.setString(3, motivo);
                    ps.setInt(4, idVenta);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /**
     * Registra un abono a una venta a credito.
     *
     * @return el saldo que queda
     */
    public double RegistrarAbono(int idVenta, Pago p) throws SQLException {
        try (Connection con = cn.getConnection()) {
            con.setAutoCommit(false);
            try {
                double saldo;
                try (PreparedStatement ps = con.prepareStatement("SELECT saldo, estado FROM ventas WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, idVenta);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("No existe la venta " + idVenta);
                        }
                        if (Venta.CANCELADA.equals(rs.getString(2))) {
                            throw new SQLException("La venta está cancelada.");
                        }
                        saldo = rs.getDouble(1);
                    }
                }
                if (r2(p.getMonto()) > r2(saldo)) {
                    throw new SQLException("El abono (" + Formato.dinero(p.getMonto()) + ") es mayor que el saldo ("
                            + Formato.dinero(saldo) + ").");
                }
                p.setIdVenta(idVenta);
                p.setAbono(true);
                insertarPago(con, p);
                double nuevo = r2(saldo - p.getMonto());
                try (PreparedStatement ps = con.prepareStatement("UPDATE ventas SET saldo = ?, estado = ? WHERE id = ?")) {
                    ps.setDouble(1, nuevo);
                    ps.setString(2, nuevo > 0 ? Venta.CREDITO : Venta.PAGADA);
                    ps.setInt(3, idVenta);
                    ps.executeUpdate();
                }
                con.commit();
                return nuevo;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public List<Pago> ListarPagos(int idVenta) {
        List<Pago> lista = new ArrayList<>();
        String sql = "SELECT * FROM pagos WHERE id_venta = ? ORDER BY id";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leerPago(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("ListarPagos: " + e);
        }
        return lista;
    }

    static Pago leerPago(ResultSet rs) throws SQLException {
        Pago p = new Pago();
        p.setId(rs.getInt("id"));
        p.setIdVenta(rs.getInt("id_venta"));
        p.setFecha(new Date(rs.getTimestamp("fecha").getTime()));
        p.setForma(rs.getString("forma"));
        p.setMonto(rs.getDouble("monto"));
        p.setRecibido(rs.getDouble("recibido"));
        p.setCambio(rs.getDouble("cambio"));
        p.setAutorizacion(rs.getString("autorizacion"));
        p.setUltimos4(rs.getString("ultimos4"));
        p.setComision(rs.getDouble("comision"));
        p.setAbono(rs.getBoolean("es_abono"));
        p.setUsuario(rs.getString("usuario"));
        return p;
    }

    public List<Venta> ListarVentas() {
        return ListarVentas(null, null);
    }

    private static final String SELECT_VENTAS = "SELECT v.*, (SELECT GROUP_CONCAT(DISTINCT p.forma ORDER BY p.forma SEPARATOR ', ') "
            + "FROM pagos p WHERE p.id_venta = v.id) AS formas FROM ventas v ";

    /** Ventas entre dos fechas (incluidas). Si una fecha es null no se filtra por ella. */
    public List<Venta> ListarVentas(Date desde, Date hasta) {
        StringBuilder sql = new StringBuilder(SELECT_VENTAS + "WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (desde != null) {
            sql.append(" AND v.fecha >= ?");
            params.add(new Timestamp(inicioDelDia(desde, 0).getTime()));
        }
        if (hasta != null) {
            sql.append(" AND v.fecha < ?");
            params.add(new Timestamp(inicioDelDia(hasta, 1).getTime()));
        }
        sql.append(" ORDER BY v.id DESC");
        return listar(sql.toString(), params.toArray());
    }

    /** Compras de un cliente (por id o, en ventas antiguas, por nombre). */
    public List<Venta> ListarPorCliente(int idCliente, String nombre) {
        return listar(SELECT_VENTAS + "WHERE v.id_cliente = ? OR (v.id_cliente IS NULL AND v.cliente = ?) ORDER BY v.id DESC",
                idCliente, nombre);
    }

    /** Ventas con saldo pendiente (cuentas por cobrar), las mas antiguas primero. */
    public List<Venta> ListarConSaldo() {
        return listar(SELECT_VENTAS + "WHERE v.saldo > 0 AND v." + VALIDAS + " ORDER BY v.fecha", new Object[0]);
    }

    private List<Venta> listar(String sql, Object... params) {
        List<Venta> lista = new ArrayList<>();
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leer(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("ListarVentas: " + e);
        }
        return lista;
    }

    public Venta BuscarVenta(int id) {
        List<Venta> l = listar(SELECT_VENTAS + "WHERE v.id = ?", id);
        return l.isEmpty() ? null : l.get(0);
    }

    /** Productos y servicios de una venta, con su descripcion. */
    public List<Detalle> ListarDetalle(int idVenta) {
        List<Detalle> lista = new ArrayList<>();
        String sql = "SELECT d.*, COALESCE(d.descripcion, p.nombre, s.nombre) AS nombre FROM detalle d "
                + "LEFT JOIN productos p ON p.codigo = d.cod_pro "
                + "LEFT JOIN servicios s ON s.codigo = d.cod_pro "
                + "WHERE d.id_venta = ? ORDER BY d.id";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Detalle d = new Detalle();
                    d.setId(rs.getInt("id"));
                    d.setCod_pro(rs.getString("cod_pro"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setPrecio(rs.getDouble("precio"));
                    d.setId_venta(rs.getInt("id_venta"));
                    d.setCosto(rs.getDouble("costo"));
                    d.setTipo(rs.getString("tipo"));
                    String nombre = rs.getString("nombre");
                    d.setDescripcion(nombre != null ? nombre : "Producto " + d.getCod_pro());
                    lista.add(d);
                }
            }
        } catch (SQLException e) {
            System.out.println("ListarDetalle: " + e);
        }
        return lista;
    }

    /** {cantidad de ventas, suma de totales} desde la fecha indicada (sin canceladas). */
    public double[] Resumen(Date desde) {
        String sql = "SELECT COUNT(*), COALESCE(SUM(total),0) FROM ventas WHERE fecha >= ? AND " + VALIDAS;
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, new Timestamp(desde.getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new double[]{rs.getInt(1), rs.getDouble(2)};
                }
            }
        } catch (SQLException e) {
            System.out.println("Resumen: " + e);
        }
        return new double[]{0, 0};
    }

    /** Total vendido por dia en los ultimos "dias" dias (incluye dias sin ventas, sin canceladas). */
    public Map<Date, Double> TotalesPorDia(int dias) {
        Map<Date, Double> mapa = new LinkedHashMap<>();
        Date hoy = inicioDelDia(new Date(), 0);
        for (int i = dias - 1; i >= 0; i--) {
            mapa.put(inicioDelDia(hoy, -i), 0.0);
        }
        String sql = "SELECT DATE(fecha) AS dia, SUM(total) FROM ventas WHERE fecha >= ? AND " + VALIDAS + " GROUP BY DATE(fecha)";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, new Timestamp(inicioDelDia(hoy, -(dias - 1)).getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date dia = inicioDelDia(new Date(rs.getDate(1).getTime()), 0);
                    if (mapa.containsKey(dia)) {
                        mapa.put(dia, rs.getDouble(2));
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("TotalesPorDia: " + e);
        }
        return mapa;
    }

    /** Medianoche del dia de "fecha" desplazado "dias" dias. */
    public static Date inicioDelDia(Date fecha, int dias) {
        Calendar c = Calendar.getInstance();
        c.setTime(fecha);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        c.add(Calendar.DAY_OF_MONTH, dias);
        return c.getTime();
    }

    /** Redondea a centavos. */
    public static double r2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private static String vacioANull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    private Venta leer(ResultSet rs) throws SQLException {
        Venta v = new Venta();
        v.setId(rs.getInt("id"));
        v.setIdCliente(rs.getInt("id_cliente"));
        v.setCliente(rs.getString("cliente"));
        v.setVendedor(rs.getString("vendedor"));
        v.setSubtotal(rs.getDouble("subtotal"));
        v.setDescuento(rs.getDouble("descuento"));
        v.setIva(rs.getDouble("iva"));
        v.setTotal(rs.getDouble("total"));
        v.setSaldo(rs.getDouble("saldo"));
        v.setEstado(rs.getString("estado"));
        Timestamp f = rs.getTimestamp("fecha");
        v.setFecha(f == null ? null : new Date(f.getTime()));
        v.setFormas(rs.getString("formas"));
        v.setCanceladaPor(rs.getString("cancelada_por"));
        Timestamp fc = rs.getTimestamp("fecha_cancelacion");
        v.setFechaCancelacion(fc == null ? null : new Date(fc.getTime()));
        v.setMotivoCancelacion(rs.getString("motivo_cancelacion"));
        return v;
    }
}

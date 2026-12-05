package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Cotizaciones, ordenes de servicio y entradas de mercancia.
 * (Tablas "cotizaciones", "ordenes", "entradas" y sus detalles.)
 */
public class DocumentosDAO {

    private final ConexionBD cn = new ConexionBD();

    // =================================================================== Cotizaciones

    /** Guarda la cotizacion con sus renglones y devuelve su numero. */
    public int GuardarCotizacion(Cotizacion c) throws SQLException {
        try (Connection con = cn.getConnection()) {
            con.setAutoCommit(false);
            try {
                int id;
                String sql = "INSERT INTO cotizaciones (id_cliente, cliente, vendedor, total, vigencia_dias) VALUES (?,?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    entero(ps, 1, c.getIdCliente());
                    ps.setString(2, c.getCliente());
                    ps.setString(3, c.getVendedor());
                    ps.setDouble(4, VentaDAO.r2(c.getTotal()));
                    ps.setInt(5, c.getVigenciaDias());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        id = rs.getInt(1);
                    }
                }
                String sqlDet = "INSERT INTO cotizacion_detalle (id_cotizacion, codigo, descripcion, cantidad, precio) VALUES (?,?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(sqlDet)) {
                    for (Detalle d : c.getDetalle()) {
                        ps.setInt(1, id);
                        ps.setString(2, d.getCod_pro());
                        ps.setString(3, d.getDescripcion());
                        ps.setInt(4, d.getCantidad());
                        ps.setDouble(5, d.getPrecio());
                        ps.executeUpdate();
                    }
                }
                con.commit();
                c.setId(id);
                return id;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public List<Cotizacion> ListarCotizaciones() {
        List<Cotizacion> lista = new ArrayList<>();
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT * FROM cotizaciones ORDER BY id DESC");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(leerCotizacion(rs));
            }
        } catch (SQLException e) {
            System.out.println("ListarCotizaciones: " + e);
        }
        return lista;
    }

    /** Cotizacion con sus renglones, o null si no existe. */
    public Cotizacion BuscarCotizacion(int id) {
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT * FROM cotizaciones WHERE id = ?")) {
            ps.setInt(1, id);
            Cotizacion c;
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                c = leerCotizacion(rs);
            }
            try (PreparedStatement pd = con.prepareStatement("SELECT * FROM cotizacion_detalle WHERE id_cotizacion = ? ORDER BY id")) {
                pd.setInt(1, id);
                try (ResultSet rs = pd.executeQuery()) {
                    while (rs.next()) {
                        Detalle d = new Detalle();
                        d.setCod_pro(rs.getString("codigo"));
                        d.setDescripcion(rs.getString("descripcion"));
                        d.setCantidad(rs.getInt("cantidad"));
                        d.setPrecio(rs.getDouble("precio"));
                        c.getDetalle().add(d);
                    }
                }
            }
            return c;
        } catch (SQLException e) {
            System.out.println("BuscarCotizacion: " + e);
            return null;
        }
    }

    public void MarcarCotizacionVendida(int idCotizacion, int idVenta) throws SQLException {
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement("UPDATE cotizaciones SET estado = ?, id_venta = ? WHERE id = ?")) {
            ps.setString(1, Cotizacion.VENDIDA);
            ps.setInt(2, idVenta);
            ps.setInt(3, idCotizacion);
            ps.executeUpdate();
        }
    }

    public void EliminarCotizacion(int id) throws SQLException {
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement("DELETE FROM cotizaciones WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private static Cotizacion leerCotizacion(ResultSet rs) throws SQLException {
        Cotizacion c = new Cotizacion();
        c.setId(rs.getInt("id"));
        c.setFecha(new Date(rs.getTimestamp("fecha").getTime()));
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setCliente(rs.getString("cliente"));
        c.setVendedor(rs.getString("vendedor"));
        c.setTotal(rs.getDouble("total"));
        c.setVigenciaDias(rs.getInt("vigencia_dias"));
        c.setEstado(rs.getString("estado"));
        c.setIdVenta(rs.getInt("id_venta"));
        return c;
    }

    // ======================================================================== Ordenes

    public int GuardarOrden(Orden o) throws SQLException {
        String sql = "INSERT INTO ordenes (id_cliente, cliente, telefono, direccion, codigo_servicio, servicio, precio, "
                + "fecha_programada, tecnico, notas, creada_por) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            llenarOrden(ps, o);
            ps.setString(11, o.getCreadaPor());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                o.setId(rs.getInt(1));
                return o.getId();
            }
        }
    }

    public void ModificarOrden(Orden o) throws SQLException {
        String sql = "UPDATE ordenes SET id_cliente=?, cliente=?, telefono=?, direccion=?, codigo_servicio=?, servicio=?, "
                + "precio=?, fecha_programada=?, tecnico=?, notas=? WHERE id=?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            llenarOrden(ps, o);
            ps.setInt(11, o.getId());
            ps.executeUpdate();
        }
    }

    private static void llenarOrden(PreparedStatement ps, Orden o) throws SQLException {
        entero(ps, 1, o.getIdCliente());
        ps.setString(2, o.getCliente());
        ps.setString(3, o.getTelefono());
        ps.setString(4, o.getDireccion());
        ps.setString(5, o.getCodigoServicio());
        ps.setString(6, o.getServicio());
        ps.setDouble(7, o.getPrecio());
        ps.setTimestamp(8, new Timestamp(o.getFechaProgramada().getTime()));
        ps.setString(9, o.getTecnico());
        ps.setString(10, o.getNotas());
    }

    public void CambiarEstadoOrden(int id, String estado, int idVenta) throws SQLException {
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement("UPDATE ordenes SET estado = ?, id_venta = ? WHERE id = ?")) {
            ps.setString(1, estado);
            entero(ps, 2, idVenta);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    /** Ordenes; si soloAbiertas, solo las pendientes y en camino. Ordenadas por fecha programada. */
    public List<Orden> ListarOrdenes(boolean soloAbiertas) {
        List<Orden> lista = new ArrayList<>();
        String sql = "SELECT * FROM ordenes"
                + (soloAbiertas ? " WHERE estado IN ('" + Orden.PENDIENTE + "','" + Orden.EN_CAMINO + "') ORDER BY fecha_programada"
                        : " ORDER BY fecha_programada DESC");
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Orden o = new Orden();
                o.setId(rs.getInt("id"));
                o.setCreada(new Date(rs.getTimestamp("creada").getTime()));
                o.setIdCliente(rs.getInt("id_cliente"));
                o.setCliente(rs.getString("cliente"));
                o.setTelefono(rs.getString("telefono"));
                o.setDireccion(rs.getString("direccion"));
                o.setCodigoServicio(rs.getString("codigo_servicio"));
                o.setServicio(rs.getString("servicio"));
                o.setPrecio(rs.getDouble("precio"));
                o.setFechaProgramada(new Date(rs.getTimestamp("fecha_programada").getTime()));
                o.setTecnico(rs.getString("tecnico"));
                o.setEstado(rs.getString("estado"));
                o.setNotas(rs.getString("notas"));
                o.setIdVenta(rs.getInt("id_venta"));
                o.setCreadaPor(rs.getString("creada_por"));
                lista.add(o);
            }
        } catch (SQLException e) {
            System.out.println("ListarOrdenes: " + e);
        }
        return lista;
    }

    // ===================================================================== Entradas

    /**
     * Registra una entrada de mercancia: suma la cantidad al stock de cada
     * producto y actualiza su costo con el de esta compra.
     * En cada Detalle: cod_pro, descripcion, cantidad y costo.
     */
    public int RegistrarEntrada(String proveedor, String nota, String usuario, List<Detalle> items) throws SQLException {
        double total = 0;
        for (Detalle d : items) {
            total += d.getCantidad() * d.getCosto();
        }
        try (Connection con = cn.getConnection()) {
            con.setAutoCommit(false);
            try {
                int id;
                String sql = "INSERT INTO entradas (proveedor, usuario, total, nota) VALUES (?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, proveedor);
                    ps.setString(2, usuario);
                    ps.setDouble(3, VentaDAO.r2(total));
                    ps.setString(4, nota);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        id = rs.getInt(1);
                    }
                }
                try (PreparedStatement det = con.prepareStatement(
                        "INSERT INTO entrada_detalle (id_entrada, codigo, descripcion, cantidad, costo) VALUES (?,?,?,?,?)");
                        PreparedStatement stock = con.prepareStatement(
                                "UPDATE productos SET stock = stock + ?, costo = ? WHERE codigo = ?")) {
                    for (Detalle d : items) {
                        det.setInt(1, id);
                        det.setString(2, d.getCod_pro());
                        det.setString(3, d.getDescripcion());
                        det.setInt(4, d.getCantidad());
                        det.setDouble(5, d.getCosto());
                        det.executeUpdate();
                        stock.setInt(1, d.getCantidad());
                        stock.setDouble(2, d.getCosto());
                        stock.setString(3, d.getCod_pro());
                        if (stock.executeUpdate() == 0) {
                            throw new SQLException("No existe el producto " + d.getCod_pro());
                        }
                    }
                }
                con.commit();
                return id;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Filas {id, fecha, proveedor, usuario, piezas, total, nota}, mas recientes primero. */
    public List<Object[]> ListarEntradas() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT e.id, e.fecha, e.proveedor, e.usuario, COALESCE(SUM(d.cantidad),0) AS piezas, e.total, e.nota "
                + "FROM entradas e LEFT JOIN entrada_detalle d ON d.id_entrada = e.id GROUP BY e.id ORDER BY e.id DESC LIMIT 500";
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Object[]{rs.getInt(1), new Date(rs.getTimestamp(2).getTime()), rs.getString(3),
                    rs.getString(4), rs.getInt(5), rs.getDouble(6), rs.getString(7)});
            }
        } catch (SQLException e) {
            System.out.println("ListarEntradas: " + e);
        }
        return lista;
    }

    private static void entero(PreparedStatement ps, int i, int valor) throws SQLException {
        if (valor > 0) {
            ps.setInt(i, valor);
        } else {
            ps.setNull(i, java.sql.Types.INTEGER);
        }
    }
}

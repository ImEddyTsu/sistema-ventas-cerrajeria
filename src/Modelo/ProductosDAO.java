package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;

/** Acceso a las tablas "productos" y "config". */
public class ProductosDAO {

    private final ConexionBD cn = new ConexionBD();

    public boolean RegistrarProductos(Productos pro) throws SQLException {
        String sql = "INSERT INTO productos (codigo, nombre, proveedor, stock, precio, costo, codigo_barras) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pro.getCodigo());
            ps.setString(2, pro.getNombre());
            ps.setString(3, pro.getProveedor());
            ps.setInt(4, pro.getStock());
            ps.setDouble(5, pro.getPrecio());
            ps.setDouble(6, pro.getCosto());
            ps.setString(7, barras(pro));
            return ps.executeUpdate() > 0;
        }
    }

    /** Llena el combo con los nombres de los proveedores (lo vacia antes). */
    public void ConsultarProveedor(JComboBox<String> proveedor) {
        proveedor.removeAllItems();
        String sql = "SELECT nombre FROM proovedor ORDER BY nombre";
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                proveedor.addItem(rs.getString("nombre"));
            }
        } catch (SQLException e) {
            System.out.println("ConsultarProveedor: " + e);
        }
    }

    public boolean EliminarProductos(int id) throws SQLException {
        String sql = "DELETE FROM productos WHERE id = ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean ModificarProductos(Productos pro) throws SQLException {
        String sql = "UPDATE productos SET codigo=?, nombre=?, proveedor=?, stock=?, precio=?, costo=?, codigo_barras=? WHERE id=?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pro.getCodigo());
            ps.setString(2, pro.getNombre());
            ps.setString(3, pro.getProveedor());
            ps.setInt(4, pro.getStock());
            ps.setDouble(5, pro.getPrecio());
            ps.setDouble(6, pro.getCosto());
            ps.setString(7, barras(pro));
            ps.setInt(8, pro.getId());
            return ps.executeUpdate() > 0;
        }
    }

    private static String barras(Productos p) {
        String b = p.getCodigoBarras();
        return b == null || b.trim().isEmpty() ? null : b.trim();
    }

    /**
     * Busca por codigo o por codigo de barras (lo que manda el lector).
     * Si no existe, el producto devuelto tiene nombre null.
     */
    public Productos BuscarPro(String cod) {
        Productos producto = new Productos();
        String sql = "SELECT * FROM productos WHERE codigo = ? OR codigo_barras = ? ORDER BY codigo = ? DESC LIMIT 1";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cod);
            ps.setString(2, cod);
            ps.setString(3, cod);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    producto = leer(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("BuscarPro: " + e);
        }
        return producto;
    }

    /** true si ya existe otro producto con ese codigo. */
    public boolean ExisteCodigo(String codigo, int excluirId) {
        String sql = "SELECT COUNT(*) FROM productos WHERE codigo = ? AND id <> ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("ExisteCodigo: " + e);
            return false;
        }
    }

    /** true si el codigo de barras ya lo usa otro producto (como codigo o como codigo de barras). */
    public boolean ExisteBarras(String barras, int excluirId) {
        String sql = "SELECT COUNT(*) FROM productos WHERE (codigo_barras = ? OR codigo = ?) AND id <> ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, barras);
            ps.setString(2, barras);
            ps.setInt(3, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("ExisteBarras: " + e);
            return false;
        }
    }

    /**
     * Productos y servicios para el buscador: filas {tipo, codigo, nombre,
     * precio, stock (null en servicios), costo}.
     */
    public List<Object[]> Catalogo(boolean conServicios) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT 'Producto' AS tipo, codigo, nombre, precio, stock, costo FROM productos"
                + (conServicios ? " UNION ALL SELECT 'Servicio', codigo, nombre, precio, NULL, 0 FROM servicios" : "")
                + " ORDER BY nombre";
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Object stock = rs.getObject("stock");
                lista.add(new Object[]{rs.getString("tipo"), rs.getString("codigo"), rs.getString("nombre"),
                    rs.getDouble("precio"), stock == null ? null : ((Number) stock).intValue(), rs.getDouble("costo")});
            }
        } catch (SQLException e) {
            System.out.println("Catalogo: " + e);
        }
        return lista;
    }

    public Config BuscarDatos() {
        Config conf = new Config();
        String sql = "SELECT * FROM config";
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                conf.setId(rs.getInt("id"));
                conf.setNombre(rs.getString("nombre"));
                conf.setRuc(rs.getString("ruc"));
                conf.setTelefono(rs.getString("telefono"));
                conf.setDireccion(rs.getString("direccion"));
                conf.setRazon(rs.getString("razon"));
                conf.setIvaPorcentaje(rs.getDouble("iva_porcentaje"));
                conf.setPreciosConIva(rs.getBoolean("precios_con_iva"));
                conf.setComisionDebito(rs.getDouble("comision_debito"));
                conf.setComisionCredito(rs.getDouble("comision_credito"));
                conf.setFormatoComprobante(rs.getString("formato_comprobante"));
            }
        } catch (SQLException e) {
            System.out.println("BuscarDatos: " + e);
        }
        return conf;
    }

    public boolean ModificarDatos(Config conf) throws SQLException {
        String sql = "UPDATE config SET ruc=?, nombre=?, telefono=?, direccion=?, razon=?, iva_porcentaje=?, "
                + "precios_con_iva=?, comision_debito=?, comision_credito=?, formato_comprobante=? WHERE id=?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, conf.getRuc());
            ps.setString(2, conf.getNombre());
            ps.setString(3, conf.getTelefono());
            ps.setString(4, conf.getDireccion());
            ps.setString(5, conf.getRazon());
            ps.setDouble(6, conf.getIvaPorcentaje());
            ps.setBoolean(7, conf.isPreciosConIva());
            ps.setDouble(8, conf.getComisionDebito());
            ps.setDouble(9, conf.getComisionCredito());
            ps.setString(10, conf.getFormatoComprobante());
            ps.setInt(11, conf.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Productos> ListarProductos() {
        return listar("SELECT * FROM productos ORDER BY nombre", -1);
    }

    /** Productos con existencia menor al minimo, de menor a mayor. */
    public List<Productos> ListarStockBajo(int minimo) {
        return listar("SELECT * FROM productos WHERE stock < ? ORDER BY stock, nombre", minimo);
    }

    private List<Productos> listar(String sql, int parametro) {
        List<Productos> lista = new ArrayList<>();
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (parametro >= 0) {
                ps.setInt(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leer(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("ListarProductos: " + e);
        }
        return lista;
    }

    private Productos leer(ResultSet rs) throws SQLException {
        Productos pro = new Productos();
        pro.setId(rs.getInt("id"));
        pro.setCodigo(rs.getString("codigo"));
        pro.setNombre(rs.getString("nombre"));
        pro.setProveedor(rs.getString("proveedor"));
        pro.setStock(rs.getInt("stock"));
        pro.setPrecio(rs.getDouble("precio"));
        pro.setCosto(rs.getDouble("costo"));
        pro.setCodigoBarras(rs.getString("codigo_barras"));
        return pro;
    }
}

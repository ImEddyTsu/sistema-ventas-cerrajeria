package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a la tabla "clientes".
 * Los metodos que modifican datos lanzan SQLException para que la vista
 * pueda mostrar el motivo del error.
 */
public class ClienteDAO {

    private final ConexionBD cn = new ConexionBD();

    public boolean RegistrarCliente(Cliente cl) throws SQLException {
        String sql = "INSERT INTO clientes (dni, nombre, telefono, direccion, razon) VALUES (?,?,?,?,?)";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cl.getDni());
            ps.setString(2, cl.getNombre());
            ps.setString(3, cl.getTelefono());
            ps.setString(4, cl.getDireccion());
            ps.setString(5, cl.getRazon());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Cliente> ListarCliente() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes ORDER BY nombre";
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(leer(rs));
            }
        } catch (SQLException e) {
            System.out.println("ListarCliente: " + e);
        }
        return lista;
    }

    public boolean EliminarCliente(int id) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id = ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean ModificarCliente(Cliente cl) throws SQLException {
        String sql = "UPDATE clientes SET dni=?, nombre=?, telefono=?, direccion=?, razon=? WHERE id=?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cl.getDni());
            ps.setString(2, cl.getNombre());
            ps.setString(3, cl.getTelefono());
            ps.setString(4, cl.getDireccion());
            ps.setString(5, cl.getRazon());
            ps.setInt(6, cl.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Busca por identificacion. Si no existe, el cliente devuelto tiene nombre null. */
    public Cliente BuscarCliente(String dni) {
        return buscarUno("SELECT * FROM clientes WHERE dni = ?", dni);
    }

    /** Busca por nombre (las ventas guardan el nombre del cliente). */
    public Cliente BuscarPorId(int id) {
        return buscarUno("SELECT * FROM clientes WHERE id = ?", String.valueOf(id));
    }

    public Cliente BuscarPorNombre(String nombre) {
        return buscarUno("SELECT * FROM clientes WHERE nombre = ? LIMIT 1", nombre);
    }

    /** Primer cliente que cumpla la consulta (o uno vacio si no hay). */
    private Cliente buscarUno(String sql, String valor) {
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, valor);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return leer(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Buscar cliente: " + e);
        }
        return new Cliente();
    }

    /** true si ya existe otro cliente con esa identificacion. */
    public boolean ExisteDni(String dni, int excluirId) {
        String sql = "SELECT COUNT(*) FROM clientes WHERE dni = ? AND id <> ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dni);
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("ExisteDni: " + e);
            return false;
        }
    }

    public int Contar() {
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM clientes");
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            System.out.println("Contar clientes: " + e);
            return 0;
        }
    }

    private Cliente leer(ResultSet rs) throws SQLException {
        Cliente cl = new Cliente();
        cl.setId(rs.getInt("id"));
        cl.setDni(rs.getString("dni"));
        cl.setNombre(rs.getString("nombre"));
        cl.setTelefono(rs.getString("telefono"));
        cl.setDireccion(rs.getString("direccion"));
        cl.setRazon(rs.getString("razon"));
        return cl;
    }
}

package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acceso a la tabla "proovedor". */
public class ProveedorDAO {

    private final ConexionBD cn = new ConexionBD();

    public boolean RegistrarProveedor(Proveedor pr) throws SQLException {
        String sql = "INSERT INTO proovedor (ruc, nombre, telefono, direccion, razon) VALUES (?,?,?,?,?)";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pr.getRuc());
            ps.setString(2, pr.getNombre());
            ps.setString(3, pr.getTelefono());
            ps.setString(4, pr.getDireccion());
            ps.setString(5, pr.getRazon());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Proveedor> ListarProveedor() {
        List<Proveedor> lista = new ArrayList<>();
        String sql = "SELECT * FROM proovedor ORDER BY nombre";
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Proveedor pr = new Proveedor();
                pr.setId(rs.getInt("id"));
                pr.setRuc(rs.getString("ruc"));
                pr.setNombre(rs.getString("nombre"));
                pr.setTelefono(rs.getString("telefono"));
                pr.setDireccion(rs.getString("direccion"));
                pr.setRazon(rs.getString("razon"));
                lista.add(pr);
            }
        } catch (SQLException e) {
            System.out.println("ListarProveedor: " + e);
        }
        return lista;
    }

    public boolean EliminarProveedor(int id) throws SQLException {
        String sql = "DELETE FROM proovedor WHERE id = ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean ModificarProveedor(Proveedor pr) throws SQLException {
        String sql = "UPDATE proovedor SET ruc=?, nombre=?, telefono=?, direccion=?, razon=? WHERE id=?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pr.getRuc());
            ps.setString(2, pr.getNombre());
            ps.setString(3, pr.getTelefono());
            ps.setString(4, pr.getDireccion());
            ps.setString(5, pr.getRazon());
            ps.setInt(6, pr.getId());
            return ps.executeUpdate() > 0;
        }
    }
}

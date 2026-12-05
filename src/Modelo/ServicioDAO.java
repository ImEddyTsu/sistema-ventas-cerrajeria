package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acceso a la tabla "servicios" (ver sql/servicios.sql). */
public class ServicioDAO {

    private final ConexionBD cn = new ConexionBD();

    public boolean RegistrarServicio(Servicio s) throws SQLException {
        String sql = "INSERT INTO servicios (codigo, nombre, precio) VALUES (?,?,?)";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getCodigo());
            ps.setString(2, s.getNombre());
            ps.setDouble(3, s.getPrecio());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean ModificarServicio(Servicio s) throws SQLException {
        String sql = "UPDATE servicios SET codigo=?, nombre=?, precio=? WHERE id=?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getCodigo());
            ps.setString(2, s.getNombre());
            ps.setDouble(3, s.getPrecio());
            ps.setInt(4, s.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean EliminarServicio(int id) throws SQLException {
        String sql = "DELETE FROM servicios WHERE id = ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Servicio> ListarServicios() {
        List<Servicio> lista = new ArrayList<>();
        String sql = "SELECT * FROM servicios ORDER BY nombre";
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(leer(rs));
            }
        } catch (SQLException e) {
            System.out.println("ListarServicios: " + e);
        }
        return lista;
    }

    /** Busca por codigo. Devuelve null si no existe. */
    public Servicio BuscarServicio(String codigo) {
        String sql = "SELECT * FROM servicios WHERE codigo = ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return leer(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("BuscarServicio: " + e);
        }
        return null;
    }

    /** true si ya existe otro servicio con ese codigo. */
    public boolean ExisteCodigo(String codigo, int excluirId) {
        String sql = "SELECT COUNT(*) FROM servicios WHERE codigo = ? AND id <> ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("ExisteCodigo servicio: " + e);
            return false;
        }
    }

    private Servicio leer(ResultSet rs) throws SQLException {
        return new Servicio(rs.getInt("id"), rs.getString("codigo"), rs.getString("nombre"), rs.getDouble("precio"));
    }
}

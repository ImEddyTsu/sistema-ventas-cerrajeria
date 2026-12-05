package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Administracion de la tabla "usuarios" (ver sql/usuarios.sql).
 * Las contrasenas siempre se guardan cifradas (ver Seguridad).
 */
public class UsuarioDAO {

    private final ConexionBD cn = new ConexionBD();

    /** Lista sin contrasenas. */
    public List<login> ListarUsuarios() {
        List<login> lista = new ArrayList<>();
        String sql = "SELECT *, GREATEST(COALESCE(TIMESTAMPDIFF(SECOND, NOW(), bloqueado_hasta), 0), 0) AS espera "
                + "FROM usuarios ORDER BY nombre";
        try (Connection con = cn.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                login u = new login();
                u.setId(rs.getInt("id"));
                u.setNombre(rs.getString("nombre"));
                u.setCorreo(rs.getString("correo"));
                u.setRol(LoginDAO.rol(rs));
                u.setEspera(rs.getInt("espera"));
                lista.add(u);
            }
        } catch (SQLException e) {
            System.out.println("ListarUsuarios: " + e);
        }
        return lista;
    }

    /** "u.getPass()" es la contrasena escrita por el usuario; aqui se cifra. */
    public boolean RegistrarUsuario(login u) throws SQLException {
        String sql = "INSERT INTO usuarios (nombre, correo, pass, rol) VALUES (?,?,?,?)";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getCorreo());
            ps.setString(3, Seguridad.hash(u.getPass()));
            ps.setString(4, u.getRol());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Si "u.getPass()" viene vacia se conserva la contrasena actual. Tambien
     * desbloquea al usuario si estaba bloqueado por intentos fallidos.
     */
    public boolean ModificarUsuario(login u) throws SQLException {
        boolean cambiaClave = u.getPass() != null && !u.getPass().isEmpty();
        String sql = "UPDATE usuarios SET nombre=?, correo=?, rol=?, intentos=0, bloqueado_hasta=NULL"
                + (cambiaClave ? ", pass=?" : "") + " WHERE id=?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, u.getNombre());
            ps.setString(i++, u.getCorreo());
            ps.setString(i++, u.getRol());
            if (cambiaClave) {
                ps.setString(i++, Seguridad.hash(u.getPass()));
            }
            ps.setInt(i, u.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cambia la contrasena de un usuario comprobando la actual.
     *
     * @return false si la contrasena actual no es correcta
     */
    public boolean CambiarClave(int id, String actual, String nueva) throws SQLException {
        try (Connection con = cn.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement("SELECT pass FROM usuarios WHERE id = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !Seguridad.verificar(actual, rs.getString(1))) {
                        return false;
                    }
                }
            }
            try (PreparedStatement ps = con.prepareStatement("UPDATE usuarios SET pass = ? WHERE id = ?")) {
                ps.setString(1, Seguridad.hash(nueva));
                ps.setInt(2, id);
                return ps.executeUpdate() > 0;
            }
        }
    }

    /** Nombres de todos los usuarios (para elegir tecnico o vendedor). */
    public List<String> Nombres() {
        List<String> lista = new ArrayList<>();
        for (login u : ListarUsuarios()) {
            lista.add(u.getNombre());
        }
        return lista;
    }

    public boolean EliminarUsuario(int id) throws SQLException {
        String sql = "DELETE FROM usuarios WHERE id = ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** true si ya existe otro usuario con ese nombre de usuario. */
    public boolean ExisteUsuario(String correo, int excluirId) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE correo = ? AND id <> ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("ExisteUsuario: " + e);
            return false;
        }
    }
}

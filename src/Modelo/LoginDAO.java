package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Inicio de sesion contra la tabla "usuarios". */
public class LoginDAO {

    private final ConexionBD cn = new ConexionBD();

    /** Intentos fallidos seguidos antes de bloquear al usuario. */
    public static final int MAX_INTENTOS = 5;
    /** Minutos que dura el bloqueo. */
    public static final int MINUTOS_BLOQUEO = 5;

    /**
     * Devuelve el usuario si el correo y la contrasena son correctos; si no,
     * un objeto vacio (correo null).
     *
     * Si la contrasena estaba guardada en texto plano, se reemplaza por su
     * hash la primera vez que el usuario inicia sesion.
     *
     * Despues de MAX_INTENTOS contrasenas incorrectas seguidas el usuario
     * queda bloqueado MINUTOS_BLOQUEO minutos: en ese caso el objeto devuelto
     * trae getEspera() > 0.
     */
    public login log(String correo, String pass) throws SQLException {
        login q = new login();
        String sql = "SELECT *, GREATEST(COALESCE(TIMESTAMPDIFF(SECOND, NOW(), bloqueado_hasta), 0), 0) AS espera "
                + "FROM usuarios WHERE correo = ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return q;
                }
                int id = rs.getInt("id");
                if (rs.getInt("espera") > 0) {
                    q.setEspera(rs.getInt("espera"));
                    return q;
                }
                if (Seguridad.verificar(pass, rs.getString("pass"))) {
                    q.setId(id);
                    q.setNombre(rs.getString("nombre"));
                    q.setCorreo(rs.getString("correo"));
                    q.setRol(rol(rs));
                    if (!Seguridad.esHash(rs.getString("pass"))) {
                        actualizarClave(con, id, pass);
                    }
                    ejecutar(con, "UPDATE usuarios SET intentos = 0, bloqueado_hasta = NULL WHERE id = ?", id);
                    Bitacora.registrar(q.getNombre(), "Inicio de sesión", "Usuario " + q.getCorreo());
                    return q;
                }
                int intentos = rs.getInt("intentos") + 1;
                if (intentos >= MAX_INTENTOS) {
                    ejecutar(con, "UPDATE usuarios SET intentos = 0, bloqueado_hasta = NOW() + INTERVAL "
                            + MINUTOS_BLOQUEO + " MINUTE WHERE id = ?", id);
                    q.setEspera(MINUTOS_BLOQUEO * 60);
                    Bitacora.registrar(rs.getString("nombre"), "Usuario bloqueado",
                            MAX_INTENTOS + " contraseñas incorrectas seguidas");
                } else {
                    ejecutar(con, "UPDATE usuarios SET intentos = " + intentos + " WHERE id = ?", id);
                    q.setIntentosRestantes(MAX_INTENTOS - intentos);
                }
            }
        }
        return q;
    }

    private static void ejecutar(Connection con, String sql, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Rol del usuario. Si la base aun no tiene la columna "rol" (no se ha
     * ejecutado sql/usuarios.sql) todos entran como administrador, como antes.
     */
    static String rol(ResultSet rs) throws SQLException {
        java.sql.ResultSetMetaData md = rs.getMetaData();
        for (int i = 1; i <= md.getColumnCount(); i++) {
            if ("rol".equalsIgnoreCase(md.getColumnLabel(i))) {
                String r = rs.getString(i);
                return login.ROL_ADMIN.equals(r) ? login.ROL_ADMIN : login.ROL_VENDEDOR;
            }
        }
        return login.ROL_ADMIN;
    }

    private void actualizarClave(Connection con, int id, String pass) {
        try (PreparedStatement ps = con.prepareStatement("UPDATE usuarios SET pass = ? WHERE id = ?")) {
            ps.setString(1, Seguridad.hash(pass));
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("No se pudo actualizar el hash de la contrasena: " + e);
        }
    }
}

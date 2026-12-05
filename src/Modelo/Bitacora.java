package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Bitacora: registra quien hizo que y cuando (tabla "bitacora").
 * Tambien guarda el usuario de la sesion actual.
 */
public final class Bitacora {

    private static final ConexionBD CN = new ConexionBD();
    private static login usuario;

    private Bitacora() {
    }

    /** Usuario que inicio sesion (se usa para la bitacora y como vendedor). */
    public static void iniciarSesion(login u) {
        usuario = u;
    }

    public static login usuario() {
        return usuario;
    }

    public static String nombreUsuario() {
        return usuario == null || usuario.getNombre() == null ? "Administrador" : usuario.getNombre();
    }

    /** Registra una accion del usuario actual. Nunca lanza errores. */
    public static void registrar(String accion, String detalle) {
        registrar(nombreUsuario(), accion, detalle);
    }

    public static void registrar(String quien, String accion, String detalle) {
        String sql = "INSERT INTO bitacora (usuario, accion, detalle) VALUES (?,?,?)";
        try (Connection con = CN.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, quien);
            ps.setString(2, accion);
            ps.setString(3, detalle == null ? null : (detalle.length() > 500 ? detalle.substring(0, 500) : detalle));
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Bitacora: " + e);
        }
    }

    /** Filas {fecha, usuario, accion, detalle} entre dos fechas (incluidas), mas recientes primero. */
    public static List<Object[]> listar(Date desde, Date hasta) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT fecha, usuario, accion, detalle FROM bitacora WHERE fecha >= ? AND fecha < ? ORDER BY id DESC LIMIT 2000";
        try (Connection con = CN.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, new Timestamp(VentaDAO.inicioDelDia(desde, 0).getTime()));
            ps.setTimestamp(2, new Timestamp(VentaDAO.inicioDelDia(hasta, 1).getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Object[]{new Date(rs.getTimestamp(1).getTime()), rs.getString(2), rs.getString(3), rs.getString(4)});
                }
            }
        } catch (SQLException e) {
            System.out.println("Bitacora.listar: " + e);
        }
        return lista;
    }
}

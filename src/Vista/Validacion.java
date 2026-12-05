package Vista;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.text.JTextComponent;

/**
 * Validaciones de formularios y mensajes para el usuario.
 * Centraliza los mensajes para que todas las pantallas se comporten igual.
 */
public final class Validacion {

    private Validacion() {
    }

    /**
     * Revisa que los campos no esten vacios. Recibe pares (campo, nombre):
     *   requeridos(this, txtNombre, "Nombre", txtTelefono, "Teléfono")
     * Si alguno esta vacio muestra un mensaje, pone el foco en el y devuelve false.
     */
    public static boolean requeridos(Component padre, Object... pares) {
        for (int i = 0; i + 1 < pares.length; i += 2) {
            JTextComponent campo = (JTextComponent) pares[i];
            if (campo.getText().trim().isEmpty()) {
                error(padre, "El campo \"" + pares[i + 1] + "\" es obligatorio.");
                campo.requestFocusInWindow();
                return false;
            }
        }
        return true;
    }

    /** Lee un entero >= minimo. Devuelve null (y avisa) si no es valido. */
    public static Integer entero(Component padre, JTextComponent campo, String nombre, int minimo) {
        try {
            int v = Integer.parseInt(campo.getText().trim());
            if (v >= minimo) {
                return v;
            }
            error(padre, "\"" + nombre + "\" debe ser un número mayor o igual a " + minimo + ".");
        } catch (NumberFormatException e) {
            error(padre, "\"" + nombre + "\" debe ser un número entero.");
        }
        campo.requestFocusInWindow();
        campo.selectAll();
        return null;
    }

    /** Lee un decimal > minimo. Devuelve null (y avisa) si no es valido. */
    public static Double decimal(Component padre, JTextComponent campo, String nombre, double minimo) {
        try {
            double v = Double.parseDouble(campo.getText().trim().replace(",", ""));
            if (v > minimo) {
                return v;
            }
            error(padre, "\"" + nombre + "\" debe ser mayor a " + minimo + ".");
        } catch (NumberFormatException e) {
            error(padre, "\"" + nombre + "\" debe ser un número (por ejemplo 150.50).");
        }
        campo.requestFocusInWindow();
        campo.selectAll();
        return null;
    }

    public static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Revisa los datos", JOptionPane.WARNING_MESSAGE);
    }

    public static void exito(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Listo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component padre, String mensaje) {
        return JOptionPane.showConfirmDialog(padre, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Muestra un error de base de datos con una explicacion entendible. */
    public static void errorBD(Component padre, String accion, SQLException e) {
        JOptionPane.showMessageDialog(padre, "No se pudo " + accion + ".\n\n" + mensajeSQL(e),
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static String mensajeSQL(SQLException e) {
        String m = e.getMessage() == null ? "" : e.getMessage();
        if (m.startsWith("Data too long for column")) {
            String col = m.replaceAll(".*column '([^']+)'.*", "$1");
            return "El texto del campo \"" + col + "\" es demasiado largo.";
        }
        if (m.startsWith("Duplicate entry")) {
            return "Ya existe un registro con ese valor.";
        }
        if (m.contains("foreign key constraint fails")) {
            return "Tiene registros relacionados (por ejemplo, ventas), por eso no se puede eliminar.";
        }
        if (m.contains("Communications link failure") || m.contains("Access denied")) {
            return "No hay conexión con la base de datos. Revisa que MySQL esté encendido\n"
                    + "y los datos de config.properties.";
        }
        return m;
    }
}

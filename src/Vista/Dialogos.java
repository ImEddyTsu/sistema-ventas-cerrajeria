package Vista;

import Modelo.Bitacora;
import Modelo.Cliente;
import Modelo.Formato;
import Modelo.Pago;
import Modelo.UsuarioDAO;
import Modelo.Venta;
import Modelo.VentaDAO;
import Modelo.login;
import Reportes.ComprobantePDF;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.KeyStroke;

/** Dialogos pequenos: cambiar contrasena, historial de un cliente y pagos de una venta. */
final class Dialogos {

    private static final SimpleDateFormat FECHA_HORA = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    private Dialogos() {
    }

    /** Cambio de contrasena del usuario que inicio sesion. */
    static void cambiarClave(Component padre, login usuario) {
        if (usuario == null) {
            Validacion.error(padre, "Inicia sesión para cambiar tu contraseña.");
            return;
        }
        JDialog d = Ui.dialogo(padre, "Cambiar mi contraseña");
        JPasswordField actual = new JPasswordField();
        JPasswordField nueva = new JPasswordField();
        JPasswordField confirmar = new JPasswordField();
        for (JPasswordField f : new JPasswordField[]{actual, nueva, confirmar}) {
            Tema.aplicar(f);
        }
        JButton guardar = Ui.boton("Cambiar contraseña", null, Tema.PRIMARIO_V);
        JButton cancelar = Ui.boton("Cancelar", null, Tema.SECUNDARIO_V);
        cancelar.addActionListener(e -> d.dispose());
        guardar.addActionListener(e -> {
            String a = new String(actual.getPassword());
            String n = new String(nueva.getPassword());
            if (a.isEmpty()) {
                Validacion.error(d, "Escribe tu contraseña actual.");
                actual.requestFocusInWindow();
                return;
            }
            if (n.length() < 6) {
                Validacion.error(d, "La contraseña nueva debe tener al menos 6 caracteres.");
                nueva.requestFocusInWindow();
                return;
            }
            if (!n.equals(new String(confirmar.getPassword()))) {
                Validacion.error(d, "Las contraseñas nuevas no coinciden.");
                confirmar.requestFocusInWindow();
                return;
            }
            try {
                if (!new UsuarioDAO().CambiarClave(usuario.getId(), a, n)) {
                    Validacion.error(d, "La contraseña actual no es correcta.");
                    actual.requestFocusInWindow();
                    return;
                }
                Bitacora.registrar("Cambio de contraseña", "Cambió su propia contraseña");
                d.dispose();
                Validacion.exito(padre, "Tu contraseña se cambió correctamente.");
            } catch (SQLException ex) {
                Validacion.errorBD(d, "cambiar la contraseña", ex);
            }
        });
        d.getRootPane().setDefaultButton(guardar);
        JPanel tarjeta = Ui.tarjeta(18, 20);
        tarjeta.setLayout(new BorderLayout());
        tarjeta.add(Ui.columna(12,
                Ui.titulo("Hola, " + usuario.getNombre()),
                Ui.ayuda("Usa al menos 6 caracteres. No la compartas con nadie."),
                Ui.campo("Contraseña actual", actual, 300),
                Ui.campo("Contraseña nueva", nueva, 300),
                Ui.campo("Confirmar contraseña nueva", confirmar, 300)), BorderLayout.CENTER);
        d.add(tarjeta, BorderLayout.CENTER);
        d.add(Ui.filaDerecha(8, cancelar, guardar), BorderLayout.SOUTH);
        Ui.mostrar(d, padre);
    }

    /** Compras de un cliente, con total comprado y saldo pendiente. */
    static void historialCliente(Component padre, Cliente c) {
        List<Venta> ventas = new VentaDAO().ListarPorCliente(c.getId(), c.getNombre());
        JDialog d = Ui.dialogo(padre, "Historial de " + c.getNombre());
        JTable t = Ui.tabla(new String[]{"N.º", "FECHA", "PAGO", "ESTADO", "TOTAL", "SALDO"}, 4, 5);
        t.setDefaultRenderer(Object.class, Ui.rendererEstado(3, 4, 5));
        double comprado = 0;
        double saldo = 0;
        for (Venta v : ventas) {
            Ui.modelo(t).addRow(new Object[]{v.getId(), v.getFecha() == null ? "" : FECHA_HORA.format(v.getFecha()),
                Formato.texto(v.getFormas()), v.getEstado(), v.getTotal(), v.getSaldo()});
            if (!v.esCancelada()) {
                comprado += v.getTotal();
                saldo += v.getSaldo();
            }
        }
        Ui.anchos(t, 60, 130, 200, 90, 100, 100);
        JLabel vCompras = new JLabel(String.valueOf(ventas.size()));
        JLabel vTotal = new JLabel(Formato.dinero(comprado));
        JLabel vSaldo = new JLabel(Formato.dinero(saldo));
        JPanel kpis = Ui.rejilla(3, 12,
                Ui.indicador("Compras", vCompras, new JLabel("ventas registradas"), Tema.PRIMARIO),
                Ui.indicador("Total comprado", vTotal, new JLabel("sin canceladas"), Tema.EXITO),
                Ui.indicador("Saldo pendiente", vSaldo, new JLabel("por cobrar"), saldo > 0 ? Tema.PELIGRO : Tema.TEXTO_SUAVE));
        JButton pdf = Ui.boton("Ver comprobante", "/Img/Pdf.png", Tema.PRIMARIO_V);
        JButton cerrar = Ui.boton("Cerrar", null, Tema.SECUNDARIO_V);
        Runnable abrir = () -> {
            int f = t.getSelectedRow();
            if (f < 0) {
                Validacion.error(d, "Selecciona una venta.");
                return;
            }
            try {
                ComprobantePDF.abrir((Integer) t.getValueAt(f, 0));
            } catch (IOException ex) {
                Validacion.error(d, "No se pudo abrir el comprobante:\n" + ex.getMessage());
            }
        };
        pdf.addActionListener(e -> abrir.run());
        cerrar.addActionListener(e -> d.dispose());
        t.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    abrir.run();
                }
            }
        });
        javax.swing.JScrollPane sp = Ui.scroll(t);
        sp.setPreferredSize(new Dimension(700, 320));
        JPanel centro = Ui.panel(0, 12);
        centro.add(kpis, BorderLayout.NORTH);
        centro.add(sp, BorderLayout.CENTER);
        d.add(centro, BorderLayout.CENTER);
        d.add(Ui.filaDerecha(8, cerrar, pdf), BorderLayout.SOUTH);
        cerrarConEsc(d);
        Ui.mostrar(d, padre);
    }

    /** Pagos y abonos registrados de una venta. */
    static void pagosDeVenta(Component padre, Venta v) {
        List<Pago> pagos = new VentaDAO().ListarPagos(v.getId());
        JDialog d = Ui.dialogo(padre, "Pagos de la venta N.º " + v.getId());
        JTable t = Ui.tabla(new String[]{"FECHA", "TIPO", "FORMA DE PAGO", "RECIBIÓ", "IMPORTE"}, 4);
        for (Pago p : pagos) {
            Ui.modelo(t).addRow(new Object[]{FECHA_HORA.format(p.getFecha()), p.isAbono() ? "Abono" : "Pago inicial",
                p.descripcion(), Formato.texto(p.getUsuario()), p.getMonto()});
        }
        Ui.anchos(t, 130, 90, 240, 120, 100);
        JLabel resumen = new JLabel("Total " + Formato.dinero(v.getTotal()) + "   ·   Pagado " + Formato.dinero(v.getPagado())
                + "   ·   Saldo " + Formato.dinero(v.getSaldo()));
        resumen.setFont(Tema.fuenteSemi(14));
        resumen.setForeground(Tema.TEXTO);
        JButton cerrar = Ui.boton("Cerrar", null, Tema.SECUNDARIO_V);
        cerrar.addActionListener(e -> d.dispose());
        javax.swing.JScrollPane sp = Ui.scroll(t);
        sp.setPreferredSize(new Dimension(700, 260));
        d.add(Ui.columna(4, Ui.titulo(v.getCliente()), resumen), BorderLayout.NORTH);
        d.add(sp, BorderLayout.CENTER);
        d.add(Ui.filaDerecha(0, cerrar), BorderLayout.SOUTH);
        cerrarConEsc(d);
        Ui.mostrar(d, padre);
    }

    private static void cerrarConEsc(JDialog d) {
        d.getRootPane().registerKeyboardAction(e -> d.dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }
}

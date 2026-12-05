package Vista;

import Modelo.Bitacora;
import Modelo.Formato;
import Modelo.Pago;
import Modelo.ProductosDAO;
import Modelo.Venta;
import Modelo.VentaDAO;
import Reportes.ComprobantePDF;
import java.awt.BorderLayout;
import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;

/**
 * Cobranza: ventas a credito con saldo pendiente y registro de abonos.
 */
public class PanelCobranza extends JPanel {

    private final VentaDAO dao = new VentaDAO();
    private List<Venta> ventas = new ArrayList<>();
    private final JLabel vTotal = new JLabel("—");
    private final JLabel dTotal = new JLabel(" ");
    private final JLabel vVentas = new JLabel("—");
    private final JLabel dVentas = new JLabel(" ");
    private final JLabel vClientes = new JLabel("—");
    private final JLabel dClientes = new JLabel(" ");
    private final JTable tabla = Ui.tabla(new String[]{"N.º", "FECHA", "CLIENTE", "TOTAL", "PAGADO", "SALDO", "DÍAS"}, 3, 4, 5);

    public PanelCobranza() {
        super(new BorderLayout(0, 14));
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JButton pagos = Ui.boton("Ver pagos", null, Tema.SECUNDARIO_V);
        JButton pdf = Ui.boton("Ver comprobante", "/Img/Pdf.png", Tema.SECUNDARIO_V);
        JButton abonar = Ui.boton("Registrar abono", "/Img/Dinero.png", Tema.EXITO_V);
        pagos.addActionListener(e -> {
            Venta v = seleccionada();
            if (v != null) {
                Dialogos.pagosDeVenta(this, v);
            }
        });
        pdf.addActionListener(e -> {
            Venta v = seleccionada();
            if (v != null) {
                try {
                    ComprobantePDF.abrir(v.getId());
                } catch (IOException ex) {
                    Validacion.error(this, "No se pudo crear el comprobante:\n" + ex.getMessage());
                }
            }
        });
        abonar.addActionListener(e -> abonar());
        Ui.anchos(tabla, 50, 130, 260, 110, 110, 110, 60);
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    abonar();
                }
            }
        });

        JPanel kpis = Ui.rejilla(3, 14,
                Ui.indicador("Total por cobrar", vTotal, dTotal, Tema.PELIGRO),
                Ui.indicador("Ventas con saldo", vVentas, dVentas, Tema.ACENTO),
                Ui.indicador("Clientes que deben", vClientes, dClientes, Tema.PRIMARIO));

        JPanel barra = Ui.panel(12, 0);
        barra.add(Ui.ayuda("Ventas a crédito pendientes, de la más antigua a la más reciente. Doble clic para registrar un abono."),
                BorderLayout.WEST);
        barra.add(Ui.filaDerecha(0, Tema.buscador(tabla, "Buscar cliente...")), BorderLayout.EAST);

        JPanel norte = Ui.panel(0, 14);
        norte.add(kpis, BorderLayout.NORTH);
        norte.add(barra, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);
        add(Ui.scroll(tabla), BorderLayout.CENTER);
        add(Ui.filaDerecha(8, pagos, pdf, abonar), BorderLayout.SOUTH);
    }

    public void refrescar() {
        ventas = dao.ListarConSaldo();
        javax.swing.table.DefaultTableModel m = Ui.modelo(tabla);
        m.setRowCount(0);
        SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        double total = 0;
        Set<String> clientes = new HashSet<>();
        long ahora = System.currentTimeMillis();
        long masVieja = 0;
        for (Venta v : ventas) {
            long dias = TimeUnit.MILLISECONDS.toDays(ahora - v.getFecha().getTime());
            masVieja = Math.max(masVieja, dias);
            m.addRow(new Object[]{v.getId(), f.format(v.getFecha()), v.getCliente(), v.getTotal(), v.getPagado(),
                v.getSaldo(), dias});
            total += v.getSaldo();
            clientes.add(v.getIdCliente() > 0 ? "#" + v.getIdCliente() : v.getCliente());
        }
        vTotal.setText(Formato.dinero(total));
        dTotal.setText(ventas.isEmpty() ? "nadie debe nada" : "saldo pendiente");
        vVentas.setText(String.valueOf(ventas.size()));
        dVentas.setText(ventas.isEmpty() ? " " : "la más antigua tiene " + masVieja + (masVieja == 1 ? " día" : " días"));
        vClientes.setText(String.valueOf(clientes.size()));
        dClientes.setText(clientes.size() == 1 ? "cliente" : "clientes");
    }

    private Venta seleccionada() {
        int f = tabla.getSelectedRow();
        if (f < 0) {
            Validacion.error(this, "Selecciona una venta de la tabla.");
            return null;
        }
        int id = (Integer) tabla.getValueAt(f, 0);
        for (Venta v : ventas) {
            if (v.getId() == id) {
                return v;
            }
        }
        return null;
    }

    private void abonar() {
        Venta v = seleccionada();
        if (v == null) {
            return;
        }
        List<Pago> pagos = DialogoCobro.abonar(this, v.getSaldo(), new ProductosDAO().BuscarDatos());
        if (pagos == null || pagos.isEmpty()) {
            return;
        }
        double saldo = v.getSaldo();
        double recibido = 0;
        double cambio = 0;
        try {
            for (Pago p : pagos) {
                saldo = dao.RegistrarAbono(v.getId(), p);
                recibido += p.getMonto();
                cambio += p.getCambio();
            }
        } catch (SQLException e) {
            refrescar();
            Validacion.errorBD(this, "registrar el abono", e);
            return;
        }
        Bitacora.registrar("Abono", "Venta N.º " + v.getId() + " de " + v.getCliente() + ": " + Formato.dinero(recibido)
                + ", saldo " + Formato.dinero(saldo));
        refrescar();
        Validacion.exito(this, "Abono de " + Formato.dinero(recibido) + " registrado a la venta N.º " + v.getId() + "."
                + (cambio > 0.004 ? "\nCambio: " + Formato.dinero(cambio) : "")
                + (saldo > 0.004 ? "\nSaldo pendiente: " + Formato.dinero(saldo) : "\nLa venta quedó liquidada."));
    }
}

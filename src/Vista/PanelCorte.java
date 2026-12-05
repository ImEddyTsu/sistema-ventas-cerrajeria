package Vista;

import Modelo.Bitacora;
import Modelo.Formato;
import Modelo.ReporteDAO;
import Reportes.ComprobantePDF;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.IOException;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;

/**
 * Corte de caja: lo cobrado en el dia por forma de pago, el efectivo que
 * debe haber en caja, comisiones de terminal, credito otorgado y abonos.
 */
public class PanelCorte extends JPanel {

    private static final String TODOS = "Todos los vendedores";

    private final ReporteDAO dao = new ReporteDAO();
    private final com.toedter.calendar.JDateChooser dia = Ui.fecha();
    private final JComboBox<String> vendedor = new JComboBox<>();
    private final JLabel vCobrado = new JLabel("—");
    private final JLabel dCobrado = new JLabel(" ");
    private final JLabel vEfectivo = new JLabel("—");
    private final JLabel dEfectivo = new JLabel(" ");
    private final JLabel vTarjetas = new JLabel("—");
    private final JLabel dTarjetas = new JLabel(" ");
    private final JLabel vCredito = new JLabel("—");
    private final JLabel dCredito = new JLabel(" ");
    private final JTable tabla = Ui.tabla(new String[]{"FORMA DE PAGO", "MOVIMIENTOS", "COBRADO", "COMISIÓN", "NETO"}, 2, 3, 4);
    private final JLabel resumen = new JLabel(" ");
    private ReporteDAO.Corte ultimo;

    public PanelCorte() {
        super(new BorderLayout(0, 14));
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        dia.setDate(new Date());
        Tema.aplicar(vendedor);
        vendedor.setPreferredSize(new Dimension(220, 36));

        JButton generar = Ui.boton("Generar corte", null, Tema.SECUNDARIO_V);
        JButton hoy = Ui.boton("Hoy", null, Tema.ENLACE_V);
        JButton pdf = Ui.boton("Imprimir corte (PDF)", "/Img/Pdf.png", Tema.PRIMARIO_V);
        generar.addActionListener(e -> refrescar());
        hoy.addActionListener(e -> {
            dia.setDate(new Date());
            refrescar();
        });
        pdf.addActionListener(e -> exportar());
        dia.addPropertyChangeListener("date", e -> refrescar());
        vendedor.addActionListener(e -> {
            if (vendedor.isShowing()) {
                refrescar();
            }
        });

        JPanel barra = Ui.panel(12, 0);
        barra.add(Ui.fila(8, Ui.etiqueta("Día"), dia, hoy, Ui.etiqueta("  Vendedor"), vendedor, generar), BorderLayout.CENTER);
        barra.add(Ui.filaDerecha(0, pdf), BorderLayout.EAST);

        JPanel kpis = Ui.rejilla(4, 14,
                Ui.indicador("Total cobrado", vCobrado, dCobrado, Tema.PRIMARIO),
                Ui.indicador("Efectivo en caja", vEfectivo, dEfectivo, Tema.EXITO),
                Ui.indicador("Tarjetas (neto)", vTarjetas, dTarjetas, Tema.ACENTO),
                Ui.indicador("Vendido a crédito", vCredito, dCredito, Tema.PELIGRO));

        JPanel norte = Ui.panel(0, 14);
        norte.add(barra, BorderLayout.NORTH);
        norte.add(kpis, BorderLayout.CENTER);

        Ui.anchos(tabla, 260, 110, 130, 110, 130);
        JPanel tarjeta = Ui.tarjeta(16, 18);
        tarjeta.setLayout(new BorderLayout(0, 10));
        tarjeta.add(Ui.titulo("Cobrado por forma de pago"), BorderLayout.NORTH);
        javax.swing.JScrollPane sp = Ui.scroll(tabla);
        sp.setBorder(BorderFactory.createEmptyBorder());
        tarjeta.add(sp, BorderLayout.CENTER);
        resumen.setFont(Tema.fuente(13));
        resumen.setForeground(Tema.TEXTO_2);
        tarjeta.add(resumen, BorderLayout.SOUTH);

        add(norte, BorderLayout.NORTH);
        add(tarjeta, BorderLayout.CENTER);
    }

    private String vendedorElegido() {
        Object v = vendedor.getSelectedItem();
        return v == null || TODOS.equals(v) ? null : v.toString();
    }

    /** Recarga la lista de vendedores y el corte del dia elegido. */
    public void refrescar() {
        Object antes = vendedor.getSelectedItem();
        java.awt.event.ActionListener[] ls = vendedor.getActionListeners();
        for (java.awt.event.ActionListener l : ls) {
            vendedor.removeActionListener(l);
        }
        vendedor.removeAllItems();
        vendedor.addItem(TODOS);
        for (String v : dao.Vendedores()) {
            vendedor.addItem(v);
        }
        vendedor.setSelectedItem(antes == null ? TODOS : antes);
        for (java.awt.event.ActionListener l : ls) {
            vendedor.addActionListener(l);
        }

        Date d = dia.getDate() == null ? new Date() : dia.getDate();
        ReporteDAO.Corte c = dao.CorteDeCaja(d, vendedorElegido());
        ultimo = c;
        vCobrado.setText(Formato.dinero(c.cobrado));
        dCobrado.setText(c.ventas + (c.ventas == 1 ? " venta" : " ventas") + (c.abonos > 0 ? " + abonos" : ""));
        vEfectivo.setText(Formato.dinero(c.efectivo));
        dEfectivo.setText("debe estar en el cajón");
        double tarjetas = 0;
        double comision = 0;
        javax.swing.table.DefaultTableModel m = Ui.modelo(tabla);
        m.setRowCount(0);
        for (Object[] f : c.porForma) {
            m.addRow(f);
            if (f[0].toString().startsWith("Tarjeta")) {
                tarjetas += (Double) f[4];
                comision += (Double) f[3];
            }
        }
        if (c.porForma.isEmpty()) {
            m.addRow(new Object[]{"Sin cobros en este día", "", null, null, null});
        }
        vTarjetas.setText(Formato.dinero(tarjetas));
        dTarjetas.setText(comision > 0 ? "comisión " + Formato.dinero(comision) : "llega al banco");
        vCredito.setText(Formato.dinero(c.credito));
        dCredito.setText("queda por cobrar");
        resumen.setText("Vendido: " + Formato.dinero(c.vendido) + "   ·   Descuentos: " + Formato.dinero(c.descuentos)
                + "   ·   Abonos recibidos: " + Formato.dinero(c.abonos)
                + "   ·   Canceladas: " + c.canceladas + " (" + Formato.dinero(c.montoCancelado) + ")");
    }

    private void exportar() {
        if (ultimo == null) {
            refrescar();
        }
        Date d = dia.getDate() == null ? new Date() : dia.getDate();
        try {
            java.io.File f = ComprobantePDF.corte(d, vendedorElegido(), ultimo);
            Bitacora.registrar("Corte de caja", new java.text.SimpleDateFormat("dd/MM/yyyy").format(d)
                    + (vendedorElegido() == null ? "" : " · " + vendedorElegido()) + " · efectivo " + Formato.dinero(ultimo.efectivo));
            ComprobantePDF.abrirArchivo(f);
        } catch (IOException ex) {
            Validacion.error(this, "No se pudo crear el PDF del corte:\n" + ex.getMessage());
        }
    }
}

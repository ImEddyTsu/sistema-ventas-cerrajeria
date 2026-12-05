package Vista;

import Modelo.Bitacora;
import Modelo.Cliente;
import Modelo.ClienteDAO;
import Modelo.Cotizacion;
import Modelo.DocumentosDAO;
import Reportes.ComprobantePDF;
import java.awt.BorderLayout;
import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;

/**
 * Cotizaciones guardadas. Se crean desde Nueva venta con el boton "Cotizar";
 * aqui se consultan, se imprimen y se convierten en venta.
 */
public class PanelCotizaciones extends JPanel {

    private final Navegador nav;
    private final DocumentosDAO docs = new DocumentosDAO();
    private List<Cotizacion> lista = new ArrayList<>();
    private final JTable tabla = Ui.tabla(new String[]{"N.º", "FECHA", "CLIENTE", "VENDEDOR", "TOTAL", "VENCE", "ESTADO"}, 4);

    public PanelCotizaciones(Navegador nav) {
        super(new BorderLayout(0, 12));
        this.nav = nav;
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JButton pdf = Ui.boton("Ver PDF", "/Img/Pdf.png", Tema.SECUNDARIO_V);
        JButton convertir = Ui.boton("Convertir en venta", "/Img/Dinero.png", Tema.EXITO_V);
        JButton eliminar = Ui.boton("Eliminar", null, Tema.PELIGRO_V);
        pdf.addActionListener(e -> verPdf());
        convertir.addActionListener(e -> convertir());
        eliminar.addActionListener(e -> eliminar());
        tabla.setDefaultRenderer(Object.class, Ui.rendererEstado(6, 4));
        Ui.anchos(tabla, 50, 130, 240, 150, 110, 100, 90);
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    verPdf();
                }
            }
        });

        JPanel barra = Ui.panel(12, 0);
        barra.add(Ui.ayuda("Para crear una cotización agrega los productos en Nueva venta y presiona \"Cotizar\". "
                + "Doble clic para ver el PDF."), BorderLayout.WEST);
        barra.add(Ui.filaDerecha(0, Tema.buscador(tabla, "Buscar cliente o vendedor...")), BorderLayout.EAST);
        add(barra, BorderLayout.NORTH);
        add(Ui.scroll(tabla), BorderLayout.CENTER);
        JPanel pie = Ui.panel(12, 0);
        pie.add(Ui.fila(0, eliminar), BorderLayout.WEST);
        pie.add(Ui.filaDerecha(8, pdf, convertir), BorderLayout.EAST);
        add(pie, BorderLayout.SOUTH);
    }

    public void refrescar() {
        lista = docs.ListarCotizaciones();
        javax.swing.table.DefaultTableModel m = Ui.modelo(tabla);
        m.setRowCount(0);
        SimpleDateFormat fh = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy");
        for (Cotizacion c : lista) {
            m.addRow(new Object[]{c.getId(), fh.format(c.getFecha()), c.getCliente(), c.getVendedor(), c.getTotal(),
                f.format(c.getVence()), c.getEstadoVisible()});
        }
    }

    private Cotizacion seleccionada() {
        int f = tabla.getSelectedRow();
        if (f < 0) {
            Validacion.error(this, "Selecciona una cotización de la tabla.");
            return null;
        }
        int id = (Integer) tabla.getValueAt(f, 0);
        for (Cotizacion c : lista) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    private void verPdf() {
        Cotizacion c = seleccionada();
        if (c == null) {
            return;
        }
        try {
            ComprobantePDF.abrirArchivo(ComprobantePDF.cotizacion(c.getId()));
        } catch (IOException e) {
            Validacion.error(this, "No se pudo crear el PDF de la cotización:\n" + e.getMessage());
        }
    }

    private void convertir() {
        Cotizacion sel = seleccionada();
        if (sel == null) {
            return;
        }
        if (Cotizacion.VENDIDA.equals(sel.getEstado())) {
            Validacion.error(this, "Esa cotización ya se convirtió en la venta N.º " + sel.getIdVenta() + ".");
            return;
        }
        if (sel.estaVencida() && !Validacion.confirmar(this, "La cotización ya venció; los precios pueden haber cambiado.\n"
                + "Se cargará con los precios cotizados. ¿Continuar?")) {
            return;
        }
        Cotizacion c = docs.BuscarCotizacion(sel.getId());
        if (c == null || c.getDetalle().isEmpty()) {
            Validacion.error(this, "No se encontraron los renglones de la cotización.");
            return;
        }
        Cliente cl = c.getIdCliente() > 0 ? new ClienteDAO().BuscarPorId(c.getIdCliente()) : null;
        nav.cargarEnVenta(cl == null ? null : cl.getDni(), c.getCliente(), c.getDetalle(), Navegador.COTIZACION, c.getId());
    }

    private void eliminar() {
        Cotizacion c = seleccionada();
        if (c == null || !Validacion.confirmar(this, "¿Eliminar la cotización N.º " + c.getId() + "?")) {
            return;
        }
        try {
            docs.EliminarCotizacion(c.getId());
            Bitacora.registrar("Cotización eliminada", "Cotización N.º " + c.getId() + " de " + c.getCliente());
            refrescar();
        } catch (SQLException e) {
            Validacion.errorBD(this, "eliminar la cotización", e);
        }
    }
}

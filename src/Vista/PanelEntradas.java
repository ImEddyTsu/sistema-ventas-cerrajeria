package Vista;

import Modelo.Bitacora;
import Modelo.Detalle;
import Modelo.DocumentosDAO;
import Modelo.Formato;
import Modelo.Productos;
import Modelo.ProductosDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 * Entradas de mercancia: registrar lo que llega de un proveedor. Suma al
 * stock y actualiza el costo de cada producto.
 */
public class PanelEntradas extends JPanel {

    private final ProductosDAO prodao = new ProductosDAO();
    private final DocumentosDAO docs = new DocumentosDAO();

    private final JComboBox<String> proveedor = new JComboBox<>();
    private final JTextField nota = Ui.texto();
    private final JTextField codigo = Ui.texto();
    private final JTextField descripcion = Ui.texto();
    private final JTextField cantidad = Ui.numero();
    private final JTextField costo = Ui.numero();
    private final JTable items = Ui.tabla(new String[]{"CÓDIGO", "DESCRIPCIÓN", "CANTIDAD", "COSTO UNIT.", "IMPORTE"}, 3, 4);
    private final JTable historial = Ui.tabla(new String[]{"N.º", "FECHA", "PROVEEDOR", "REGISTRÓ", "PIEZAS", "TOTAL", "NOTA"}, 5);
    private final JLabel total = new JLabel(Formato.dinero(0));
    private final List<Detalle> renglones = new ArrayList<>();
    private Productos actual;

    public PanelEntradas() {
        super(new GridBagLayout());
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        Tema.aplicar(proveedor);
        descripcion.setEditable(false);
        codigo.setToolTipText("Código, código de barras o escribe parte del nombre y presiona Enter");

        JButton buscar = Ui.boton("Buscar", "/Img/lupa.png", Tema.SECUNDARIO_V);
        JButton agregar = Ui.boton("Agregar", null, Tema.PRIMARIO_V);
        buscar.addActionListener(e -> buscar(codigo.getText().trim()));
        agregar.addActionListener(e -> agregar());
        codigo.addActionListener(e -> elegirCodigo());
        cantidad.addActionListener(e -> costo.requestFocusInWindow());
        costo.addActionListener(e -> agregar());

        // ---- Tarjeta de captura
        JPanel captura = Ui.tarjeta(16, 18);
        captura.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.SOUTHWEST;
        g.insets = new Insets(0, 0, 12, 12);
        g.gridy = 0;
        g.gridx = 0;
        g.gridwidth = 2;
        captura.add(Ui.campo("Proveedor", proveedor, 260), g);
        g.gridx = 2;
        g.gridwidth = 4;
        g.weightx = 1;
        captura.add(Ui.campo("Nota (factura, remisión...)", nota, 0), g);
        g.gridy = 1;
        g.gridwidth = 1;
        g.weightx = 0;
        g.insets = new Insets(0, 0, 0, 12);
        g.gridx = 0;
        captura.add(Ui.campo("Código", codigo, 130), g);
        g.gridx = 1;
        captura.add(buscar, g);
        g.gridx = 2;
        g.weightx = 1;
        captura.add(Ui.campo("Producto", descripcion, 0), g);
        g.weightx = 0;
        g.gridx = 3;
        captura.add(Ui.campo("Cantidad", cantidad, 90), g);
        g.gridx = 4;
        captura.add(Ui.campo("Costo unitario", costo, 110), g);
        g.gridx = 5;
        g.insets = new Insets(0, 0, 0, 0);
        captura.add(agregar, g);

        // ---- Renglones de la entrada
        JButton quitar = Ui.boton("Quitar", null, Tema.PELIGRO_V);
        JButton registrar = Ui.boton("Registrar entrada", "/Img/Guardar_1.png", Tema.EXITO_V);
        quitar.addActionListener(e -> {
            int f = items.getSelectedRow();
            if (f >= 0) {
                renglones.remove(items.convertRowIndexToModel(f));
                pintar();
            }
        });
        registrar.addActionListener(e -> registrar());
        total.setFont(Tema.fuenteNegrita(20));
        total.setForeground(Tema.TEXTO);
        Ui.anchos(items, 110, 380, 90, 110, 110);
        JPanel tItems = Ui.tarjeta(14, 16);
        tItems.setLayout(new BorderLayout(0, 10));
        tItems.add(Ui.titulo("Productos que llegaron"), BorderLayout.NORTH);
        javax.swing.JScrollPane spi = Ui.scroll(items);
        spi.setBorder(BorderFactory.createEmptyBorder());
        tItems.add(spi, BorderLayout.CENTER);
        JPanel pie = Ui.panel(12, 0);
        pie.add(Ui.fila(0, quitar), BorderLayout.WEST);
        pie.add(Ui.filaDerecha(14, Ui.etiqueta("TOTAL DE LA COMPRA"), total, registrar), BorderLayout.EAST);
        tItems.add(pie, BorderLayout.SOUTH);

        // ---- Historial
        Ui.anchos(historial, 50, 120, 220, 120, 70, 100, 200);
        JPanel tHist = Ui.tarjeta(14, 16);
        tHist.setLayout(new BorderLayout(0, 10));
        tHist.add(Ui.titulo("Entradas registradas"), BorderLayout.NORTH);
        javax.swing.JScrollPane sph = Ui.scroll(historial);
        sph.setBorder(BorderFactory.createEmptyBorder());
        tHist.add(sph, BorderLayout.CENTER);

        GridBagConstraints p = new GridBagConstraints();
        p.gridx = 0;
        p.fill = GridBagConstraints.BOTH;
        p.weightx = 1;
        p.gridy = 0;
        p.insets = new Insets(0, 0, 14, 0);
        add(captura, p);
        p.gridy = 1;
        p.weighty = 1;
        tItems.setPreferredSize(new Dimension(10, 200));
        add(tItems, p);
        p.gridy = 2;
        p.weighty = 0.8;
        p.insets = new Insets(0, 0, 0, 0);
        tHist.setPreferredSize(new Dimension(10, 170));
        add(tHist, p);
    }

    /** Recarga proveedores e historial. */
    public void refrescar() {
        Object antes = proveedor.getSelectedItem();
        prodao.ConsultarProveedor(proveedor);
        if (antes != null) {
            proveedor.setSelectedItem(antes);
        }
        javax.swing.table.DefaultTableModel m = Ui.modelo(historial);
        m.setRowCount(0);
        SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        for (Object[] e : docs.ListarEntradas()) {
            m.addRow(new Object[]{e[0], f.format(e[1]), e[2], e[3], e[4], e[5], Formato.texto(e[6])});
        }
        codigo.requestFocusInWindow();
    }

    private void elegirCodigo() {
        String c = codigo.getText().trim();
        if (c.isEmpty()) {
            buscar("");
            return;
        }
        Productos p = prodao.BuscarPro(c);
        if (p.getNombre() == null) {
            buscar(c);
        } else {
            seleccionar(p);
        }
    }

    private void buscar(String texto) {
        Object[] f = DialogoBuscar.elegir(this, texto, false);
        if (f != null) {
            seleccionar(prodao.BuscarPro((String) f[1]));
        }
    }

    private void seleccionar(Productos p) {
        actual = p;
        codigo.setText(p.getCodigo());
        descripcion.setText(p.getNombre() + "  (stock actual: " + p.getStock() + ")");
        cantidad.setText("1");
        costo.setText(p.getCosto() > 0 ? String.format(java.util.Locale.US, "%.2f", p.getCosto()) : "");
        cantidad.requestFocusInWindow();
        cantidad.selectAll();
    }

    private void agregar() {
        if (actual == null || actual.getNombre() == null) {
            Validacion.error(this, "Primero elige un producto (escribe el código y presiona Enter, o usa Buscar).");
            codigo.requestFocusInWindow();
            return;
        }
        Double c = Ui.leer(cantidad);
        if (c == null || c < 1 || c != Math.floor(c)) {
            Validacion.error(this, "La cantidad debe ser un número entero mayor que 0.");
            cantidad.requestFocusInWindow();
            return;
        }
        Double u = Ui.leer(costo);
        if (u == null || u < 0) {
            Validacion.error(this, "Escribe el costo unitario (lo que te cobró el proveedor por pieza).");
            costo.requestFocusInWindow();
            return;
        }
        Detalle d = null;
        for (Detalle r : renglones) {
            if (r.getCod_pro().equals(actual.getCodigo())) {
                d = r;
            }
        }
        if (d == null) {
            d = new Detalle();
            d.setCod_pro(actual.getCodigo());
            d.setDescripcion(actual.getNombre());
            renglones.add(d);
        }
        d.setCantidad(d.getCantidad() + c.intValue());
        d.setCosto(u);
        actual = null;
        codigo.setText("");
        descripcion.setText("");
        cantidad.setText("");
        costo.setText("");
        pintar();
        codigo.requestFocusInWindow();
    }

    private void pintar() {
        javax.swing.table.DefaultTableModel m = Ui.modelo(items);
        m.setRowCount(0);
        double t = 0;
        for (Detalle d : renglones) {
            double imp = d.getCantidad() * d.getCosto();
            t += imp;
            m.addRow(new Object[]{d.getCod_pro(), d.getDescripcion(), d.getCantidad(), d.getCosto(), imp});
        }
        total.setText(Formato.dinero(t));
    }

    private void registrar() {
        if (renglones.isEmpty()) {
            Validacion.error(this, "Agrega al menos un producto a la entrada.");
            return;
        }
        if (proveedor.getSelectedItem() == null) {
            Validacion.error(this, "Selecciona el proveedor (si no existe, regístralo en Proveedores).");
            return;
        }
        int piezas = 0;
        for (Detalle d : renglones) {
            piezas += d.getCantidad();
        }
        if (!Validacion.confirmar(this, "¿Registrar la entrada de " + piezas + " piezas de " + proveedor.getSelectedItem()
                + " por " + total.getText() + "?\nSe sumarán al stock y se actualizará el costo de cada producto.")) {
            return;
        }
        try {
            int id = docs.RegistrarEntrada(proveedor.getSelectedItem().toString(), nota.getText().trim(),
                    Bitacora.nombreUsuario(), renglones);
            Bitacora.registrar("Entrada de mercancía", "Entrada N.º " + id + " de " + proveedor.getSelectedItem()
                    + ": " + piezas + " piezas, " + total.getText());
            renglones.clear();
            nota.setText("");
            pintar();
            refrescar();
            Validacion.exito(this, "Entrada N.º " + id + " registrada. El stock ya se actualizó.");
        } catch (SQLException e) {
            Validacion.errorBD(this, "registrar la entrada (no se guardó nada)", e);
        }
    }
}

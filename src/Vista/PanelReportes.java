package Vista;

import Modelo.Bitacora;
import Modelo.Formato;
import Modelo.ReporteDAO;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Reportes (solo administradores): productos y servicios mas vendidos,
 * ventas por vendedor, ventas y ganancia por mes, y la bitacora.
 */
public class PanelReportes extends JPanel {

    private static final String[] NOMBRES = {"Más vendidos", "Por vendedor", "Por mes", "Bitácora"};
    private static final String[] MESES = {"Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto",
        "Septiembre", "Octubre", "Noviembre", "Diciembre"};

    private final ReporteDAO dao = new ReporteDAO();
    private final JButton[] pestanas = new JButton[NOMBRES.length];
    private int actual;

    private final com.toedter.calendar.JDateChooser desde = Ui.fecha();
    private final com.toedter.calendar.JDateChooser hasta = Ui.fecha();
    private final JSpinner anio = new JSpinner(new SpinnerNumberModel(Calendar.getInstance().get(Calendar.YEAR), 2000, 2100, 1));
    private final CardLayout filtros = new CardLayout();
    private final JPanel panelFiltros = new JPanel(filtros);
    private final JTextField buscar = Ui.texto();
    private final JTable tabla = Ui.tabla(new String[]{""});
    private final JLabel resumen = new JLabel(" ");
    private final JLabel nota = Ui.ayuda(" ");

    public PanelReportes() {
        super(new BorderLayout(0, 14));
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        Calendar c = Calendar.getInstance();
        hasta.setDate(c.getTime());
        c.set(Calendar.DAY_OF_MONTH, 1);
        desde.setDate(c.getTime());
        anio.setEditor(new JSpinner.NumberEditor(anio, "#"));
        anio.setPreferredSize(new Dimension(90, 36));
        Tema.aplicar(anio);

        JPanel segmentos = Ui.fila(6);
        for (int i = 0; i < NOMBRES.length; i++) {
            final int n = i;
            pestanas[i] = Ui.boton(NOMBRES[i], null, Tema.SECUNDARIO_V);
            pestanas[i].addActionListener(e -> elegir(n));
            segmentos.add(pestanas[i]);
        }

        JButton consultar = Ui.boton("Consultar", null, Tema.SECUNDARIO_V);
        JButton consultar2 = Ui.boton("Consultar", null, Tema.SECUNDARIO_V);
        JButton mesActual = Ui.boton("Este mes", null, Tema.ENLACE_V);
        consultar.addActionListener(e -> cargar());
        consultar2.addActionListener(e -> cargar());
        mesActual.addActionListener(e -> {
            Calendar k = Calendar.getInstance();
            hasta.setDate(k.getTime());
            k.set(Calendar.DAY_OF_MONTH, 1);
            desde.setDate(k.getTime());
            cargar();
        });
        panelFiltros.setOpaque(false);
        panelFiltros.add(Ui.fila(8, Ui.etiqueta("Desde"), desde, Ui.etiqueta("Hasta"), hasta, consultar, mesActual), "fechas");
        panelFiltros.add(Ui.fila(8, Ui.etiqueta("Año"), anio, consultar2), "anio");

        buscar.setPreferredSize(new Dimension(220, 36));
        buscar.setToolTipText("Filtrar las filas de la tabla");
        buscar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrar();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrar();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
            }
        });

        JPanel barra = Ui.panel(12, 10);
        barra.add(segmentos, BorderLayout.NORTH);
        barra.add(panelFiltros, BorderLayout.CENTER);
        barra.add(Ui.filaDerecha(8, Ui.etiqueta("Buscar"), buscar), BorderLayout.EAST);

        JPanel tarjeta = Ui.tarjeta(14, 16);
        tarjeta.setLayout(new BorderLayout(0, 10));
        javax.swing.JScrollPane sp = Ui.scroll(tabla);
        sp.setBorder(BorderFactory.createEmptyBorder());
        tarjeta.add(sp, BorderLayout.CENTER);
        resumen.setFont(Tema.fuenteSemi(14));
        resumen.setForeground(Tema.TEXTO);
        JPanel pie = Ui.panel(0, 2);
        pie.add(resumen, BorderLayout.NORTH);
        pie.add(nota, BorderLayout.SOUTH);
        tarjeta.add(pie, BorderLayout.SOUTH);

        add(barra, BorderLayout.NORTH);
        add(tarjeta, BorderLayout.CENTER);
        elegir(0);
    }

    public void refrescar() {
        cargar();
    }

    private void elegir(int n) {
        actual = n;
        for (int i = 0; i < pestanas.length; i++) {
            Tema.variante(pestanas[i], i == n ? Tema.PRIMARIO_V : Tema.SECUNDARIO_V);
            pestanas[i].repaint();
        }
        filtros.show(panelFiltros, n == 2 ? "anio" : "fechas");
        cargar();
    }

    private void modelo(String[] columnas, int[] anchos, int... dinero) {
        DefaultTableModel m = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int c) {
                // Para que al ordenar los numeros se ordenen como numeros
                for (int i = 0; i < getRowCount(); i++) {
                    Object v = getValueAt(i, c);
                    if (v != null) {
                        return v instanceof Number ? Number.class : Object.class;
                    }
                }
                return Object.class;
            }
        };
        tabla.setModel(m);
        tabla.setRowSorter(new TableRowSorter<>(m));
        Tema.CeldaRenderer r = new Tema.CeldaRenderer(dinero);
        tabla.setDefaultRenderer(Object.class, r);
        tabla.setDefaultRenderer(Number.class, r);
        Ui.anchos(tabla, anchos);
    }

    @SuppressWarnings("unchecked")
    private void filtrar() {
        String s = buscar.getText().trim();
        TableRowSorter<DefaultTableModel> o = (TableRowSorter<DefaultTableModel>) tabla.getRowSorter();
        if (o != null) {
            o.setRowFilter(s.isEmpty() ? null : RowFilter.regexFilter("(?iu)" + java.util.regex.Pattern.quote(s)));
        }
    }

    private void cargar() {
        Date d = desde.getDate() == null ? new Date() : desde.getDate();
        Date h = hasta.getDate() == null ? new Date() : hasta.getDate();
        SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy");
        String periodo = f.format(d) + " al " + f.format(h);
        switch (actual) {
            case 0: {
                modelo(new String[]{"TIPO", "CÓDIGO", "DESCRIPCIÓN", "CANTIDAD", "IMPORTE", "GANANCIA"},
                        new int[]{80, 100, 360, 90, 120, 120}, 4, 5);
                double imp = 0;
                double gan = 0;
                List<Object[]> filas = dao.MasVendidos(d, h);
                for (Object[] r : filas) {
                    r[3] = ((Number) r[3]).intValue();
                    Ui.modelo(tabla).addRow(r);
                    imp += ((Number) r[4]).doubleValue();
                    gan += ((Number) r[5]).doubleValue();
                }
                resumen.setText(filas.size() + " productos y servicios vendidos del " + periodo + "   ·   Importe "
                        + Formato.dinero(imp) + "   ·   Ganancia " + Formato.dinero(gan));
                nota.setText("Importes antes de descuentos. Ganancia = precio de venta − costo del producto "
                        + "(los productos sin costo registrado cuentan todo como ganancia).");
                break;
            }
            case 1: {
                modelo(new String[]{"VENDEDOR", "VENTAS", "TOTAL VENDIDO", "DESCUENTOS", "VENTA PROMEDIO"},
                        new int[]{260, 90, 140, 120, 140}, 2, 3, 4);
                double tot = 0;
                int n = 0;
                for (Object[] r : dao.PorVendedor(d, h)) {
                    Ui.modelo(tabla).addRow(r);
                    tot += ((Number) r[2]).doubleValue();
                    n += ((Number) r[1]).intValue();
                }
                resumen.setText(n + " ventas del " + periodo + "   ·   Total " + Formato.dinero(tot));
                nota.setText("No incluye ventas canceladas.");
                break;
            }
            case 2: {
                modelo(new String[]{"MES", "VENTAS", "VENDIDO", "COSTO DE PRODUCTOS", "GANANCIA"},
                        new int[]{160, 90, 140, 160, 140}, 2, 3, 4);
                int a = (Integer) anio.getValue();
                double vend = 0;
                double gan = 0;
                for (Object[] r : dao.PorMes(a)) {
                    Ui.modelo(tabla).addRow(new Object[]{MESES[(Integer) r[0] - 1], r[1], r[2], r[3], r[4]});
                    vend += (Double) r[2];
                    gan += (Double) r[4];
                }
                resumen.setText("Año " + a + "   ·   Vendido " + Formato.dinero(vend) + "   ·   Ganancia " + Formato.dinero(gan));
                nota.setText("Ganancia = total vendido (con descuentos) − costo de los productos vendidos. Los servicios no tienen costo.");
                break;
            }
            default: {
                modelo(new String[]{"FECHA", "USUARIO", "ACCIÓN", "DETALLE"}, new int[]{130, 140, 170, 480});
                SimpleDateFormat fh = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                List<Object[]> filas = Bitacora.listar(d, h);
                for (Object[] r : filas) {
                    Ui.modelo(tabla).addRow(new Object[]{fh.format((Date) r[0]), r[1], r[2], Formato.texto(r[3])});
                }
                resumen.setText(filas.size() + " movimientos del " + periodo);
                nota.setText("Registro de inicios de sesión, cambios en catálogos, ventas, cancelaciones, abonos, entradas y configuración.");
            }
        }
        filtrar();
    }
}

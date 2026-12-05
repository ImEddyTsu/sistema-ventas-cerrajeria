package Vista;

import Modelo.ClienteDAO;
import Modelo.ConexionBD;
import Modelo.Productos;
import Modelo.ProductosDAO;
import Modelo.VentaDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;

/**
 * Pantalla de inicio: indicadores del dia, grafica de ventas y productos con
 * stock bajo. Llamar a refrescar() para recargar los datos.
 */
public class PanelInicio extends JPanel {

    private static final int DIAS_GRAFICA = 14;

    private final VentaDAO ventas = new VentaDAO();
    private final ProductosDAO productos = new ProductosDAO();
    private final ClienteDAO clientes = new ClienteDAO();

    private final JLabel valHoy = valor();
    private final JLabel detHoy = detalle();
    private final JLabel valMes = valor();
    private final JLabel detMes = detalle();
    private final JLabel valStock = valor();
    private final JLabel detStock = detalle();
    private final JLabel valClientes = valor();
    private final JLabel detClientes = detalle();

    private final DefaultCategoryDataset datos = new DefaultCategoryDataset();
    private NumberAxis ejeY;
    private final DefaultTableModel modeloStock = new DefaultTableModel(new String[]{"Producto", "Stock"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    public PanelInicio() {
        super(new GridBagLayout());
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel indicadores = new JPanel(new GridLayout(1, 4, 16, 0));
        indicadores.setOpaque(false);
        indicadores.add(indicador("Ventas de hoy", valHoy, detHoy, Tema.EXITO));
        indicadores.add(indicador("Ventas del mes", valMes, detMes, Tema.PRIMARIO));
        indicadores.add(indicador("Stock bajo", valStock, detStock, Tema.PELIGRO));
        indicadores.add(indicador("Clientes", valClientes, detClientes, Tema.ACENTO));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 16, 0);
        add(indicadores, g);

        g.gridy = 1;
        g.gridwidth = 1;
        g.weightx = 2;
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(0, 0, 0, 16);
        add(tarjetaGrafica(), g);

        g.gridx = 1;
        g.weightx = 1;
        g.insets = new Insets(0, 0, 0, 0);
        add(tarjetaStock(), g);
    }

    /** Vuelve a consultar la base de datos. */
    public void refrescar() {
        Date hoy = VentaDAO.inicioDelDia(new Date(), 0);
        Calendar c = Calendar.getInstance();
        c.setTime(hoy);
        c.set(Calendar.DAY_OF_MONTH, 1);

        double[] rHoy = ventas.Resumen(hoy);
        double[] rMes = ventas.Resumen(c.getTime());
        valHoy.setText(Modelo.Formato.dinero(rHoy[1]));
        detHoy.setText(plural((int) rHoy[0], "venta", "ventas"));
        valMes.setText(Modelo.Formato.dinero(rMes[1]));
        detMes.setText(plural((int) rMes[0], "venta", "ventas") + " en "
                + new SimpleDateFormat("MMMM", new Locale("es", "MX")).format(hoy));

        int minimo = ConexionBD.stockMinimo();
        List<Productos> bajos = productos.ListarStockBajo(minimo);
        valStock.setText(String.valueOf(bajos.size()));
        detStock.setText("con menos de " + minimo + " piezas");
        modeloStock.setRowCount(0);
        for (Productos p : bajos) {
            modeloStock.addRow(new Object[]{p.getNombre(), p.getStock()});
        }

        int nClientes = clientes.Contar();
        valClientes.setText(String.valueOf(nClientes));
        detClientes.setText("registrados");

        datos.clear();
        SimpleDateFormat f = new SimpleDateFormat("dd/MM");
        double maximo = 0;
        for (Map.Entry<Date, Double> e : ventas.TotalesPorDia(DIAS_GRAFICA).entrySet()) {
            datos.addValue(e.getValue(), "Ventas", f.format(e.getKey()));
            maximo = Math.max(maximo, e.getValue());
        }
        // Sin ventas en el periodo: eje de 0 a 1000 para que no salgan valores negativos
        if (maximo <= 0) {
            ejeY.setRange(0, 1000);
        } else {
            ejeY.setAutoRange(true);
        }
    }

    // ------------------------------------------------------------------ UI

    private JPanel indicador(String titulo, JLabel valor, JLabel detalle, Color color) {
        JPanel t = Tema.tarjeta();
        t.setLayout(new BorderLayout());
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(1, 1, 1, 1),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        JPanel barra = new JPanel();
        barra.setBackground(color);
        barra.setPreferredSize(new Dimension(4, 10));
        JLabel lt = new JLabel(titulo.toUpperCase());
        lt.setFont(Tema.fuenteSemi(11));
        lt.setForeground(Tema.TEXTO_2);
        JPanel textos = new JPanel(new GridLayout(3, 1, 0, 2));
        textos.setOpaque(false);
        textos.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        textos.add(lt);
        textos.add(valor);
        textos.add(detalle);
        t.add(barra, BorderLayout.WEST);
        t.add(textos, BorderLayout.CENTER);
        return t;
    }

    private JPanel tarjetaGrafica() {
        JFreeChart chart = ChartFactory.createBarChart(null, null, null, datos,
                PlotOrientation.VERTICAL, false, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        chart.setBorderVisible(false);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(Tema.BORDE);
        plot.setDomainGridlinesVisible(false);
        BarRenderer r = (BarRenderer) plot.getRenderer();
        r.setBarPainter(new StandardBarPainter());
        r.setShadowVisible(false);
        r.setSeriesPaint(0, Tema.PRIMARIO);
        r.setMaximumBarWidth(0.07);
        CategoryAxis x = plot.getDomainAxis();
        x.setTickLabelFont(Tema.fuente(10));
        x.setMaximumCategoryLabelWidthRatio(2f);
        x.setCategoryMargin(0.3);
        x.setTickLabelPaint(Tema.TEXTO_2);
        x.setAxisLineVisible(false);
        x.setTickMarksVisible(false);
        NumberAxis y = (NumberAxis) plot.getRangeAxis();
        ejeY = y;
        y.setAutoRangeIncludesZero(true);
        y.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
        y.setTickLabelFont(Tema.fuente(11));
        y.setTickLabelPaint(Tema.TEXTO_2);
        y.setAxisLineVisible(false);
        y.setTickMarksVisible(false);
        y.setNumberFormatOverride(new java.text.DecimalFormat("$#,##0"));

        ChartPanel cp = new ChartPanel(chart);
        cp.setPopupMenu(null);
        cp.setOpaque(false);
        cp.setBackground(Color.WHITE);
        cp.setMinimumDrawWidth(200);
        cp.setMinimumDrawHeight(150);
        cp.setPreferredSize(new Dimension(400, 300));
        return tarjetaConTitulo("Ventas de los últimos " + DIAS_GRAFICA + " días", cp);
    }

    private JPanel tarjetaStock() {
        JTable tabla = new JTable(modeloStock);
        Tema.tabla(tabla);
        tabla.getColumnModel().getColumn(1).setMaxWidth(70);
        tabla.setDefaultRenderer(Object.class, new Tema.CeldaRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int fila, int col) {
                super.getTableCellRendererComponent(t, v, s, f, fila, col);
                if (col == 1) {
                    setForeground(Tema.PELIGRO);
                    setFont(Tema.fuenteSemi(13));
                }
                return this;
            }
        });
        JScrollPane sp = new JScrollPane(tabla);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        return tarjetaConTitulo("Productos por reabastecer", sp);
    }

    private JPanel tarjetaConTitulo(String titulo, java.awt.Component contenido) {
        JPanel t = Tema.tarjeta();
        t.setLayout(new BorderLayout(0, 10));
        t.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel l = new JLabel(titulo);
        l.setFont(Tema.fuenteNegrita(15));
        l.setForeground(Tema.TEXTO);
        t.add(l, BorderLayout.NORTH);
        t.add(contenido, BorderLayout.CENTER);
        return t;
    }

    private static JLabel valor() {
        JLabel l = new JLabel("—");
        l.setFont(Tema.fuenteNegrita(24));
        l.setForeground(Tema.TEXTO);
        return l;
    }

    private static JLabel detalle() {
        JLabel l = new JLabel(" ");
        l.setFont(Tema.fuente(12));
        l.setForeground(Tema.TEXTO_SUAVE);
        return l;
    }

    private static String plural(int n, String uno, String varios) {
        return n + " " + (n == 1 ? uno : varios);
    }
}

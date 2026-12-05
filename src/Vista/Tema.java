package Vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalButtonUI;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

/**
 * Tema visual de la aplicacion (colores, tipografia y componentes).
 *
 * Se aplica en tiempo de ejecucion, despues de initComponents(), para no
 * tocar el codigo generado por el editor visual de NetBeans.
 *
 * Uso:
 *   Tema.instalar();            // una vez, antes de crear la primera ventana
 *   Tema.aplicar(this);         // en el constructor de cada JFrame
 *   Tema.variante(boton, Tema.PRIMARIO_V);  // cambiar el estilo de un boton
 */
public final class Tema {

    // ---------------------------------------------------------------- Paleta
    public static final Color PRIMARIO        = new Color(0x2563EB);
    public static final Color PRIMARIO_HOVER  = new Color(0x1D4ED8);
    public static final Color PRIMARIO_SUAVE  = new Color(0xDBEAFE);
    public static final Color ACENTO          = new Color(0xF59E0B);
    public static final Color EXITO           = new Color(0x16A34A);
    public static final Color EXITO_HOVER     = new Color(0x15803D);
    public static final Color PELIGRO         = new Color(0xDC2626);
    public static final Color PELIGRO_HOVER   = new Color(0xB91C1C);
    public static final Color PELIGRO_SUAVE   = new Color(0xFEE2E2);

    public static final Color SIDEBAR         = new Color(0x0F172A);
    public static final Color SIDEBAR_HOVER   = new Color(0x1A2438);
    public static final Color SIDEBAR_ACTIVO  = new Color(0x1E293B);
    public static final Color SIDEBAR_TEXTO   = new Color(0xCBD5E1);

    public static final Color FONDO           = new Color(0xF1F5F9);
    public static final Color SUPERFICIE      = Color.WHITE;
    public static final Color SUPERFICIE_ALT  = new Color(0xF8FAFC);
    public static final Color BORDE           = new Color(0xE2E8F0);
    public static final Color BORDE_CAMPO     = new Color(0xCBD5E1);
    public static final Color TEXTO           = new Color(0x0F172A);
    public static final Color TEXTO_2         = new Color(0x475569);
    public static final Color TEXTO_SUAVE     = new Color(0x94A3B8);

    // ------------------------------------------------------- Variantes boton
    public static final String VARIANTE    = "tema.variante";
    public static final String ACTIVO      = "tema.activo";
    public static final String SECUNDARIO_V = "secundario";
    public static final String PRIMARIO_V   = "primario";
    public static final String EXITO_V      = "exito";
    public static final String PELIGRO_V    = "peligro";
    public static final String NAV_V        = "nav";
    public static final String ENLACE_V     = "enlace";

    private static final int RADIO = 10;

    // ------------------------------------------------------------ Tipografia
    public static final String FAMILIA = elegirFamilia("Segoe UI", "Inter", "Roboto", "Helvetica Neue", "Arial");
    public static final String FAMILIA_SEMI = elegirFamilia("Segoe UI Semibold", FAMILIA);

    public static Font fuente(int tamano) {
        return new Font(FAMILIA, Font.PLAIN, tamano);
    }

    public static Font fuenteSemi(int tamano) {
        return FAMILIA_SEMI.equals(FAMILIA)
                ? new Font(FAMILIA, Font.BOLD, tamano)
                : new Font(FAMILIA_SEMI, Font.PLAIN, tamano);
    }

    public static Font fuenteNegrita(int tamano) {
        return new Font(FAMILIA, Font.BOLD, tamano);
    }

    private static String elegirFamilia(String... opciones) {
        String[] disponibles = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        Arrays.sort(disponibles);
        for (String f : opciones) {
            if (Arrays.binarySearch(disponibles, f) >= 0) {
                return f;
            }
        }
        return Font.SANS_SERIF;
    }

    private Tema() {
    }

    // ============================================================ Instalacion

    /** Configura el Look and Feel y los valores por defecto. Llamar una sola vez. */
    public static void instalar() {
        try {
            MetalLookAndFeel.setCurrentTheme(new TemaMetal());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            System.out.println("No se pudo instalar el tema: " + e);
        }
        System.setProperty("awt.useSystemAAFontSettings", "on");

        UIManager.put("ButtonUI", BotonUI.class.getName());
        UIManager.put("ScrollBarUI", BarraUI.class.getName());
        UIManager.put("ComboBoxUI", ComboUI.class.getName());

        FontUIResource base = new FontUIResource(fuente(13));
        for (Object k : UIManager.getLookAndFeelDefaults().keySet().toArray()) {
            if (k != null && k.toString().endsWith(".font")) {
                UIManager.put(k, base);
            }
        }

        UIManager.put("Panel.background", new ColorUIResource(SUPERFICIE));
        UIManager.put("OptionPane.background", new ColorUIResource(SUPERFICIE));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXTO));
        UIManager.put("OptionPane.messageFont", new FontUIResource(fuente(14)));
        UIManager.put("OptionPane.buttonFont", new FontUIResource(fuenteSemi(13)));
        UIManager.put("Label.foreground", new ColorUIResource(TEXTO_2));

        Border campo = new BordeCampo();
        for (String k : new String[]{"TextField", "PasswordField", "FormattedTextField"}) {
            UIManager.put(k + ".border", campo);
            UIManager.put(k + ".background", new ColorUIResource(SUPERFICIE));
            UIManager.put(k + ".foreground", new ColorUIResource(TEXTO));
            UIManager.put(k + ".inactiveBackground", new ColorUIResource(SUPERFICIE_ALT));
            UIManager.put(k + ".selectionBackground", new ColorUIResource(PRIMARIO_SUAVE));
            UIManager.put(k + ".selectionForeground", new ColorUIResource(TEXTO));
            UIManager.put(k + ".caretForeground", new ColorUIResource(PRIMARIO));
        }

        UIManager.put("ComboBox.background", new ColorUIResource(SUPERFICIE));
        UIManager.put("ComboBox.foreground", new ColorUIResource(TEXTO));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(PRIMARIO_SUAVE));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(TEXTO));
        UIManager.put("List.selectionBackground", new ColorUIResource(PRIMARIO_SUAVE));
        UIManager.put("List.selectionForeground", new ColorUIResource(TEXTO));

        UIManager.put("Table.background", new ColorUIResource(SUPERFICIE));
        UIManager.put("Table.foreground", new ColorUIResource(TEXTO));
        UIManager.put("Table.gridColor", new ColorUIResource(BORDE));
        UIManager.put("Table.selectionBackground", new ColorUIResource(PRIMARIO_SUAVE));
        UIManager.put("Table.selectionForeground", new ColorUIResource(TEXTO));
        UIManager.put("Table.focusCellHighlightBorder", BorderFactory.createEmptyBorder());
        UIManager.put("ScrollPane.background", new ColorUIResource(SUPERFICIE));
        UIManager.put("Viewport.background", new ColorUIResource(SUPERFICIE));

        UIManager.put("ToolTip.background", new ColorUIResource(TEXTO));
        UIManager.put("ToolTip.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
        UIManager.put("ToolTip.font", new FontUIResource(fuente(12)));
    }

    // ============================================================= Aplicacion

    /** Recorre todos los componentes del contenedor y les aplica el estilo. */
    public static void aplicar(Container raiz) {
        for (Component c : raiz.getComponents()) {
            estilizar(c);
            if (c instanceof Container) {
                aplicar((Container) c);
            }
        }
    }

    private static void estilizar(Component c) {
        if (c instanceof JTable) {
            tabla((JTable) c);
        } else if (c instanceof JScrollPane) {
            JScrollPane sp = (JScrollPane) c;
            sp.setBorder(new BordeRedondeado(BORDE, RADIO));
            sp.getViewport().setBackground(SUPERFICIE);
            sp.setBackground(SUPERFICIE);
        } else if (c instanceof JTextComponent) {
            JTextComponent t = (JTextComponent) c;
            t.setFont(fuente(13));
            t.setForeground(TEXTO);
            if (t.isEditable()) {
                t.setBackground(SUPERFICIE);
            }
            if (t.getBorder() instanceof BordeCampo || t.getBorder() == null
                    || t.getBorder() instanceof javax.swing.plaf.UIResource) {
                t.setBorder(new BordeCampo());
            }
            repintarAlEnfocar(t);
        } else if (c instanceof JComboBox) {
            c.setFont(fuente(13));
            ((JComponent) c).setBorder(new BordeCampo());
            repintarAlEnfocar((JComponent) c);
        } else if (c instanceof JButton) {
            JButton b = (JButton) c;
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setFocusPainted(false);
            if (b.getClientProperty(VARIANTE) == null) {
                b.putClientProperty(VARIANTE, SECUNDARIO_V);
            }
            if (b.getFont() == null || "Tahoma".equals(b.getFont().getFamily())
                    || "Dialog".equals(b.getFont().getFamily())) {
                b.setFont(fuenteSemi(13));
            }
        } else if (c instanceof JLabel) {
            JLabel l = (JLabel) c;
            Font f = l.getFont();
            int tam = f == null ? 13 : Math.max(12, f.getSize());
            boolean negrita = f != null && f.isBold();
            l.setFont(negrita ? fuenteSemi(tam) : fuente(tam));
        }
    }

    private static void repintarAlEnfocar(JComponent c) {
        repintarAlEnfocar(c, c);
    }

    /** Cuando "fuente" gana o pierde el foco se repinta "objetivo" (para el borde azul). */
    private static void repintarAlEnfocar(JComponent fuente, JComponent objetivo) {
        fuente.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                objetivo.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                objetivo.repaint();
            }
        });
    }

    /** Estilo moderno para tablas: filas altas, cebra suave y encabezado limpio. */
    public static void tabla(JTable t) {
        soloLectura(t);
        t.setFont(fuente(13));
        t.setRowHeight(32);
        t.setBackground(SUPERFICIE);
        t.setForeground(TEXTO);
        t.setGridColor(BORDE);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(PRIMARIO_SUAVE);
        t.setSelectionForeground(TEXTO);
        t.setFillsViewportHeight(true);
        t.setDefaultRenderer(Object.class, new CeldaRenderer());
        t.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // La columna ID es angosta
        for (int i = 0; i < t.getColumnCount(); i++) {
            if ("ID".equalsIgnoreCase(t.getColumnName(i))) {
                t.getColumnModel().getColumn(i).setPreferredWidth(50);
                t.getColumnModel().getColumn(i).setMaxWidth(70);
            }
        }

        JTableHeader h = t.getTableHeader();
        h.setDefaultRenderer(new EncabezadoRenderer());
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 38));
        h.setBackground(SUPERFICIE_ALT);
        h.setReorderingAllowed(false);
    }

    /**
     * Las tablas de NetBeans permiten editar celdas con doble clic (el cambio
     * no se guarda en la base y confunde). Se reemplaza el modelo por uno de
     * solo lectura con las mismas columnas.
     */
    public static void soloLectura(JTable t) {
        if (t.getModel().getClass() != javax.swing.table.DefaultTableModel.class) {
            return;
        }
        javax.swing.table.DefaultTableModel viejo = (javax.swing.table.DefaultTableModel) t.getModel();
        java.util.Vector<Object> columnas = new java.util.Vector<>();
        for (int i = 0; i < viejo.getColumnCount(); i++) {
            columnas.add(viejo.getColumnName(i));
        }
        t.setModel(new javax.swing.table.DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int col) {
                return false;
            }
        });
    }

    /**
     * Campo de busqueda que filtra las filas de la tabla mientras se escribe
     * (busca en todas las columnas, sin importar mayusculas). Tambien permite
     * ordenar la tabla haciendo clic en los encabezados.
     */
    public static javax.swing.JTextField buscador(JTable t, String ayuda) {
        javax.swing.table.TableRowSorter<javax.swing.table.TableModel> orden =
                new javax.swing.table.TableRowSorter<>(t.getModel());
        t.setRowSorter(orden);
        javax.swing.JTextField campo = new javax.swing.JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = suavizado(g);
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(TEXTO_SUAVE);
                    g2.setFont(getFont());
                    Insets in = getInsets();
                    g2.drawString(ayuda, in.left, in.top + g2.getFontMetrics().getAscent());
                    g2.dispose();
                }
            }
        };
        campo.setFont(fuente(13));
        campo.setBorder(new BordeCampo());
        campo.setPreferredSize(new Dimension(260, 36));
        repintarAlEnfocar(campo);
        campo.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void filtrar() {
                String txt = campo.getText().trim();
                orden.setRowFilter(txt.isEmpty() ? null
                        : javax.swing.RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(txt)));
            }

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
                filtrar();
            }
        });
        return campo;
    }

    /** Cambia la variante visual de un boton (primario, peligro, nav, ...). */
    public static void variante(AbstractButton b, String variante) {
        b.putClientProperty(VARIANTE, variante);
        switch (variante) {
            case PRIMARIO_V:
            case EXITO_V:
            case PELIGRO_V:
                b.setForeground(Color.WHITE);
                break;
            case NAV_V:
                b.setForeground(SIDEBAR_TEXTO);
                break;
            case ENLACE_V:
                b.setForeground(PRIMARIO);
                break;
            default:
                b.setForeground(TEXTO);
        }
        b.repaint();
    }

    /** Etiqueta de formulario (pequena, seminegrita, gris oscuro). */
    public static void etiqueta(JLabel l, String texto) {
        l.setText(texto);
        l.setFont(fuenteSemi(13));
        l.setForeground(TEXTO_2);
    }

    /** Devuelve el icono escalado con buena calidad. */
    public static ImageIcon icono(Icon original, int tamano) {
        if (!(original instanceof ImageIcon)) {
            return null;
        }
        Image img = ((ImageIcon) original).getImage();
        return new ImageIcon(img.getScaledInstance(tamano, tamano, Image.SCALE_SMOOTH));
    }

    /** Devuelve una copia del icono pintada de un solo color (respeta la transparencia). */
    public static ImageIcon iconoTenido(Icon original, Color color) {
        if (original == null) {
            return null;
        }
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(
                original.getIconWidth(), original.getIconHeight(), java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        original.paintIcon(null, g, 0, 0);
        g.setComposite(java.awt.AlphaComposite.SrcIn);
        g.setColor(color);
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        g.dispose();
        return new ImageIcon(img);
    }

    public static ImageIcon icono(String recurso, int tamano) {
        java.net.URL url = Tema.class.getResource(recurso);
        return url == null ? null : icono(new ImageIcon(url), tamano);
    }

    /** Oculta la barra de pestanas: la navegacion se hace desde el menu lateral. */
    public static void ocultarPestanas(JTabbedPane tp) {
        tp.setUI(new SinPestanasUI());
        tp.setBorder(BorderFactory.createEmptyBorder());
        tp.setBackground(FONDO);
    }

    /** Panel con esquinas redondeadas y borde suave (tarjeta). */
    public static JPanel tarjeta() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = suavizado(g);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(BORDE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBackground(SUPERFICIE);
        return p;
    }

    static Graphics2D suavizado(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    // ================================================================ Clases

    /** Tema Metal plano (sin degradados) con la tipografia del sistema. */
    static class TemaMetal extends DefaultMetalTheme {
        private final FontUIResource f = new FontUIResource(fuente(13));
        private final FontUIResource fs = new FontUIResource(fuente(12));

        @Override public String getName() { return "Cerrajeria"; }
        @Override public FontUIResource getControlTextFont() { return f; }
        @Override public FontUIResource getSystemTextFont() { return f; }
        @Override public FontUIResource getUserTextFont() { return f; }
        @Override public FontUIResource getMenuTextFont() { return f; }
        @Override public FontUIResource getWindowTitleFont() { return f; }
        @Override public FontUIResource getSubTextFont() { return fs; }
        @Override protected ColorUIResource getPrimary1() { return new ColorUIResource(PRIMARIO); }
        @Override protected ColorUIResource getPrimary2() { return new ColorUIResource(PRIMARIO_SUAVE); }
        @Override protected ColorUIResource getPrimary3() { return new ColorUIResource(PRIMARIO_SUAVE); }
        @Override protected ColorUIResource getSecondary1() { return new ColorUIResource(BORDE_CAMPO); }
        @Override protected ColorUIResource getSecondary2() { return new ColorUIResource(BORDE); }
        @Override protected ColorUIResource getSecondary3() { return new ColorUIResource(SUPERFICIE); }
    }

    /** Boton plano con esquinas redondeadas y estado hover/presionado. */
    public static class BotonUI extends BasicButtonUI {

        public static ComponentUI createUI(JComponent c) {
            // Solo JButton "normales"; los botones internos de otros componentes
            // (por ejemplo la flecha del JComboBox de Metal) conservan su UI.
            if (c.getClass() != JButton.class && !(c.getClass().getName().startsWith("Vista."))) {
                return MetalButtonUI.createUI(c);
            }
            return new BotonUI();
        }

        @Override
        protected void installDefaults(AbstractButton b) {
            super.installDefaults(b);
            b.setOpaque(false);
            b.setContentAreaFilled(false);
            b.setRolloverEnabled(true);
            b.setIconTextGap(8);
            if (b.getBorder() == null || b.getBorder() instanceof javax.swing.plaf.UIResource) {
                b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
            }
            if (b.getForeground() == null || b.getForeground() instanceof javax.swing.plaf.UIResource) {
                b.setForeground(TEXTO);
            }
        }

        @Override
        public void update(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            ButtonModel m = b.getModel();
            String v = String.valueOf(b.getClientProperty(VARIANTE));
            boolean hover = m.isRollover() && b.isEnabled();
            boolean press = m.isArmed() && m.isPressed();
            boolean activo = Boolean.TRUE.equals(b.getClientProperty(ACTIVO));
            int w = c.getWidth(), h = c.getHeight();

            Graphics2D g2 = suavizado(g);
            switch (v) {
                case NAV_V: {
                    if (activo || hover) {
                        g2.setColor(activo ? SIDEBAR_ACTIVO : SIDEBAR_HOVER);
                        g2.fillRoundRect(8, 2, w - 16, h - 4, RADIO, RADIO);
                    }
                    if (activo) {
                        g2.setColor(ACENTO);
                        g2.fillRoundRect(8, 10, 4, h - 20, 4, 4);
                    }
                    break;
                }
                case ENLACE_V: {
                    if (hover) {
                        g2.setColor(PRIMARIO_SUAVE);
                        g2.fillRoundRect(0, 0, w - 1, h - 1, RADIO, RADIO);
                    }
                    break;
                }
                case PRIMARIO_V:
                case EXITO_V:
                case PELIGRO_V: {
                    Color base = PRIMARIO_V.equals(v) ? PRIMARIO : EXITO_V.equals(v) ? EXITO : PELIGRO;
                    Color sobre = PRIMARIO_V.equals(v) ? PRIMARIO_HOVER : EXITO_V.equals(v) ? EXITO_HOVER : PELIGRO_HOVER;
                    Color col = !b.isEnabled() ? BORDE_CAMPO : press ? sobre.darker() : hover ? sobre : base;
                    g2.setColor(col);
                    g2.fillRoundRect(0, 0, w - 1, h - 1, RADIO, RADIO);
                    break;
                }
                default: { // secundario: tarjeta blanca con borde
                    g2.setColor(press ? BORDE : hover ? SUPERFICIE_ALT : SUPERFICIE);
                    g2.fillRoundRect(0, 0, w - 1, h - 1, RADIO, RADIO);
                    g2.setColor(hover ? PRIMARIO : BORDE_CAMPO);
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawRoundRect(0, 0, w - 1, h - 1, RADIO, RADIO);
                }
            }
            if (b.isFocusOwner() && !NAV_V.equals(v)) {
                g2.setColor(new Color(37, 99, 235, 90));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, RADIO, RADIO);
            }
            g2.dispose();
            paint(g, c);
        }

        @Override
        protected void paintText(Graphics g, AbstractButton b, Rectangle r, String texto) {
            Graphics2D g2 = suavizado(g);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color col = b.getForeground();
            if (NAV_V.equals(b.getClientProperty(VARIANTE))) {
                boolean activo = Boolean.TRUE.equals(b.getClientProperty(ACTIVO));
                col = activo || b.getModel().isRollover() ? Color.WHITE : SIDEBAR_TEXTO;
            }
            if (!b.isEnabled()) {
                col = TEXTO_SUAVE;
            }
            g2.setColor(col);
            g2.setFont(b.getFont());
            java.awt.FontMetrics fm = g2.getFontMetrics();
            javax.swing.plaf.basic.BasicGraphicsUtils.drawStringUnderlineCharAt(
                    g2, texto, b.getDisplayedMnemonicIndex(), r.x + getTextShiftOffset(), r.y + fm.getAscent() + getTextShiftOffset());
            g2.dispose();
        }

        @Override
        protected void paintButtonPressed(Graphics g, AbstractButton b) {
        }

        @Override
        protected void paintFocus(Graphics g, AbstractButton b, Rectangle viewRect, Rectangle textRect, Rectangle iconRect) {
        }
    }

    /** Pinta las esquinas con el color del padre para que el borde se vea redondeado. */
    private static void pintarEsquinas(Graphics2D g2, Component c, java.awt.Shape forma, int x, int y, int w, int h) {
        if (c.getParent() != null) {
            Area fuera = new Area(new Rectangle(x, y, w, h));
            fuera.subtract(new Area(forma));
            g2.setColor(c.getParent().getBackground());
            g2.fill(fuera);
        }
    }

    /** Borde de campo de texto: redondeado, cambia a azul al enfocar. */
    public static class BordeCampo extends AbstractBorder implements javax.swing.plaf.UIResource {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = suavizado(g);
            RoundRectangle2D forma = new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1.5f, h - 1.5f, 8, 8);
            pintarEsquinas(g2, c, forma, x, y, w, h);
            boolean foco = c.isFocusOwner()
                    || (c instanceof JComboBox && ((JComboBox<?>) c).getEditor() != null
                    && ((JComboBox<?>) c).getEditor().getEditorComponent().isFocusOwner());
            if (foco) {
                g2.setColor(new Color(37, 99, 235, 60));
                g2.setStroke(new BasicStroke(3f));
                g2.draw(forma);
            }
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(foco ? PRIMARIO : BORDE_CAMPO);
            g2.draw(forma);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 10, 6, 10);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets i) {
            i.top = 6;
            i.left = 10;
            i.bottom = 6;
            i.right = 10;
            return i;
        }
    }

    /** Borde redondeado simple (tablas, tarjetas). */
    public static class BordeRedondeado extends AbstractBorder {
        private final Color color;
        private final int radio;

        public BordeRedondeado(Color color, int radio) {
            this.color = color;
            this.radio = radio;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = suavizado(g);
            RoundRectangle2D forma = new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1.5f, h - 1.5f, radio, radio);
            pintarEsquinas(g2, c, forma, x, y, w, h);
            g2.setColor(color);
            g2.draw(forma);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, 2, 2, 2);
        }
    }

    /** Celdas con relleno y filas alternas. */
    public static class CeldaRenderer extends DefaultTableCellRenderer {
        private final int[] columnasDinero;

        /** @param columnasDinero columnas que se muestran como $1,234.50 */
        public CeldaRenderer(int... columnasDinero) {
            this.columnasDinero = columnasDinero;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
            super.getTableCellRendererComponent(t, v, sel, false, fila, col);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setFont(fuente(13));
            if (!sel) {
                setBackground(fila % 2 == 0 ? SUPERFICIE : SUPERFICIE_ALT);
                setForeground(TEXTO);
            }
            setHorizontalAlignment(SwingConstants.LEFT);
            for (int c : columnasDinero) {
                if (c == col && v instanceof Number) {
                    setText(Modelo.Formato.dinero(((Number) v).doubleValue()));
                }
            }
            return this;
        }
    }

    /** Encabezado de tabla: texto pequeno en mayusculas y linea inferior. */
    static class EncabezadoRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
            super.getTableCellRendererComponent(t, v == null ? "" : v.toString().toUpperCase(), false, false, fila, col);
            setFont(fuenteSemi(12));
            setForeground(TEXTO_2);
            setBackground(SUPERFICIE_ALT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    /** Barra de desplazamiento delgada sin flechas. */
    public static class BarraUI extends BasicScrollBarUI {
        public static ComponentUI createUI(JComponent c) {
            return new BarraUI();
        }

        @Override
        protected void configureScrollBarColors() {
            thumbColor = BORDE_CAMPO;
            trackColor = SUPERFICIE;
        }

        @Override
        protected JButton createDecreaseButton(int o) {
            return botonVacio();
        }

        @Override
        protected JButton createIncreaseButton(int o) {
            return botonVacio();
        }

        private static JButton botonVacio() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return scrollbar.getOrientation() == JScrollBar.VERTICAL ? new Dimension(10, 48) : new Dimension(48, 10);
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(SUPERFICIE);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = suavizado(g);
            g2.setColor(isThumbRollover() ? TEXTO_SUAVE : BORDE_CAMPO);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }

    /** JComboBox plano con flecha minimalista. */
    public static class ComboUI extends BasicComboBoxUI {
        public static ComponentUI createUI(JComponent c) {
            return new ComboUI();
        }

        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                public void paint(Graphics g) {
                    Graphics2D g2 = suavizado(g);
                    int cx = getWidth() / 2, cy = getHeight() / 2;
                    g2.setColor(TEXTO_2);
                    g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawPolyline(new int[]{cx - 4, cx, cx + 4}, new int[]{cy - 2, cy + 2, cy - 2}, 3);
                    g2.dispose();
                }
            };
            b.setOpaque(false);
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setPreferredSize(new Dimension(24, 24));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle r, boolean foco) {
            g.setColor(SUPERFICIE);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            comboBox.setBackground(SUPERFICIE);
            comboBox.setBorder(new BordeCampo());
        }

        @Override
        protected javax.swing.ComboBoxEditor createEditor() {
            javax.swing.ComboBoxEditor ed = super.createEditor();
            Component ec = ed.getEditorComponent();
            if (ec instanceof JComponent) {
                ((JComponent) ec).setBorder(BorderFactory.createEmptyBorder());
                ((JComponent) ec).setOpaque(false);
                repintarAlEnfocar((JComponent) ec, comboBox);
            }
            return ed;
        }
    }

    /** JTabbedPane sin barra de pestanas ni bordes. */
    static class SinPestanasUI extends BasicTabbedPaneUI {
        @Override
        protected int calculateTabAreaHeight(int p, int runs, int max) {
            return 0;
        }

        @Override
        protected int calculateTabAreaWidth(int p, int runs, int max) {
            return 0;
        }

        @Override
        protected Insets getTabAreaInsets(int p) {
            return new Insets(0, 0, 0, 0);
        }

        @Override
        protected Insets getContentBorderInsets(int p) {
            return new Insets(0, 0, 0, 0);
        }

        @Override
        protected void paintTabArea(Graphics g, int p, int sel) {
        }

        @Override
        protected void paintContentBorder(Graphics g, int p, int sel) {
        }
    }
}

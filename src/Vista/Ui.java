package Vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/** Piezas de interfaz reutilizables para las pantallas creadas en codigo. */
final class Ui {

    private Ui() {
    }

    static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.fuenteNegrita(16));
        l.setForeground(Tema.TEXTO);
        return l;
    }

    static JLabel ayuda(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.fuente(12));
        l.setForeground(Tema.TEXTO_SUAVE);
        return l;
    }

    static JLabel etiqueta(String texto) {
        JLabel l = new JLabel();
        Tema.etiqueta(l, texto);
        return l;
    }

    /** Etiqueta arriba y campo abajo. */
    static JPanel campo(String etiqueta, JComponent c, int ancho) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(etiqueta(etiqueta), BorderLayout.NORTH);
        if (ancho > 0) {
            c.setPreferredSize(new Dimension(ancho, 36));
        } else if (c.getPreferredSize().height < 36) {
            c.setPreferredSize(new Dimension(c.getPreferredSize().width, 36));
        }
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    static JTextField texto() {
        JTextField t = new JTextField();
        Tema.aplicar(t);
        return t;
    }

    /** Campo solo para numeros con punto decimal. */
    static JTextField numero() {
        JTextField t = texto();
        t.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != '.' && c != java.awt.event.KeyEvent.VK_BACK_SPACE) {
                    e.consume();
                } else if (c == '.' && t.getText().contains(".")) {
                    e.consume();
                }
            }
        });
        return t;
    }

    /** Lee un numero del campo (acepta "$1,234.50"). Devuelve null si esta vacio o no es valido. */
    static Double leer(JTextField t) {
        String s = t.getText().replace("$", "").replace(",", "").trim();
        if (s.isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static JButton boton(String texto, String icono, String variante) {
        JButton b = icono == null ? new JButton(texto) : new JButton(texto, Tema.icono(icono, 18));
        b.setFont(Tema.fuenteSemi(13));
        b.setIconTextGap(6);
        b.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFocusPainted(false);
        if (Tema.PELIGRO_V.equals(variante)) {
            Tema.variante(b, Tema.SECUNDARIO_V);
            b.setForeground(Tema.PELIGRO);
        } else {
            Tema.variante(b, variante);
        }
        return b;
    }

    /** Tabla de solo lectura con el estilo de la aplicacion. "dinero" son las columnas con formato $. */
    static JTable tabla(String[] columnas, int... dinero) {
        JTable t = new JTable(new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        });
        Tema.tabla(t);
        t.setDefaultRenderer(Object.class, new Tema.CeldaRenderer(dinero));
        return t;
    }

    static JScrollPane scroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        // Tema.aplicar vuelve a estilizar la tabla y le quitaria su renderer (dinero, estados)
        javax.swing.table.TableCellRenderer r = t.getDefaultRenderer(Object.class);
        Tema.aplicar(sp);
        t.setDefaultRenderer(Object.class, r);
        return sp;
    }

    static DefaultTableModel modelo(JTable t) {
        return (DefaultTableModel) t.getModel();
    }

    /** Anchos preferidos de las columnas. */
    static void anchos(JTable t, int... anchos) {
        for (int i = 0; i < anchos.length && i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    static JPanel tarjeta(int v, int h) {
        JPanel p = Tema.tarjeta();
        p.setBorder(BorderFactory.createEmptyBorder(v, h, v, h));
        return p;
    }

    /** Panel transparente con BorderLayout. */
    static JPanel panel(int hgap, int vgap) {
        JPanel p = new JPanel(new BorderLayout(hgap, vgap));
        p.setOpaque(false);
        return p;
    }

    /** Fila horizontal de componentes (FlowLayout a la izquierda). */
    static JPanel fila(int espacio, Component... cs) {
        JPanel p = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, espacio, 0));
        p.setOpaque(false);
        for (Component c : cs) {
            p.add(c);
        }
        return p;
    }

    /** Fila de componentes alineados a la derecha. */
    static JPanel filaDerecha(int espacio, Component... cs) {
        JPanel p = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, espacio, 0));
        p.setOpaque(false);
        for (Component c : cs) {
            p.add(c);
        }
        return p;
    }

    /** Columna vertical de componentes. */
    static JPanel columna(int espacio, JComponent... cs) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        for (int i = 0; i < cs.length; i++) {
            cs[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(cs[i]);
            if (i < cs.length - 1) {
                p.add(Box.createVerticalStrut(espacio));
            }
        }
        return p;
    }

    /** Rejilla de n columnas iguales. */
    static JPanel rejilla(int columnas, int espacio, JComponent... cs) {
        JPanel p = new JPanel(new GridLayout(0, columnas, espacio, espacio));
        p.setOpaque(false);
        for (JComponent c : cs) {
            p.add(c);
        }
        return p;
    }

    /** Tarjeta de indicador: titulo, valor grande y detalle, con barra de color. */
    static JPanel indicador(String titulo, JLabel valor, JLabel detalle, Color color) {
        JPanel t = Tema.tarjeta();
        t.setLayout(new BorderLayout());
        t.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JPanel barra = new JPanel();
        barra.setBackground(color);
        barra.setPreferredSize(new Dimension(4, 10));
        JLabel lt = new JLabel(titulo.toUpperCase());
        lt.setFont(Tema.fuenteSemi(11));
        lt.setForeground(Tema.TEXTO_2);
        valor.setFont(Tema.fuenteNegrita(20));
        valor.setForeground(Tema.TEXTO);
        detalle.setFont(Tema.fuente(12));
        detalle.setForeground(Tema.TEXTO_SUAVE);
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

    static com.toedter.calendar.JDateChooser fecha() {
        com.toedter.calendar.JDateChooser f = new com.toedter.calendar.JDateChooser();
        f.setDateFormatString("dd/MM/yyyy");
        f.setPreferredSize(new Dimension(136, 36));
        f.setOpaque(false);
        Tema.aplicar(f);
        JComponent editor = (JComponent) f.getDateEditor().getUiComponent();
        editor.setBorder(new Tema.BordeCampo());
        editor.setFont(Tema.fuente(13));
        return f;
    }

    /** Dialogo modal con el fondo de la aplicacion. */
    static JDialog dialogo(Component padre, String titulo) {
        Window w = padre == null ? null : (padre instanceof Window ? (Window) padre : SwingUtilities.getWindowAncestor(padre));
        JDialog d = new JDialog(w, titulo, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JPanel c = new JPanel(new BorderLayout(0, 14));
        c.setBackground(Tema.FONDO);
        c.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        d.setContentPane(c);
        return d;
    }

    /** Muestra el dialogo centrado sobre su ventana. */
    static void mostrar(JDialog d, Component padre) {
        d.pack();
        d.setLocationRelativeTo(padre);
        d.setVisible(true);
    }

    /** Etiqueta de estado con color (Cancelada en rojo, Credito/Pendiente en ambar, etc.). */
    static Color colorEstado(Object estado) {
        String e = estado == null ? "" : estado.toString();
        switch (e) {
            case "Cancelada":
            case "Vencida":
                return Tema.PELIGRO;
            case "Crédito":
            case "Pendiente":
                return new Color(0xB45309);
            case "En camino":
                return Tema.PRIMARIO;
            case "Pagada":
            case "Terminada":
            case "Vendida":
                return Tema.EXITO;
            default:
                return Tema.TEXTO;
        }
    }

    /** Renderer que colorea la columna "colEstado" y da formato de dinero a "dinero". */
    static Tema.CeldaRenderer rendererEstado(int colEstado, int... dinero) {
        return new Tema.CeldaRenderer(dinero) {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(t, v, sel, foco, fila, col);
                if (col == colEstado) {
                    setForeground(colorEstado(v));
                    setFont(Tema.fuenteSemi(13));
                }
                return this;
            }
        };
    }
}

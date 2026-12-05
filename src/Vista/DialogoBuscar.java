package Vista;

import Modelo.ProductosDAO;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Buscador de productos y servicios por nombre o codigo.
 * Se escribe parte del nombre, se elige con las flechas y Enter (o doble clic).
 */
final class DialogoBuscar {

    private DialogoBuscar() {
    }

    /**
     * @return la fila elegida {tipo, codigo, nombre, precio, stock, costo} o null
     */
    static Object[] elegir(Component padre, String texto, boolean conServicios) {
        JDialog d = Ui.dialogo(padre, conServicios ? "Buscar producto o servicio" : "Buscar producto");
        Object[][] elegido = new Object[1][];

        JTable t = Ui.tabla(new String[]{"TIPO", "CÓDIGO", "DESCRIPCIÓN", "PRECIO", "STOCK"}, 3);
        DefaultTableModel m = Ui.modelo(t);
        java.util.List<Object[]> filas = new ProductosDAO().Catalogo(conServicios);
        for (Object[] f : filas) {
            m.addRow(new Object[]{f[0], f[1], f[2], f[3], f[4] == null ? "—" : f[4]});
        }
        Ui.anchos(t, 80, 100, 360, 100, 70);
        TableRowSorter<DefaultTableModel> orden = new TableRowSorter<>(m);
        t.setRowSorter(orden);

        JTextField filtro = Ui.texto();
        filtro.setText(texto == null ? "" : texto);
        filtro.setToolTipText("Escribe parte del nombre o del código");
        Runnable filtrar = () -> {
            String s = filtro.getText().trim();
            if (s.isEmpty()) {
                orden.setRowFilter(null);
            } else {
                // Todas las palabras deben aparecer (en cualquier orden)
                java.util.List<RowFilter<Object, Object>> fs = new java.util.ArrayList<>();
                for (String palabra : s.split("\\s+")) {
                    fs.add(RowFilter.regexFilter("(?iu)" + java.util.regex.Pattern.quote(palabra), 1, 2));
                }
                orden.setRowFilter(RowFilter.andFilter(fs));
            }
            if (t.getRowCount() > 0) {
                t.setRowSelectionInterval(0, 0);
            }
        };
        filtro.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrar.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrar.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrar.run();
            }
        });

        Runnable aceptar = () -> {
            int fila = t.getSelectedRow();
            if (fila >= 0) {
                elegido[0] = filas.get(t.convertRowIndexToModel(fila));
                d.dispose();
            }
        };
        // Flechas desde el campo de busqueda mueven la seleccion; Enter elige
        filtro.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int n = t.getRowCount();
                if (n == 0) {
                    return;
                }
                int s = Math.max(0, t.getSelectedRow());
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    s = Math.min(n - 1, s + 1);
                } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                    s = Math.max(0, s - 1);
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    aceptar.run();
                    return;
                } else {
                    return;
                }
                t.setRowSelectionInterval(s, s);
                t.scrollRectToVisible(t.getCellRect(s, 0, true));
                e.consume();
            }
        });
        t.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    aceptar.run();
                }
            }
        });
        t.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "elegir");
        t.getActionMap().put("elegir", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                aceptar.run();
            }
        });

        JButton elegir = Ui.boton("Agregar", null, Tema.PRIMARIO_V);
        JButton cancelar = Ui.boton("Cancelar", null, Tema.SECUNDARIO_V);
        elegir.addActionListener(e -> aceptar.run());
        cancelar.addActionListener(e -> d.dispose());
        d.getRootPane().registerKeyboardAction(e -> d.dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        JPanel arriba = Ui.panel(0, 8);
        arriba.add(Ui.ayuda("Escribe parte del nombre o del código. Usa las flechas y Enter para elegir."), BorderLayout.NORTH);
        arriba.add(filtro, BorderLayout.CENTER);
        filtro.setPreferredSize(new Dimension(560, 38));
        javax.swing.JScrollPane sp = Ui.scroll(t);
        sp.setPreferredSize(new Dimension(720, 380));
        d.add(arriba, BorderLayout.NORTH);
        d.add(sp, BorderLayout.CENTER);
        d.add(Ui.filaDerecha(8, cancelar, elegir), BorderLayout.SOUTH);
        filtrar.run();
        d.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                filtro.requestFocusInWindow();
                filtro.setCaretPosition(filtro.getText().length());
            }
        });
        Ui.mostrar(d, padre);
        return elegido[0];
    }
}

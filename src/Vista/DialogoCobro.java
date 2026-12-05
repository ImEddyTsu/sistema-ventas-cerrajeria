package Vista;

import Modelo.Bitacora;
import Modelo.Config;
import Modelo.Formato;
import Modelo.Pago;
import Modelo.VentaDAO;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Ventana de cobro: descuento, desglose de IVA y una o varias formas de
 * pago (pago mixto). Calcula el cambio en efectivo y la comision de la
 * terminal. Tambien se usa para registrar abonos de ventas a credito.
 */
final class DialogoCobro {

    /** Resultado del cobro. */
    static class Resultado {
        double subtotal;
        double descuento;
        double iva;
        double total;
        final List<Pago> pagos = new ArrayList<>();
    }

    private final boolean abono;
    private final double subtotal;
    private final boolean permiteCredito;
    private final Config conf;
    private final JDialog d;
    private final List<Pago> pagos = new ArrayList<>();
    private Resultado resultado;

    private final JTextField txtDescuento = Ui.numero();
    private final JComboBox<String> cbxTipoDescuento = new JComboBox<>(new String[]{"%", "$"});
    private final JLabel lblDescuento = valor();
    private final JLabel lblIva = valor();
    private final JLabel lblEtiquetaIva = new JLabel();
    private final JLabel lblTotal = new JLabel();

    private final JComboBox<String> cbxForma = new JComboBox<>(Pago.FORMAS);
    private final JTextField txtMonto = Ui.numero();
    private final JTextField txtRecibido = Ui.numero();
    private final JTextField txtAutorizacion = Ui.texto();
    private final JTextField txtUltimos4 = Ui.texto();
    private final JTextField txtReferencia = Ui.texto();
    private final JLabel lblCambio = new JLabel(" ");
    private final CardLayout tarjetasForma = new CardLayout();
    private final JPanel panelForma = new JPanel(tarjetasForma);

    private final JTable tablaPagos = Ui.tabla(new String[]{"FORMA DE PAGO", "DETALLE", "IMPORTE"}, 2);
    private final JLabel lblEstado = new JLabel(" ");
    private final JCheckBox chkCredito = new JCheckBox("Dejar el resto como saldo pendiente (venta a crédito)");
    private final JButton btnAceptar;

    private DialogoCobro(Component padre, boolean abono, double subtotal, boolean permiteCredito, Config conf) {
        this.abono = abono;
        this.subtotal = subtotal;
        this.permiteCredito = permiteCredito;
        this.conf = conf;
        d = Ui.dialogo(padre, abono ? "Registrar abono" : "Cobrar venta");
        btnAceptar = Ui.boton(abono ? "Registrar abono" : "Cobrar", "/Img/Dinero.png", Tema.EXITO_V);
        construir();
        recalcular(true);
    }

    /** Cobro de una venta nueva. Devuelve null si se cancela. */
    static Resultado cobrar(Component padre, double subtotal, boolean permiteCredito, Config conf) {
        DialogoCobro c = new DialogoCobro(padre, false, subtotal, permiteCredito, conf);
        Ui.mostrar(c.d, padre);
        return c.resultado;
    }

    /** Abono a una venta con saldo. Devuelve los pagos (puede ser mas de uno) o null si se cancela. */
    static List<Pago> abonar(Component padre, double saldo, Config conf) {
        DialogoCobro c = new DialogoCobro(padre, true, saldo, false, conf);
        Ui.mostrar(c.d, padre);
        return c.resultado == null ? null : c.resultado.pagos;
    }

    private static JLabel valor() {
        JLabel l = new JLabel();
        l.setFont(Tema.fuenteSemi(14));
        l.setForeground(Tema.TEXTO);
        l.setHorizontalAlignment(JLabel.RIGHT);
        return l;
    }

    private void construir() {
        // ------------------------------------------------ Resumen de importes
        JPanel resumen = Ui.tarjeta(16, 18);
        resumen.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(3, 0, 3, 0);
        int fila = 0;
        JLabel lblSub = valor();
        lblSub.setText(Formato.dinero(subtotal));
        filaResumen(resumen, g, fila++, abono ? "Saldo pendiente" : "Subtotal", null, lblSub);
        if (!abono) {
            Tema.aplicar(cbxTipoDescuento);
            cbxTipoDescuento.setPreferredSize(new Dimension(64, 34));
            txtDescuento.setPreferredSize(new Dimension(90, 34));
            txtDescuento.setToolTipText("Descuento a toda la venta");
            JPanel desc = Ui.fila(6, txtDescuento, cbxTipoDescuento);
            filaResumen(resumen, g, fila++, "Descuento", desc, lblDescuento);
            lblEtiquetaIva.setText(conf.isPreciosConIva()
                    ? "IVA incluido (" + porcentaje(conf.getIvaPorcentaje()) + ")"
                    : "IVA (" + porcentaje(conf.getIvaPorcentaje()) + ")");
            filaResumen(resumen, g, fila++, null, lblEtiquetaIva, lblIva);
        }
        lblTotal.setFont(Tema.fuenteNegrita(26));
        lblTotal.setForeground(Tema.EXITO);
        lblTotal.setHorizontalAlignment(JLabel.RIGHT);
        JLabel et = new JLabel(abono ? "POR COBRAR" : "TOTAL A PAGAR");
        et.setFont(Tema.fuenteSemi(12));
        et.setForeground(Tema.TEXTO_2);
        g.insets = new Insets(10, 0, 0, 0);
        filaResumen(resumen, g, fila, null, et, lblTotal);

        // ------------------------------------------------- Captura de un pago
        Tema.aplicar(cbxForma);
        lblCambio.setFont(Tema.fuenteNegrita(15));
        lblCambio.setForeground(Tema.EXITO);
        txtUltimos4.setToolTipText("Opcional. Nunca escribas el número completo de la tarjeta.");
        txtAutorizacion.setToolTipText("Número de autorización que aparece en el voucher de la terminal");
        txtUltimos4.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar()) || txtUltimos4.getText().length() >= 4) {
                    e.consume();
                }
            }
        });
        JPanel efectivo = Ui.rejilla(2, 12, Ui.campo("Recibido del cliente", txtRecibido, 0), envolver(lblCambio));
        JPanel tarjeta = Ui.rejilla(2, 12, Ui.campo("Autorización (voucher)", txtAutorizacion, 0),
                Ui.campo("Últimos 4 dígitos (opcional)", txtUltimos4, 0));
        JPanel transferencia = Ui.rejilla(2, 12, Ui.campo("Referencia / folio", txtReferencia, 0), new JPanel() {
            {
                setOpaque(false);
            }
        });
        panelForma.setOpaque(false);
        panelForma.add(efectivo, Pago.EFECTIVO);
        panelForma.add(tarjeta, "tarjeta");
        panelForma.add(transferencia, Pago.TRANSFERENCIA);
        cbxForma.addActionListener(e -> cambiarForma());

        JButton agregar = Ui.boton("Agregar otra forma de pago", null, Tema.SECUNDARIO_V);
        agregar.setToolTipText("Para pagos mixtos: por ejemplo una parte en efectivo y el resto con tarjeta");
        agregar.addActionListener(e -> {
            if (agregarPago(true)) {
                recalcular(true);
            }
        });

        JPanel captura = Ui.tarjeta(16, 18);
        captura.setLayout(new BorderLayout(0, 12));
        captura.add(Ui.rejilla(2, 12, Ui.campo("Forma de pago", cbxForma, 0), Ui.campo("Importe", txtMonto, 0)),
                BorderLayout.NORTH);
        captura.add(panelForma, BorderLayout.CENTER);
        captura.add(Ui.fila(0, agregar), BorderLayout.SOUTH);

        // ------------------------------------------------ Pagos ya agregados
        JButton quitar = Ui.boton("Quitar", null, Tema.PELIGRO_V);
        quitar.addActionListener(e -> {
            int f = tablaPagos.getSelectedRow();
            if (f >= 0) {
                pagos.remove(tablaPagos.convertRowIndexToModel(f));
                recalcular(true);
            }
        });
        javax.swing.JScrollPane sp = Ui.scroll(tablaPagos);
        sp.setPreferredSize(new Dimension(520, 110));
        Ui.anchos(tablaPagos, 150, 250, 100);
        JPanel lista = Ui.panel(0, 6);
        lista.add(sp, BorderLayout.CENTER);
        lista.add(Ui.filaDerecha(0, quitar), BorderLayout.SOUTH);

        lblEstado.setFont(Tema.fuenteSemi(13));
        chkCredito.setOpaque(false);
        chkCredito.setFont(Tema.fuente(13));
        chkCredito.setVisible(!abono);
        chkCredito.setEnabled(permiteCredito);
        chkCredito.setToolTipText(permiteCredito ? "El cliente pagará después; se registra en Cobranza"
                : "Solo para clientes registrados (no para Público en general)");
        chkCredito.addActionListener(e -> recalcular(false));

        // Recalcular al escribir
        DocumentListener alCambiar = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                javax.swing.SwingUtilities.invokeLater(() -> recalcular(false));
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                javax.swing.SwingUtilities.invokeLater(() -> recalcular(false));
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        };
        txtMonto.getDocument().addDocumentListener(alCambiar);
        txtRecibido.getDocument().addDocumentListener(alCambiar);
        txtDescuento.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                javax.swing.SwingUtilities.invokeLater(() -> recalcular(true));
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                javax.swing.SwingUtilities.invokeLater(() -> recalcular(true));
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });
        cbxTipoDescuento.addActionListener(e -> recalcular(true));

        JButton cancelar = Ui.boton("Cancelar", null, Tema.SECUNDARIO_V);
        cancelar.addActionListener(e -> d.dispose());
        btnAceptar.setFont(Tema.fuenteSemi(15));
        btnAceptar.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btnAceptar.addActionListener(e -> aceptar());
        d.getRootPane().setDefaultButton(btnAceptar);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        JPanel pie = Ui.panel(12, 8);
        JPanel izq = Ui.columna(6, lblEstado, chkCredito);
        pie.add(izq, BorderLayout.CENTER);
        pie.add(Ui.filaDerecha(8, cancelar, btnAceptar), BorderLayout.EAST);

        JPanel centro = Ui.columna(12, captura, lista);
        d.add(resumen, BorderLayout.NORTH);
        d.add(centro, BorderLayout.CENTER);
        d.add(pie, BorderLayout.SOUTH);
        d.getContentPane().setPreferredSize(new Dimension(640, abono ? 560 : 650));
        cambiarForma();
        d.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                (abono ? txtMonto : txtRecibido).requestFocusInWindow();
            }
        });
    }

    private static JPanel envolver(JComponent c) {
        JPanel p = Ui.panel(0, 6);
        p.add(Ui.etiqueta(" "), BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private void filaResumen(JPanel p, GridBagConstraints g, int fila, String etiqueta, JComponent medio, JLabel valor) {
        g.gridy = fila;
        g.gridx = 0;
        g.weightx = 0;
        g.fill = GridBagConstraints.NONE;
        if (etiqueta != null) {
            JLabel l = new JLabel(etiqueta);
            l.setFont(Tema.fuente(14));
            l.setForeground(Tema.TEXTO_2);
            p.add(l, g);
        } else if (medio != null) {
            if (medio instanceof JLabel) {
                medio.setFont(Tema.fuente(14));
                medio.setForeground(Tema.TEXTO_2);
            }
            p.add(medio, g);
            medio = null;
        }
        if (medio != null) {
            g.gridx = 1;
            g.insets = new Insets(g.insets.top, 12, g.insets.bottom, 0);
            p.add(medio, g);
        }
        g.gridx = 2;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.EAST;
        g.insets = new Insets(g.insets.top, 12, g.insets.bottom, 0);
        p.add(valor, g);
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(3, 0, 3, 0);
    }

    private static String porcentaje(double p) {
        return (p == Math.floor(p) ? String.valueOf((int) p) : String.valueOf(p)) + "%";
    }

    private String forma() {
        return String.valueOf(cbxForma.getSelectedItem());
    }

    private void cambiarForma() {
        String f = forma();
        tarjetasForma.show(panelForma, Pago.EFECTIVO.equals(f) ? Pago.EFECTIVO
                : Pago.TRANSFERENCIA.equals(f) ? Pago.TRANSFERENCIA : "tarjeta");
        recalcular(false);
    }

    // ------------------------------------------------------------- calculos

    private double descuento() {
        if (abono) {
            return 0;
        }
        Double v = Ui.leer(txtDescuento);
        if (v == null || v <= 0) {
            return 0;
        }
        double desc = "%".equals(cbxTipoDescuento.getSelectedItem()) ? subtotal * Math.min(v, 100) / 100.0 : Math.min(v, subtotal);
        return VentaDAO.r2(desc);
    }

    private double total() {
        return abono ? subtotal : VentaDAO.r2(conf.totalDe(subtotal - descuento()));
    }

    private double pagado() {
        double s = 0;
        for (Pago p : pagos) {
            s += p.getMonto();
        }
        return VentaDAO.r2(s);
    }

    private double falta() {
        return Math.max(0, VentaDAO.r2(total() - pagado()));
    }

    /** @param rellenarMonto pone en "Importe" lo que falta por pagar */
    private void recalcular(boolean rellenarMonto) {
        double total = total();
        if (!abono) {
            double desc = descuento();
            lblDescuento.setText(desc > 0 ? "- " + Formato.dinero(desc) : Formato.dinero(0));
            lblIva.setText(Formato.dinero(conf.ivaDe(subtotal - desc)));
        }
        lblTotal.setText(Formato.dinero(total));
        if (rellenarMonto) {
            double f = falta();
            txtMonto.setText(f > 0 ? String.format(java.util.Locale.US, "%.2f", f) : "");
        }

        javax.swing.table.DefaultTableModel m = Ui.modelo(tablaPagos);
        m.setRowCount(0);
        for (Pago p : pagos) {
            String det = p.descripcion().substring(p.getForma().length()).trim();
            if (Pago.EFECTIVO.equals(p.getForma()) && p.getCambio() > 0) {
                det = "Recibido " + Formato.dinero(p.getRecibido()) + ", cambio " + Formato.dinero(p.getCambio());
            }
            if (p.getComision() > 0) {
                det += (det.isEmpty() ? "" : " · ") + "comisión " + Formato.dinero(p.getComision());
            }
            m.addRow(new Object[]{p.getForma(), det, p.getMonto()});
        }

        // Cambio del pago que se esta capturando
        Double monto = Ui.leer(txtMonto);
        Double recibido = Ui.leer(txtRecibido);
        if (Pago.EFECTIVO.equals(forma()) && monto != null && recibido != null && recibido >= monto) {
            lblCambio.setText("Cambio: " + Formato.dinero(recibido - monto));
            lblCambio.setForeground(Tema.EXITO);
        } else if (Pago.EFECTIVO.equals(forma()) && monto != null && recibido != null) {
            lblCambio.setText("Faltan " + Formato.dinero(monto - recibido));
            lblCambio.setForeground(Tema.PELIGRO);
        } else {
            lblCambio.setText(" ");
        }

        // Estado general (contando el pago que se esta capturando)
        double enCaptura = monto == null ? 0 : monto;
        double falta = VentaDAO.r2(total - pagado() - enCaptura);
        if (falta > 0.004) {
            lblEstado.setText("Pagado " + Formato.dinero(pagado() + enCaptura) + "  ·  Falta " + Formato.dinero(falta)
                    + (chkCredito.isSelected() ? " (quedará como saldo)" : ""));
            lblEstado.setForeground(chkCredito.isSelected() || abono ? Tema.TEXTO_2 : Tema.PELIGRO);
        } else if (falta < -0.004) {
            lblEstado.setText("El importe supera lo que se debe por " + Formato.dinero(-falta));
            lblEstado.setForeground(Tema.PELIGRO);
        } else {
            lblEstado.setText("Pagado completo: " + Formato.dinero(total));
            lblEstado.setForeground(Tema.EXITO);
        }
    }

    /**
     * Valida lo capturado y lo agrega a la lista de pagos.
     *
     * @param avisarVacio si true, avisa cuando no hay importe
     */
    private boolean agregarPago(boolean avisarVacio) {
        Double monto = Ui.leer(txtMonto);
        if (monto == null || monto <= 0) {
            if (avisarVacio) {
                Validacion.error(d, "Escribe el importe del pago.");
                txtMonto.requestFocusInWindow();
            }
            return false;
        }
        monto = VentaDAO.r2(monto);
        double falta = falta();
        if (monto > falta + 0.004) {
            Validacion.error(d, "El importe (" + Formato.dinero(monto) + ") es mayor que lo que falta por pagar ("
                    + Formato.dinero(falta) + ").\nSi te dieron más efectivo, escríbelo en \"Recibido del cliente\".");
            txtMonto.requestFocusInWindow();
            return false;
        }
        Pago p = new Pago();
        p.setForma(forma());
        p.setMonto(monto);
        p.setUsuario(Bitacora.nombreUsuario());
        p.setAbono(abono);
        if (Pago.EFECTIVO.equals(p.getForma())) {
            Double recibido = Ui.leer(txtRecibido);
            if (recibido == null) {
                recibido = monto;
            }
            if (recibido < monto) {
                Validacion.error(d, "El efectivo recibido es menor que el importe.");
                txtRecibido.requestFocusInWindow();
                return false;
            }
            p.setRecibido(VentaDAO.r2(recibido));
            p.setCambio(VentaDAO.r2(recibido - monto));
        } else if (p.esTarjeta()) {
            String u4 = txtUltimos4.getText().trim();
            if (!u4.isEmpty() && !u4.matches("\\d{4}")) {
                Validacion.error(d, "Los últimos dígitos de la tarjeta deben ser 4 números.");
                txtUltimos4.requestFocusInWindow();
                return false;
            }
            p.setAutorizacion(txtAutorizacion.getText().trim());
            p.setUltimos4(u4);
            p.setComision(VentaDAO.r2(conf.comisionDe(p.getForma(), monto)));
        } else {
            p.setAutorizacion(txtReferencia.getText().trim());
        }
        pagos.add(p);
        txtRecibido.setText("");
        txtAutorizacion.setText("");
        txtUltimos4.setText("");
        txtReferencia.setText("");
        return true;
    }

    private void aceptar() {
        // Lo que este capturado cuenta como un pago mas
        if (Ui.leer(txtMonto) != null && Ui.leer(txtMonto) > 0 && !agregarPago(false)) {
            return;
        }
        recalcular(false);
        double falta = falta();
        if (abono) {
            if (pagos.isEmpty()) {
                Validacion.error(d, "Escribe el importe del abono.");
                return;
            }
        } else if (falta > 0.004 && !chkCredito.isSelected()) {
            Validacion.error(d, "Falta " + Formato.dinero(falta) + " por pagar.\n"
                    + (permiteCredito ? "Agrega otra forma de pago o marca \"venta a crédito\"."
                            : "Agrega otra forma de pago."));
            recalcular(true);
            return;
        }
        if (!abono && falta > 0.004 && pagos.isEmpty()
                && !Validacion.confirmar(d, "La venta quedará completa a crédito (sin anticipo). ¿Continuar?")) {
            return;
        }
        resultado = new Resultado();
        resultado.subtotal = subtotal;
        resultado.descuento = descuento();
        resultado.iva = VentaDAO.r2(conf.ivaDe(subtotal - resultado.descuento));
        resultado.total = total();
        resultado.pagos.addAll(pagos);
        d.dispose();
    }
}

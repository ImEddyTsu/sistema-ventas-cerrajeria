package Vista;

import Modelo.Bitacora;
import Modelo.Cliente;
import Modelo.ClienteDAO;
import Modelo.Detalle;
import Modelo.DocumentosDAO;
import Modelo.Formato;
import Modelo.Orden;
import Modelo.Servicio;
import Modelo.ServicioDAO;
import Modelo.UsuarioDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 * Ordenes de servicio a domicilio: cliente, direccion, servicio, fecha y
 * hora, tecnico y estado. Al cobrarla se convierte en venta.
 */
public class PanelOrdenes extends JPanel {

    private static final String ABIERTAS = "Pendientes y en camino";
    private static final String TODAS = "Todas";

    private final Navegador nav;
    private final DocumentosDAO docs = new DocumentosDAO();
    private final ServicioDAO servicios = new ServicioDAO();
    private final ClienteDAO clientes = new ClienteDAO();
    private final List<Servicio> listaServicios = new ArrayList<>();
    private List<Orden> ordenes = new ArrayList<>();

    private final JTextField txtId = new JTextField();
    private final JTextField txtDni = Ui.texto();
    private final JTextField txtNombre = Ui.texto();
    private final JTextField txtTelefono = Ui.texto();
    private final JTextField txtDireccion = Ui.texto();
    private final JComboBox<String> cbxServicio = new JComboBox<>();
    private final JTextField txtPrecio = Ui.numero();
    private final com.toedter.calendar.JDateChooser fecha = Ui.fecha();
    private final JComboBox<String> cbxHora = new JComboBox<>();
    private final JComboBox<String> cbxTecnico = new JComboBox<>();
    private final JTextField txtNotas = Ui.texto();
    private int idCliente;

    private final JComboBox<String> filtro = new JComboBox<>(new String[]{ABIERTAS, TODAS});
    private final JTable tabla = Ui.tabla(new String[]{"N.º", "PROGRAMADA", "CLIENTE", "SERVICIO", "TÉCNICO", "ESTADO"});

    public PanelOrdenes(Navegador nav) {
        super(new BorderLayout(20, 0));
        this.nav = nav;
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        for (int h = 7; h <= 21; h++) {
            cbxHora.addItem(String.format("%02d:00", h));
            if (h < 21) {
                cbxHora.addItem(String.format("%02d:30", h));
            }
        }
        for (JComboBox<?> c : new JComboBox<?>[]{cbxServicio, cbxHora, cbxTecnico, filtro}) {
            Tema.aplicar(c);
        }
        txtId.setVisible(false);
        txtDni.setToolTipText("Escribe la identificación del cliente y presiona Enter para llenar sus datos");
        txtDni.addActionListener(e -> buscarCliente());
        cbxServicio.addActionListener(e -> {
            int i = cbxServicio.getSelectedIndex();
            if (i >= 0 && i < listaServicios.size() && cbxServicio.isPopupVisible()) {
                txtPrecio.setText(String.format(java.util.Locale.US, "%.2f", listaServicios.get(i).getPrecio()));
            }
        });
        cbxServicio.addItemListener(e -> {
            int i = cbxServicio.getSelectedIndex();
            if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED && i >= 0 && i < listaServicios.size()
                    && txtId.getText().isEmpty()) {
                txtPrecio.setText(String.format(java.util.Locale.US, "%.2f", listaServicios.get(i).getPrecio()));
            }
        });

        // ---- Formulario
        JButton guardar = Ui.boton("Guardar", "/Img/Guardar_1.png", Tema.PRIMARIO_V);
        JButton actualizar = Ui.boton("Actualizar", null, Tema.SECUNDARIO_V);
        JButton limpiar = Ui.boton("Limpiar", null, Tema.SECUNDARIO_V);
        guardar.addActionListener(e -> guardar(false));
        actualizar.addActionListener(e -> guardar(true));
        limpiar.addActionListener(e -> limpiar());

        JPanel form = Ui.tarjeta(20, 20);
        form.setLayout(new BorderLayout());
        form.add(Ui.columna(10,
                Ui.titulo("Datos de la orden"),
                Ui.ayuda("Selecciona una fila para editarla"),
                Ui.rejilla(2, 10, Ui.campo("Identificación", txtDni, 0), Ui.campo("Teléfono", txtTelefono, 0)),
                Ui.campo("Cliente", txtNombre, 0),
                Ui.campo("Dirección del servicio", txtDireccion, 0),
                Ui.campo("Servicio", cbxServicio, 0),
                Ui.rejilla(2, 10, Ui.campo("Precio", txtPrecio, 0), Ui.campo("Técnico", cbxTecnico, 0)),
                Ui.rejilla(2, 10, Ui.campo("Fecha", fecha, 0), Ui.campo("Hora", cbxHora, 0)),
                Ui.campo("Notas", txtNotas, 0),
                Ui.rejilla(3, 8, guardar, actualizar, limpiar),
                txtId), BorderLayout.NORTH);
        form.setPreferredSize(new Dimension(360, 10));

        // ---- Lista
        JButton enCamino = Ui.boton("En camino", null, Tema.SECUNDARIO_V);
        JButton cobrar = Ui.boton("Cobrar y terminar", "/Img/Dinero.png", Tema.EXITO_V);
        JButton cancelar = Ui.boton("Cancelar orden", null, Tema.PELIGRO_V);
        enCamino.addActionListener(e -> cambiarEstado(Orden.EN_CAMINO));
        cancelar.addActionListener(e -> cambiarEstado(Orden.CANCELADA));
        cobrar.addActionListener(e -> cobrar());
        filtro.setPreferredSize(new Dimension(200, 36));
        filtro.addActionListener(e -> listar());
        tabla.setDefaultRenderer(Object.class, Ui.rendererEstado(5));
        Ui.anchos(tabla, 40, 120, 150, 170, 100, 90);
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                Orden o = seleccionada();
                if (o != null) {
                    cargar(o);
                }
            }
        });

        JPanel barra = Ui.panel(12, 0);
        barra.add(Ui.fila(8, Ui.etiqueta("Mostrar"), filtro), BorderLayout.WEST);
        barra.add(Tema.buscador(tabla, "Buscar cliente, servicio o técnico..."), BorderLayout.CENTER);
        JPanel derecha = Ui.panel(0, 12);
        derecha.add(barra, BorderLayout.NORTH);
        derecha.add(Ui.scroll(tabla), BorderLayout.CENTER);
        derecha.add(Ui.filaDerecha(8, cancelar, enCamino, cobrar), BorderLayout.SOUTH);

        add(form, BorderLayout.WEST);
        add(derecha, BorderLayout.CENTER);
        limpiar();
    }

    /** Recarga servicios, tecnicos y ordenes. */
    public void refrescar() {
        Object srv = cbxServicio.getSelectedItem();
        listaServicios.clear();
        listaServicios.addAll(servicios.ListarServicios());
        cbxServicio.removeAllItems();
        for (Servicio s : listaServicios) {
            cbxServicio.addItem(s.getCodigo() + " · " + s.getNombre());
        }
        if (srv != null) {
            cbxServicio.setSelectedItem(srv);
        }
        Object tec = cbxTecnico.getSelectedItem();
        cbxTecnico.removeAllItems();
        for (String n : new UsuarioDAO().Nombres()) {
            cbxTecnico.addItem(n);
        }
        cbxTecnico.setSelectedItem(tec != null ? tec : Bitacora.nombreUsuario());
        listar();
    }

    private void listar() {
        ordenes = docs.ListarOrdenes(ABIERTAS.equals(filtro.getSelectedItem()));
        javax.swing.table.DefaultTableModel m = Ui.modelo(tabla);
        m.setRowCount(0);
        SimpleDateFormat f = new SimpleDateFormat("EEE dd/MM HH:mm", new java.util.Locale("es", "MX"));
        for (Orden o : ordenes) {
            m.addRow(new Object[]{o.getId(), f.format(o.getFechaProgramada()), o.getCliente(), o.getServicio(),
                Formato.texto(o.getTecnico()), o.getEstado()});
        }
    }

    private Orden seleccionada() {
        int f = tabla.getSelectedRow();
        if (f < 0) {
            return null;
        }
        int id = (Integer) tabla.getValueAt(f, 0);
        for (Orden o : ordenes) {
            if (o.getId() == id) {
                return o;
            }
        }
        return null;
    }

    private void buscarCliente() {
        String dni = txtDni.getText().trim();
        if (dni.isEmpty()) {
            return;
        }
        Cliente c = clientes.BuscarCliente(dni);
        if (c.getNombre() == null) {
            idCliente = 0;
            Validacion.error(this, "No hay un cliente con esa identificación. Puedes escribir sus datos a mano\n"
                    + "o registrarlo en Clientes para ligar la orden a su historial.");
            txtNombre.requestFocusInWindow();
            return;
        }
        idCliente = c.getId();
        txtNombre.setText(c.getNombre());
        txtTelefono.setText(Formato.texto(c.getTelefono()));
        txtDireccion.setText(Formato.texto(c.getDireccion()));
        cbxServicio.requestFocusInWindow();
    }

    private void limpiar() {
        txtId.setText("");
        txtDni.setText("");
        txtNombre.setText("");
        txtTelefono.setText("");
        txtDireccion.setText("");
        txtNotas.setText("");
        idCliente = 0;
        Calendar c = Calendar.getInstance();
        c.add(Calendar.HOUR_OF_DAY, 1);
        fecha.setDate(c.getTime());
        cbxHora.setSelectedItem(String.format("%02d:00", Math.max(7, Math.min(21, c.get(Calendar.HOUR_OF_DAY)))));
        if (cbxServicio.getItemCount() > 0) {
            cbxServicio.setSelectedIndex(0);
            txtPrecio.setText(String.format(java.util.Locale.US, "%.2f", listaServicios.get(0).getPrecio()));
        } else {
            txtPrecio.setText("");
        }
        tabla.clearSelection();
    }

    private void cargar(Orden o) {
        txtId.setText(String.valueOf(o.getId()));
        idCliente = o.getIdCliente();
        Cliente c = idCliente > 0 ? clientes.BuscarPorId(idCliente) : null;
        txtDni.setText(c == null || c.getDni() == null ? "" : c.getDni());
        txtNombre.setText(o.getCliente());
        txtTelefono.setText(Formato.texto(o.getTelefono()));
        txtDireccion.setText(Formato.texto(o.getDireccion()));
        for (int i = 0; i < listaServicios.size(); i++) {
            if (listaServicios.get(i).getCodigo().equals(o.getCodigoServicio())) {
                cbxServicio.setSelectedIndex(i);
            }
        }
        txtPrecio.setText(String.format(java.util.Locale.US, "%.2f", o.getPrecio()));
        fecha.setDate(o.getFechaProgramada());
        cbxHora.setSelectedItem(new SimpleDateFormat("HH:mm").format(o.getFechaProgramada()));
        cbxTecnico.setSelectedItem(o.getTecnico());
        txtNotas.setText(Formato.texto(o.getNotas()));
    }

    private Orden leerFormulario() {
        if (txtNombre.getText().trim().isEmpty()) {
            Validacion.error(this, "Escribe el nombre del cliente (o busca su identificación y presiona Enter).");
            txtNombre.requestFocusInWindow();
            return null;
        }
        if (txtDireccion.getText().trim().isEmpty()) {
            Validacion.error(this, "Escribe la dirección donde se hará el servicio.");
            txtDireccion.requestFocusInWindow();
            return null;
        }
        int i = cbxServicio.getSelectedIndex();
        if (i < 0) {
            Validacion.error(this, "Elige el servicio (si no existe, regístralo en Servicios).");
            return null;
        }
        Double precio = Ui.leer(txtPrecio);
        if (precio == null || precio < 0) {
            Validacion.error(this, "Escribe el precio del servicio.");
            txtPrecio.requestFocusInWindow();
            return null;
        }
        if (fecha.getDate() == null) {
            Validacion.error(this, "Elige la fecha del servicio.");
            return null;
        }
        Calendar c = Calendar.getInstance();
        c.setTime(fecha.getDate());
        String[] hm = String.valueOf(cbxHora.getSelectedItem()).split(":");
        c.set(Calendar.HOUR_OF_DAY, Integer.parseInt(hm[0]));
        c.set(Calendar.MINUTE, Integer.parseInt(hm[1]));
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);

        Orden o = new Orden();
        o.setId(txtId.getText().isEmpty() ? 0 : Integer.parseInt(txtId.getText()));
        o.setIdCliente(idCliente);
        o.setCliente(txtNombre.getText().trim());
        o.setTelefono(txtTelefono.getText().trim());
        o.setDireccion(txtDireccion.getText().trim());
        o.setCodigoServicio(listaServicios.get(i).getCodigo());
        o.setServicio(listaServicios.get(i).getNombre());
        o.setPrecio(precio);
        o.setFechaProgramada(c.getTime());
        o.setTecnico(cbxTecnico.getSelectedItem() == null ? null : cbxTecnico.getSelectedItem().toString());
        o.setNotas(txtNotas.getText().trim());
        o.setCreadaPor(Bitacora.nombreUsuario());
        return o;
    }

    private void guardar(boolean actualizar) {
        if (actualizar && txtId.getText().isEmpty()) {
            Validacion.error(this, "Selecciona una orden de la tabla.");
            return;
        }
        if (!actualizar) {
            txtId.setText("");
        }
        Orden o = leerFormulario();
        if (o == null) {
            return;
        }
        if (!actualizar && o.getFechaProgramada().before(new Date())
                && !Validacion.confirmar(this, "La fecha y hora ya pasaron. ¿Guardar la orden de todos modos?")) {
            return;
        }
        try {
            String cuando = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(o.getFechaProgramada());
            if (actualizar) {
                docs.ModificarOrden(o);
                Bitacora.registrar("Orden modificada", "Orden N.º " + o.getId() + ": " + o.getServicio() + " · " + cuando);
            } else {
                docs.GuardarOrden(o);
                Bitacora.registrar("Orden de servicio", "Orden N.º " + o.getId() + ": " + o.getServicio() + " para "
                        + o.getCliente() + " · " + cuando + " · " + Formato.texto(o.getTecnico()));
            }
            limpiar();
            listar();
            Validacion.exito(this, actualizar ? "Orden actualizada." : "Orden N.º " + o.getId() + " programada para el " + cuando + ".");
        } catch (SQLException e) {
            Validacion.errorBD(this, "guardar la orden", e);
        }
    }

    private void cambiarEstado(String estado) {
        Orden o = seleccionada();
        if (o == null) {
            Validacion.error(this, "Selecciona una orden de la tabla.");
            return;
        }
        if (!o.estaAbierta()) {
            Validacion.error(this, "La orden ya está " + o.getEstado().toLowerCase() + ".");
            return;
        }
        if (Orden.CANCELADA.equals(estado) && !Validacion.confirmar(this, "¿Cancelar la orden N.º " + o.getId() + "?")) {
            return;
        }
        try {
            docs.CambiarEstadoOrden(o.getId(), estado, 0);
            Bitacora.registrar("Orden " + estado.toLowerCase(), "Orden N.º " + o.getId() + ": " + o.getServicio());
            limpiar();
            listar();
        } catch (SQLException e) {
            Validacion.errorBD(this, "cambiar el estado de la orden", e);
        }
    }

    private void cobrar() {
        Orden o = seleccionada();
        if (o == null) {
            Validacion.error(this, "Selecciona una orden de la tabla.");
            return;
        }
        if (!o.estaAbierta()) {
            Validacion.error(this, "La orden ya está " + o.getEstado().toLowerCase() + ".");
            return;
        }
        Detalle d = new Detalle();
        d.setCod_pro(o.getCodigoServicio());
        d.setDescripcion(o.getServicio());
        d.setCantidad(1);
        d.setPrecio(o.getPrecio());
        Cliente c = o.getIdCliente() > 0 ? clientes.BuscarPorId(o.getIdCliente()) : null;
        nav.cargarEnVenta(c == null ? null : c.getDni(), o.getCliente(), Collections.singletonList(d), Navegador.ORDEN, o.getId());
    }
}

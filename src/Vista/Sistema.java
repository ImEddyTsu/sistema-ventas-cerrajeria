/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Vista;

import Modelo.Cliente;
import Modelo.ClienteDAO;
import Modelo.Config;
import Modelo.Detalle;
import Modelo.Eventos;
import Modelo.Productos;
import Modelo.ProductosDAO;
import Modelo.Proveedor;
import Modelo.ProveedorDAO;
import Modelo.Venta;
import Modelo.VentaDAO;
import Modelo.Formato;
import Modelo.Servicio;
import Modelo.ServicioDAO;
import Modelo.UsuarioDAO;
import Modelo.login;
import Modelo.Bitacora;
import Modelo.Cotizacion;
import Modelo.DocumentosDAO;
import Modelo.Orden;
import Modelo.Pago;
import Modelo.Respaldo;
import Reportes.ComprobantePDF;
import java.sql.SQLException;
import Reportes.Excel;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.Desktop;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.jdesktop.swingx.autocomplete.AutoCompleteDecorator;

/**
 *
 * @author omarc
 */
public class Sistema extends javax.swing.JFrame implements Navegador {

    Cliente cl = new Cliente();
    ClienteDAO Client = new ClienteDAO();
    Proveedor pr = new Proveedor();
    ProveedorDAO PrDao = new ProveedorDAO();
    Productos pro = new Productos(); 
    VentaDAO Vdao = new VentaDAO();
    ProductosDAO prodao = new ProductosDAO();
    Config conf = new Config();
    Eventos event = new Eventos();
    double  Totalpagar = 0.00;
    /** Usuario que inicio sesion (se guarda como vendedor en cada venta). */
    private final login usuario;
    private final PanelInicio panelInicio = new PanelInicio();
    ServicioDAO servDao = new ServicioDAO();
    /** true cuando el codigo buscado en Nueva venta es un servicio (no lleva stock). */
    private boolean ventaEsServicio;
    
    /**
     * Creates new form Sistema
     */
    public Sistema() {
        this(null);
    }

    public Sistema(login usuario) {
        this.usuario = usuario;
        Bitacora.iniciarSesion(usuario);
        initComponents();
        this.setLocationRelativeTo(null);
        txtIdCliente.setVisible(false);
        txtIdVentas.setVisible(false);
        txtIdPro.setVisible(false);
        txtIdProveedor.setVisible(false);
        txtIdProducto.setVisible(false);
        AutoCompleteDecorator.decorate(cbxProveedoorPro);
        prodao.ConsultarProveedor(cbxProveedoorPro);
        txtIdConfig.setVisible(false);
        ListarConfig();
        aplicarDiseno();
    }

    public void ListarCliente() {
        DefaultTableModel m = (DefaultTableModel) TableCliente.getModel();
        m.setRowCount(0);
        for (Cliente c : Client.ListarCliente()) {
            m.addRow(new Object[]{c.getId(), c.getDni(), c.getNombre(), c.getTelefono(), c.getDireccion(), c.getRazon()});
        }
    }

    public void ListarProveedor() {
        DefaultTableModel m = (DefaultTableModel) TableProveedor.getModel();
        m.setRowCount(0);
        for (Proveedor p : PrDao.ListarProveedor()) {
            m.addRow(new Object[]{p.getId(), p.getRuc(), p.getNombre(), p.getTelefono(), p.getDireccion(), p.getRazon()});
        }
    }

    public void ListarProductos() {
        DefaultTableModel m = (DefaultTableModel) TableProducto.getModel();
        m.setRowCount(0);
        for (Productos p : prodao.ListarProductos()) {
            m.addRow(new Object[]{p.getId(), p.getCodigo(), p.getNombre(), p.getProveedor(), p.getStock(), p.getPrecio()});
        }
    }
    
    public void ListarConfig(){
            conf = prodao.BuscarDatos();
            txtIdConfig.setText(""+conf.getId());
            txtRucConfig.setText(""+conf.getRuc());
            txtNombreConfig.setText(""+conf.getNombre());
            txtTelefonoConfig.setText(""+conf.getTelefono());
            txtDireccionConfig.setText(""+conf.getDireccion());
            txtRazonConfig.setText(""+conf.getRazon());
            txtIvaConfig.setText(numeroConfig(conf.getIvaPorcentaje()));
            chkPreciosConIva.setSelected(conf.isPreciosConIva());
            txtComDebitoConfig.setText(numeroConfig(conf.getComisionDebito()));
            txtComCreditoConfig.setText(numeroConfig(conf.getComisionCredito()));
            cbxFormatoConfig.setSelectedItem(Config.TICKET.equals(conf.getFormatoComprobante()) ? Config.TICKET : Config.CARTA);
    }

    private static String numeroConfig(double v) {
        return java.math.BigDecimal.valueOf(v).setScale(2, java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }
    
    public void ListarVentas() {
        DefaultTableModel m = (DefaultTableModel) TableVentas.getModel();
        m.setRowCount(0);
        Date desde = fechaDesde == null ? null : fechaDesde.getDate();
        Date hasta = fechaHasta == null ? null : fechaHasta.getDate();
        SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        for (Venta vt : Vdao.ListarVentas(desde, hasta)) {
            String formas = vt.getFormas() == null || vt.getFormas().isEmpty()
                    ? (Venta.CREDITO.equals(vt.getEstado()) ? "A crédito" : "—") : vt.getFormas();
            m.addRow(new Object[]{vt.getId(), vt.getFecha() == null ? "" : f.format(vt.getFecha()),
                vt.getCliente(), vt.getVendedor(), formas, vt.getEstado(), vt.getTotal()});
        }
        txtIdVentas.setText("");
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        btnNuevaVenta = new javax.swing.JButton();
        btnClientes = new javax.swing.JButton();
        btnProovedor = new javax.swing.JButton();
        btnProductos = new javax.swing.JButton();
        btnVentas = new javax.swing.JButton();
        btnConfig = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        LabelVendedor = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel6 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        txtRucProveedor = new javax.swing.JTextField();
        txtNombreProveedor = new javax.swing.JTextField();
        txtTelefonoProveedor = new javax.swing.JTextField();
        txtDireccionProveedor = new javax.swing.JTextField();
        txtRazonSocialProveedor = new javax.swing.JTextField();
        btnGuardarProveedoor = new javax.swing.JButton();
        btnEditarProveedoor = new javax.swing.JButton();
        btnEliminarProveedor = new javax.swing.JButton();
        btnNuevoProveedoor = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        TableProveedor = new javax.swing.JTable();
        txtIdProveedor = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        txtRucConfig = new javax.swing.JTextField();
        txtNombreConfig = new javax.swing.JTextField();
        txtTelefonoConfig = new javax.swing.JTextField();
        txtDireccionConfig = new javax.swing.JTextField();
        txtRazonConfig = new javax.swing.JTextField();
        btnActualizarConfig = new javax.swing.JButton();
        jLabel32 = new javax.swing.JLabel();
        txtIdConfig = new javax.swing.JTextField();
        jPanel7 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        txtIdentificacionCliente = new javax.swing.JTextField();
        txtNombre = new javax.swing.JTextField();
        txtTelefonoCliente = new javax.swing.JTextField();
        txtDireccion = new javax.swing.JTextField();
        txtRazonSocialCliente = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        TableCliente = new javax.swing.JTable();
        btnGuardarCliente = new javax.swing.JButton();
        btnEditarCliente = new javax.swing.JButton();
        btnEliminarCliente = new javax.swing.JButton();
        btnNuevoCliente = new javax.swing.JButton();
        txtIdCliente = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane5 = new javax.swing.JScrollPane();
        TableVentas = new javax.swing.JTable();
        btnPdfVentas = new javax.swing.JButton();
        txtIdVentas = new javax.swing.JTextField();
        jPanel5 = new javax.swing.JPanel();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        txtCodigoPro = new javax.swing.JTextField();
        txtDescripcionPro = new javax.swing.JTextField();
        txtCantidadPro = new javax.swing.JTextField();
        txtPrecioPro = new javax.swing.JTextField();
        jScrollPane4 = new javax.swing.JScrollPane();
        TableProducto = new javax.swing.JTable();
        btnGuardarPro = new javax.swing.JButton();
        btnEditarPro = new javax.swing.JButton();
        btnNuevoPro = new javax.swing.JButton();
        btnExcelPro = new javax.swing.JButton();
        cbxProveedoorPro = new javax.swing.JComboBox<>();
        btnEliminarPro = new javax.swing.JButton();
        txtIdPro = new javax.swing.JTextField();
        jPanel8 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        btnEliminarVenta = new javax.swing.JButton();
        txtCodigoVentas = new javax.swing.JTextField();
        txtDescripcion = new javax.swing.JTextField();
        txtCantidadVenta = new javax.swing.JTextField();
        txtPrecioVenta = new javax.swing.JTextField();
        txtStockDisponibleVenta = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        TableVenta = new javax.swing.JTable();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        txtIdentificacionVenta = new javax.swing.JTextField();
        txtNombreCliente = new javax.swing.JTextField();
        btnGenerarVenta = new javax.swing.JButton();
        jLabel10 = new javax.swing.JLabel();
        LabelTotal = new javax.swing.JLabel();
        txtIdProducto = new javax.swing.JTextField();
        txtTelefonoCV = new javax.swing.JTextField();
        txtDireccionCV = new javax.swing.JTextField();
        txtRazonCV = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(37, 99, 235));

        btnNuevaVenta.setBackground(new java.awt.Color(22, 78, 99));
        btnNuevaVenta.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevaVenta.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/Nventa_1.png"))); // NOI18N
        btnNuevaVenta.setText("Nueva Venta");
        btnNuevaVenta.setBorderPainted(false);
        btnNuevaVenta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevaVentaActionPerformed(evt);
            }
        });

        btnClientes.setBackground(new java.awt.Color(22, 78, 99));
        btnClientes.setForeground(new java.awt.Color(255, 255, 255));
        btnClientes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/clientes.png"))); // NOI18N
        btnClientes.setText("Clientes");
        btnClientes.setBorderPainted(false);
        btnClientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClientesActionPerformed(evt);
            }
        });

        btnProovedor.setBackground(new java.awt.Color(22, 78, 99));
        btnProovedor.setForeground(new java.awt.Color(255, 255, 255));
        btnProovedor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/proveedor_1.png"))); // NOI18N
        btnProovedor.setText("Proovedor");
        btnProovedor.setBorderPainted(false);
        btnProovedor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProovedorActionPerformed(evt);
            }
        });

        btnProductos.setBackground(new java.awt.Color(22, 78, 99));
        btnProductos.setForeground(new java.awt.Color(255, 255, 255));
        btnProductos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/producto_1.png"))); // NOI18N
        btnProductos.setText("Productos");
        btnProductos.setBorderPainted(false);
        btnProductos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProductosActionPerformed(evt);
            }
        });

        btnVentas.setBackground(new java.awt.Color(22, 78, 99));
        btnVentas.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        btnVentas.setForeground(new java.awt.Color(255, 255, 255));
        btnVentas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/reporte_1.png"))); // NOI18N
        btnVentas.setText("Ventas");
        btnVentas.setBorderPainted(false);
        btnVentas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVentasActionPerformed(evt);
            }
        });

        btnConfig.setBackground(new java.awt.Color(22, 78, 99));
        btnConfig.setForeground(new java.awt.Color(255, 255, 255));
        btnConfig.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/Configuracion.png"))); // NOI18N
        btnConfig.setText("Config");
        btnConfig.setBorderPainted(false);
        btnConfig.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConfigActionPerformed(evt);
            }
        });

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/Imageninicio (1).png"))); // NOI18N

        LabelVendedor.setText("Cerrajeria Cazares");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(btnNuevaVenta, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnClientes, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnProovedor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnProductos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnConfig, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(LabelVendedor)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addComponent(btnVentas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(59, 59, 59)
                .addComponent(LabelVendedor, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnNuevaVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(39, 39, 39)
                .addComponent(btnVentas, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(36, 36, 36)
                .addComponent(btnProovedor, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(38, 38, 38)
                .addComponent(btnProductos, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(44, 44, 44)
                .addComponent(btnClientes, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(39, 39, 39)
                .addComponent(btnConfig, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(79, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 150, 750));

        jPanel2.setBackground(new java.awt.Color(30, 64, 175));

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("SISTEMA DE VENTAS");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(200, 200, 200)
                .addComponent(jLabel1)
                .addContainerGap(227, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(49, 49, 49)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 0, 930, 120));

        jTabbedPane1.setBackground(new java.awt.Color(204, 204, 204));
        jTabbedPane1.setForeground(new java.awt.Color(55, 65, 81));
        jTabbedPane1.setTabPlacement(javax.swing.JTabbedPane.RIGHT);
        jTabbedPane1.setFont(new java.awt.Font("Tahoma", 0, 8)); // NOI18N

        jPanel6.setBackground(new java.awt.Color(204, 204, 204));

        jLabel17.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel17.setText("RUC:");

        jLabel18.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel18.setText("NOMBRE:");

        jLabel19.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel19.setText("TELEFONO:");

        jLabel20.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel20.setText("DIRECCION:");

        jLabel21.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel21.setText("RAZON SOCIAL:");

        btnGuardarProveedoor.setBackground(new java.awt.Color(204, 204, 204));
        btnGuardarProveedoor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/Guardar_1.png"))); // NOI18N
        btnGuardarProveedoor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarProveedoorActionPerformed(evt);
            }
        });

        btnEditarProveedoor.setBackground(new java.awt.Color(204, 204, 204));
        btnEditarProveedoor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/editar_1.png"))); // NOI18N
        btnEditarProveedoor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarProveedoorActionPerformed(evt);
            }
        });

        btnEliminarProveedor.setBackground(new java.awt.Color(204, 204, 204));
        btnEliminarProveedor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/borrar_1.png"))); // NOI18N
        btnEliminarProveedor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarProveedorActionPerformed(evt);
            }
        });

        btnNuevoProveedoor.setBackground(new java.awt.Color(204, 204, 204));
        btnNuevoProveedoor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/nuevo_1.png"))); // NOI18N
        btnNuevoProveedoor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoProveedoorActionPerformed(evt);
            }
        });

        TableProveedor.setBackground(new java.awt.Color(51, 51, 51));
        TableProveedor.setForeground(new java.awt.Color(255, 255, 51));
        TableProveedor.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "RUC", "NOMBRE", "TELEFONO", "DIRECCION", "RAZON"
            }
        ));
        TableProveedor.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                TableProveedorMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(TableProveedor);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel17)
                            .addComponent(jLabel18)
                            .addComponent(jLabel19)
                            .addComponent(jLabel20)
                            .addComponent(jLabel21)))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(52, 52, 52)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnEliminarProveedor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnGuardarProveedoor, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(28, 28, 28)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(txtRucProveedor, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtNombreProveedor, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtTelefonoProveedor, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtDireccionProveedor, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtRazonSocialProveedor, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 104, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtIdProveedor, javax.swing.GroupLayout.PREFERRED_SIZE, 17, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnEditarProveedoor, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 87, Short.MAX_VALUE)
                            .addComponent(btnNuevoProveedoor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(84, 84, 84)))
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 510, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(53, 53, 53)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel17)
                    .addComponent(txtRucProveedor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtIdProveedor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel18)
                    .addComponent(txtNombreProveedor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(txtTelefonoProveedor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20)
                    .addComponent(txtDireccionProveedor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel21)
                    .addComponent(txtRazonSocialProveedor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(34, 34, 34)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnGuardarProveedoor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnEditarProveedoor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEliminarProveedor, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNuevoProveedoor, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 580, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Proovedor", jPanel6);

        jPanel3.setBackground(new java.awt.Color(204, 204, 204));
        jPanel3.setForeground(new java.awt.Color(30, 64, 175));

        jLabel27.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(55, 65, 81));
        jLabel27.setText("RUC");

        jLabel28.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(55, 65, 81));
        jLabel28.setText("NOMBRE");

        jLabel29.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(55, 65, 81));
        jLabel29.setText("TELEFONO");

        jLabel30.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(55, 65, 81));
        jLabel30.setText("DIRECCION");

        jLabel31.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel31.setForeground(new java.awt.Color(55, 65, 81));
        jLabel31.setText("RAZON SOCIAL");

        txtRucConfig.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtRucConfigActionPerformed(evt);
            }
        });

        btnActualizarConfig.setText("ACTUALIZAR");
        btnActualizarConfig.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarConfigActionPerformed(evt);
            }
        });

        jLabel32.setBackground(new java.awt.Color(102, 102, 102));
        jLabel32.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(55, 65, 81));
        jLabel32.setText("DATOS DE LA EMPRESA");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(94, 94, 94)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel30)
                                    .addComponent(txtDireccionConfig, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(328, 328, 328)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtTelefonoConfig, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel29)))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(327, 327, 327)
                                .addComponent(btnActualizarConfig))
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(jPanel3Layout.createSequentialGroup()
                                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel27)
                                        .addComponent(txtRucConfig, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGap(69, 69, 69)
                                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel28)
                                        .addComponent(txtNombreConfig, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel31)
                                    .addComponent(txtRazonConfig, javax.swing.GroupLayout.PREFERRED_SIZE, 194, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel32)
                                .addGap(94, 94, 94))))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(38, 38, 38)
                        .addComponent(txtIdConfig, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(108, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(76, 76, 76)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel32)
                    .addComponent(txtIdConfig, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(55, 55, 55)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel27)
                    .addComponent(jLabel28))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtRucConfig, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNombreConfig, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(19, 19, 19)
                .addComponent(jLabel29)
                .addGap(18, 18, 18)
                .addComponent(txtTelefonoConfig, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel30)
                    .addComponent(jLabel31))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtDireccionConfig, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtRazonConfig, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(36, 36, 36)
                .addComponent(btnActualizarConfig)
                .addContainerGap(217, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Configuracion", jPanel3);

        jPanel7.setBackground(new java.awt.Color(204, 204, 204));

        jLabel12.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel12.setText("Identificacion:");

        jLabel13.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel13.setText("Nombre:");

        jLabel14.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel14.setText("Telefono:");

        jLabel15.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel15.setText("Direccion:");

        jLabel16.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel16.setText("Razon Social:");

        TableCliente.setBackground(new java.awt.Color(51, 51, 51));
        TableCliente.setForeground(new java.awt.Color(255, 255, 51));
        TableCliente.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "IDENTIFICACION", "NOMBRE", "TELEFONO", "DIRECCION", "RAZON SOCIAL"
            }
        ));
        TableCliente.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                TableClienteMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(TableCliente);

        btnGuardarCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/Guardar_1.png"))); // NOI18N
        btnGuardarCliente.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnGuardarCliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarClienteActionPerformed(evt);
            }
        });

        btnEditarCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/editar_1.png"))); // NOI18N
        btnEditarCliente.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEditarCliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarClienteActionPerformed(evt);
            }
        });

        btnEliminarCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/borrar_1.png"))); // NOI18N
        btnEliminarCliente.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEliminarCliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarClienteActionPerformed(evt);
            }
        });

        btnNuevoCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/nuevo_1.png"))); // NOI18N
        btnNuevoCliente.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnNuevoCliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoClienteActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGap(53, 53, 53)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnEliminarCliente, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnGuardarCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnEditarCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnNuevoCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel12)
                            .addComponent(jLabel13)
                            .addComponent(jLabel14)
                            .addComponent(jLabel15)
                            .addComponent(jLabel16))
                        .addGap(30, 30, 30)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtIdentificacionCliente)
                            .addComponent(txtNombre)
                            .addComponent(txtTelefonoCliente)
                            .addComponent(txtDireccion)
                            .addComponent(txtRazonSocialCliente, javax.swing.GroupLayout.DEFAULT_SIZE, 112, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtIdCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 568, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(95, 95, 95)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(txtIdentificacionCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtIdCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(txtTelefonoCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(txtDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16)
                    .addComponent(txtRazonSocialCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(34, 34, 34)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnEditarCliente, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnGuardarCliente, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnEliminarCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNuevoCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 625, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Clientes", jPanel7);

        jPanel4.setBackground(new java.awt.Color(204, 204, 204));

        TableVentas.setBackground(new java.awt.Color(51, 51, 51));
        TableVentas.setForeground(new java.awt.Color(255, 255, 51));
        TableVentas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "CLIENTE", "VENDEDOR", "TOTAL"
            }
        ));
        TableVentas.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                TableVentasMouseClicked(evt);
            }
        });
        jScrollPane5.setViewportView(TableVentas);

        btnPdfVentas.setText("PDF");
        btnPdfVentas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPdfVentasActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(72, 72, 72)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(btnPdfVentas)
                        .addGap(38, 38, 38)
                        .addComponent(txtIdVentas, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 790, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPdfVentas)
                    .addComponent(txtIdVentas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(121, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Ventas", jPanel4);

        jPanel5.setBackground(new java.awt.Color(204, 204, 204));
        jPanel5.setForeground(new java.awt.Color(55, 65, 81));

        jLabel22.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(55, 65, 81));
        jLabel22.setText("Codigo:");

        jLabel23.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(55, 65, 81));
        jLabel23.setText("Descripcion:");

        jLabel24.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(55, 65, 81));
        jLabel24.setText("Cantidad:");

        jLabel25.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(55, 65, 81));
        jLabel25.setText("Precio:");

        jLabel26.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(55, 65, 81));
        jLabel26.setText("Proveedoor:");

        txtPrecioPro.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtPrecioProKeyTyped(evt);
            }
        });

        TableProducto.setBackground(new java.awt.Color(51, 51, 51));
        TableProducto.setForeground(new java.awt.Color(255, 255, 51));
        TableProducto.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "CODIGO", "DESCRIPCION", "PROVEEDOR", "CANTIDAD", "PRECIO"
            }
        ));
        TableProducto.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                TableProductoMouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(TableProducto);
        if (TableProducto.getColumnModel().getColumnCount() > 0) {
            TableProducto.getColumnModel().getColumn(0).setPreferredWidth(20);
        }

        btnGuardarPro.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/Guardar_1.png"))); // NOI18N
        btnGuardarPro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarProActionPerformed(evt);
            }
        });

        btnEditarPro.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/editar_1.png"))); // NOI18N
        btnEditarPro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarProActionPerformed(evt);
            }
        });

        btnNuevoPro.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/producto_1.png"))); // NOI18N
        btnNuevoPro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoProActionPerformed(evt);
            }
        });

        btnExcelPro.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/Excel_1.png"))); // NOI18N
        btnExcelPro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExcelProActionPerformed(evt);
            }
        });

        btnEliminarPro.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/borrar_1.png"))); // NOI18N
        btnEliminarPro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarProActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(jLabel26)
                                .addComponent(jLabel25, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel24, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel23, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel22, javax.swing.GroupLayout.Alignment.LEADING))
                            .addComponent(btnGuardarPro, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addComponent(btnNuevoPro, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cbxProveedoorPro, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(13, 13, 13)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtCodigoPro, javax.swing.GroupLayout.DEFAULT_SIZE, 83, Short.MAX_VALUE)
                                    .addComponent(txtDescripcionPro)
                                    .addComponent(txtCantidadPro)
                                    .addComponent(txtPrecioPro))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtIdPro, javax.swing.GroupLayout.PREFERRED_SIZE, 15, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnEliminarPro, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(btnExcelPro, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                                .addComponent(btnEditarPro, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 71, Short.MAX_VALUE)))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 587, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(83, 83, 83)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel22)
                            .addComponent(txtCodigoPro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtIdPro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel23)
                            .addComponent(txtDescripcionPro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel24)
                            .addComponent(txtCantidadPro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel25)
                            .addComponent(txtPrecioPro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel26)
                            .addComponent(cbxProveedoorPro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(30, 30, 30)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnEliminarPro, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnEditarPro, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnGuardarPro, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnNuevoPro, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnExcelPro, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 542, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(34, 34, 34))
        );

        jTabbedPane1.addTab("Productos", jPanel5);

        jPanel8.setBackground(new java.awt.Color(204, 204, 204));

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(55, 65, 81));
        jLabel3.setText("Codigo");

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(55, 65, 81));
        jLabel4.setText("Descripcion");

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(55, 65, 81));
        jLabel5.setText("Cantidad");

        jLabel6.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(55, 65, 81));
        jLabel6.setText("Precio");

        jLabel7.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(55, 65, 81));
        jLabel7.setText("Stock Disponible");

        btnEliminarVenta.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        btnEliminarVenta.setText("Eliminar");
        btnEliminarVenta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarVentaActionPerformed(evt);
            }
        });

        txtCodigoVentas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCodigoVentasKeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtCodigoVentasKeyTyped(evt);
            }
        });

        txtDescripcion.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescripcionKeyTyped(evt);
            }
        });

        txtCantidadVenta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCantidadVentaActionPerformed(evt);
            }
        });
        txtCantidadVenta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCantidadVentaKeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtCantidadVentaKeyTyped(evt);
            }
        });

        TableVenta.setBackground(new java.awt.Color(51, 51, 51));
        TableVenta.setForeground(new java.awt.Color(255, 255, 51));
        TableVenta.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "CODIGO", "DESCRIPCION", "CANTIDAD", "PRECIO", "TOTAL"
            }
        ));
        jScrollPane1.setViewportView(TableVenta);

        jLabel8.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(55, 65, 81));
        jLabel8.setText("IDENTIFACION");

        jLabel9.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(55, 65, 81));
        jLabel9.setText("NOMBRE");

        txtIdentificacionVenta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtIdentificacionVentaKeyPressed(evt);
            }
        });

        btnGenerarVenta.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/impresora (1).png"))); // NOI18N
        btnGenerarVenta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGenerarVentaActionPerformed(evt);
            }
        });

        jLabel10.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(55, 65, 81));
        jLabel10.setText("Total A Pagar");

        LabelTotal.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        LabelTotal.setForeground(new java.awt.Color(55, 65, 81));
        LabelTotal.setText("*****");

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtCodigoVentas, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtDescripcion)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(0, 312, Short.MAX_VALUE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(txtCantidadVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(36, 36, 36)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addComponent(txtPrecioVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(txtStockDisponibleVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnEliminarVenta))
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addComponent(jLabel7)
                        .addGap(18, 18, 18)
                        .addComponent(txtIdProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
            .addComponent(jScrollPane1)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addComponent(txtIdentificacionVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(39, 39, 39)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel9)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addComponent(txtNombreCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(txtTelefonoCV, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtDireccionCV, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtRazonCV, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addComponent(btnGenerarVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel10)
                .addGap(21, 21, 21)
                .addComponent(LabelTotal)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5)
                    .addComponent(jLabel6)
                    .addComponent(jLabel7)
                    .addComponent(txtIdProducto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEliminarVenta)
                    .addComponent(txtCodigoVentas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCantidadVenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPrecioVenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtStockDisponibleVenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 345, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnGenerarVenta)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel9)
                            .addComponent(jLabel8))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtNombreCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtIdentificacionVenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtTelefonoCV, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtDireccionCV, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtRazonCV, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel10)
                        .addComponent(LabelTotal)))
                .addContainerGap(60, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("N.Venta", jPanel8);

        getContentPane().add(jTabbedPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 120, 930, 630));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnGuardarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarClienteActionPerformed
        if (!llenarCliente()) {
            return;
        }
        if (Client.ExisteDni(cl.getDni(), 0)) {
            Validacion.error(this, "Ya existe un cliente con esa identificación.");
            return;
        }
        try {
            Client.RegistrarCliente(cl);
            Bitacora.registrar("Cliente registrado", cl.getNombre() + " (" + cl.getDni() + ")");
            ListarCliente();
            LimpiarCliente1();
            Validacion.exito(this, "Cliente registrado.");
        } catch (SQLException e) {
            Validacion.errorBD(this, "registrar el cliente", e);
        }
    }//GEN-LAST:event_btnGuardarClienteActionPerformed

    private void btnGuardarProveedoorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarProveedoorActionPerformed
        if (!llenarProveedor()) {
            return;
        }
        try {
            PrDao.RegistrarProveedor(pr);
            Bitacora.registrar("Proveedor registrado", pr.getNombre());
            ListarProveedor();
            LimpiarProveedor();
            prodao.ConsultarProveedor(cbxProveedoorPro);
            Validacion.exito(this, "Proveedor registrado.");
        } catch (SQLException e) {
            Validacion.errorBD(this, "registrar el proveedor", e);
        }
    }//GEN-LAST:event_btnGuardarProveedoorActionPerformed

    private void btnClientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClientesActionPerformed
        mostrar(2);
    }//GEN-LAST:event_btnClientesActionPerformed

    private void TableClienteMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TableClienteMouseClicked
        int fila = TableCliente.rowAtPoint(evt.getPoint());
        if (fila < 0) {
            return;
        }
        txtIdCliente.setText(TableCliente.getValueAt(fila, 0).toString());
        txtIdentificacionCliente.setText(Formato.texto(TableCliente.getValueAt(fila, 1)));
        txtNombre.setText(Formato.texto(TableCliente.getValueAt(fila, 2)));
        txtTelefonoCliente.setText(Formato.texto(TableCliente.getValueAt(fila, 3)));
        txtDireccion.setText(Formato.texto(TableCliente.getValueAt(fila, 4)));
        txtRazonSocialCliente.setText(Formato.texto(TableCliente.getValueAt(fila, 5)));
    }//GEN-LAST:event_TableClienteMouseClicked

    private void btnEliminarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarClienteActionPerformed
        if ("".equals(txtIdCliente.getText())) {
            Validacion.error(this, "Selecciona un cliente de la tabla.");
            return;
        }
        if (Validacion.confirmar(this, "¿Eliminar al cliente \"" + txtNombre.getText() + "\"?")) {
            try {
                Client.EliminarCliente(Integer.parseInt(txtIdCliente.getText()));
                Bitacora.registrar("Cliente eliminado", txtNombre.getText());
                ListarCliente();
                LimpiarCliente1();
            } catch (SQLException e) {
                Validacion.errorBD(this, "eliminar el cliente", e);
            }
        }
    }//GEN-LAST:event_btnEliminarClienteActionPerformed

    private void btnEditarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarClienteActionPerformed
        if ("".equals(txtIdCliente.getText())) {
            Validacion.error(this, "Selecciona un cliente de la tabla.");
            return;
        }
        if (!llenarCliente()) {
            return;
        }
        cl.setId(Integer.parseInt(txtIdCliente.getText()));
        if (Client.ExisteDni(cl.getDni(), cl.getId())) {
            Validacion.error(this, "Ya existe otro cliente con esa identificación.");
            return;
        }
        try {
            Client.ModificarCliente(cl);
            Bitacora.registrar("Cliente modificado", cl.getNombre() + " (" + cl.getDni() + ")");
            ListarCliente();
            LimpiarCliente1();
            Validacion.exito(this, "Cliente actualizado.");
        } catch (SQLException e) {
            Validacion.errorBD(this, "actualizar el cliente", e);
        }
    }//GEN-LAST:event_btnEditarClienteActionPerformed

    private void btnNuevoClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoClienteActionPerformed
        LimpiarCliente1();
    }//GEN-LAST:event_btnNuevoClienteActionPerformed

    private void btnProovedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProovedorActionPerformed
        mostrar(0);
    }//GEN-LAST:event_btnProovedorActionPerformed

    private void TableProveedorMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TableProveedorMouseClicked
        int fila = TableProveedor.rowAtPoint(evt.getPoint());
        if (fila < 0) {
            return;
        }
        txtIdProveedor.setText(TableProveedor.getValueAt(fila, 0).toString());
        txtRucProveedor.setText(Formato.texto(TableProveedor.getValueAt(fila, 1)));
        txtNombreProveedor.setText(Formato.texto(TableProveedor.getValueAt(fila, 2)));
        txtTelefonoProveedor.setText(Formato.texto(TableProveedor.getValueAt(fila, 3)));
        txtDireccionProveedor.setText(Formato.texto(TableProveedor.getValueAt(fila, 4)));
        txtRazonSocialProveedor.setText(Formato.texto(TableProveedor.getValueAt(fila, 5)));
    }//GEN-LAST:event_TableProveedorMouseClicked

    private void btnEliminarProveedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarProveedorActionPerformed
        if ("".equals(txtIdProveedor.getText())) {
            Validacion.error(this, "Selecciona un proveedor de la tabla.");
            return;
        }
        if (Validacion.confirmar(this, "¿Eliminar al proveedor \"" + txtNombreProveedor.getText() + "\"?")) {
            try {
                PrDao.EliminarProveedor(Integer.parseInt(txtIdProveedor.getText()));
                Bitacora.registrar("Proveedor eliminado", txtNombreProveedor.getText());
                ListarProveedor();
                LimpiarProveedor();
                prodao.ConsultarProveedor(cbxProveedoorPro);
            } catch (SQLException e) {
                Validacion.errorBD(this, "eliminar el proveedor", e);
            }
        }
    }//GEN-LAST:event_btnEliminarProveedorActionPerformed

    private void btnEditarProveedoorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarProveedoorActionPerformed
        if ("".equals(txtIdProveedor.getText().trim())) {
            Validacion.error(this, "Selecciona un proveedor de la tabla.");
            return;
        }
        if (!llenarProveedor()) {
            return;
        }
        pr.setId(Integer.parseInt(txtIdProveedor.getText().trim()));
        try {
            PrDao.ModificarProveedor(pr);
            Bitacora.registrar("Proveedor modificado", pr.getNombre());
            ListarProveedor();
            LimpiarProveedor();
            prodao.ConsultarProveedor(cbxProveedoorPro);
            Validacion.exito(this, "Proveedor actualizado.");
        } catch (SQLException e) {
            Validacion.errorBD(this, "actualizar el proveedor", e);
        }
    }//GEN-LAST:event_btnEditarProveedoorActionPerformed

    private void btnNuevoProveedoorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoProveedoorActionPerformed
        LimpiarProveedor();
    }//GEN-LAST:event_btnNuevoProveedoorActionPerformed

    private void btnGuardarProActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarProActionPerformed
        if (!llenarProducto()) {
            return;
        }
        if (prodao.ExisteCodigo(pro.getCodigo(), 0) || servDao.ExisteCodigo(pro.getCodigo(), 0)) {
            Validacion.error(this, "Ya existe un producto o servicio con el código " + pro.getCodigo() + ".");
            return;
        }
        try {
            prodao.RegistrarProductos(pro);
            Bitacora.registrar("Producto registrado", pro.getCodigo() + " · " + pro.getNombre() + " · stock " + pro.getStock()
                    + " · precio " + Formato.dinero(pro.getPrecio()));
            ListarProductos();
            LimpiarProductos();
            Validacion.exito(this, "Producto registrado.");
        } catch (SQLException e) {
            Validacion.errorBD(this, "registrar el producto", e);
        }
    }//GEN-LAST:event_btnGuardarProActionPerformed

    private void btnProductosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProductosActionPerformed
        mostrar(4);
    }//GEN-LAST:event_btnProductosActionPerformed

    private void btnNuevaVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevaVentaActionPerformed
        mostrar(5);
    }//GEN-LAST:event_btnNuevaVentaActionPerformed

    private void btnVentasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVentasActionPerformed
        mostrar(3);
    }//GEN-LAST:event_btnVentasActionPerformed

    private void btnEliminarProActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarProActionPerformed
        if ("".equals(txtIdPro.getText())) {
            Validacion.error(this, "Selecciona un producto de la tabla.");
            return;
        }
        if (Validacion.confirmar(this, "¿Eliminar el producto \"" + txtDescripcionPro.getText() + "\"?")) {
            try {
                prodao.EliminarProductos(Integer.parseInt(txtIdPro.getText()));
                Bitacora.registrar("Producto eliminado", txtCodigoPro.getText() + " · " + txtDescripcionPro.getText());
                ListarProductos();
                LimpiarProductos();
            } catch (SQLException e) {
                Validacion.errorBD(this, "eliminar el producto", e);
            }
        }
    }//GEN-LAST:event_btnEliminarProActionPerformed

    private void TableProductoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TableProductoMouseClicked
        int fila = TableProducto.rowAtPoint(evt.getPoint());
        if (fila < 0) {
            return;
        }
        txtIdPro.setText(TableProducto.getValueAt(fila, 0).toString());
        txtCodigoPro.setText(Formato.texto(TableProducto.getValueAt(fila, 1)));
        txtDescripcionPro.setText(Formato.texto(TableProducto.getValueAt(fila, 2)));
        cbxProveedoorPro.setSelectedItem(Formato.texto(TableProducto.getValueAt(fila, 3)));
        txtCantidadPro.setText(Formato.texto(TableProducto.getValueAt(fila, 4)));
        txtPrecioPro.setText(Formato.texto(TableProducto.getValueAt(fila, 5)));
        Productos p = prodao.BuscarPro(txtCodigoPro.getText());
        txtCostoPro.setText(p.getCosto() > 0 ? String.format(java.util.Locale.US, "%.2f", p.getCosto()) : "");
        txtBarrasPro.setText(p.getCodigoBarras() == null ? "" : p.getCodigoBarras());
    }//GEN-LAST:event_TableProductoMouseClicked

    private void btnEditarProActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarProActionPerformed
        if ("".equals(txtIdPro.getText().trim())) {
            Validacion.error(this, "Selecciona un producto de la tabla.");
            return;
        }
        if (!llenarProducto()) {
            return;
        }
        pro.setId(Integer.parseInt(txtIdPro.getText().trim()));
        if (prodao.ExisteCodigo(pro.getCodigo(), pro.getId()) || servDao.ExisteCodigo(pro.getCodigo(), 0)) {
            Validacion.error(this, "Ya existe otro producto o servicio con el código " + pro.getCodigo() + ".");
            return;
        }
        try {
            prodao.ModificarProductos(pro);
            Bitacora.registrar("Producto modificado", pro.getCodigo() + " · " + pro.getNombre() + " · stock " + pro.getStock()
                    + " · precio " + Formato.dinero(pro.getPrecio()) + " · costo " + Formato.dinero(pro.getCosto()));
            ListarProductos();
            LimpiarProductos();
            Validacion.exito(this, "Producto actualizado.");
        } catch (SQLException e) {
            Validacion.errorBD(this, "actualizar el producto", e);
        }
    }//GEN-LAST:event_btnEditarProActionPerformed

    private void btnNuevoProActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoProActionPerformed
        LimpiarProductos();
    }//GEN-LAST:event_btnNuevoProActionPerformed

    private void btnExcelProActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExcelProActionPerformed
        Excel.reporte();
        
    }//GEN-LAST:event_btnExcelProActionPerformed

    private void txtCodigoVentasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoVentasKeyPressed
        if (evt.getKeyCode() != KeyEvent.VK_ENTER) {
            return;
        }
        buscarEnVenta(txtCodigoVentas.getText().trim());
    }//GEN-LAST:event_txtCodigoVentasKeyPressed

    private void txtCantidadVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCantidadVentaActionPerformed
    }//GEN-LAST:event_txtCantidadVentaActionPerformed

    private void txtCantidadVentaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantidadVentaKeyPressed
        if (evt.getKeyCode() != KeyEvent.VK_ENTER) {
            return;
        }
        if (txtDescripcion.getText().isEmpty()) {
            Validacion.error(this, "Primero busca un producto o servicio por su código (escribe el código y presiona Enter).");
            txtCodigoVentas.requestFocus();
            return;
        }
        Integer cant = Validacion.entero(this, txtCantidadVenta, "Cantidad", 1);
        if (cant == null) {
            return;
        }
        Double precio = Validacion.decimal(this, txtPrecioVenta, "Precio", 0);
        if (precio == null) {
            return;
        }
        String cod = txtCodigoVentas.getText().trim();
        // Los servicios no tienen limite de cantidad
        int stock = ventaEsServicio ? Integer.MAX_VALUE : Integer.parseInt(txtStockDisponibleVenta.getText());
        DefaultTableModel tmp = (DefaultTableModel) TableVenta.getModel();

        // Si el producto ya esta en la venta, se suma la cantidad
        for (int i = 0; i < tmp.getRowCount(); i++) {
            if (cod.equals(String.valueOf(tmp.getValueAt(i, 0)))) {
                int nueva = Integer.parseInt(tmp.getValueAt(i, 2).toString()) + cant;
                if (nueva > stock) {
                    Validacion.error(this, "Stock insuficiente: solo hay " + stock + " piezas.");
                    return;
                }
                tmp.setValueAt(nueva, i, 2);
                tmp.setValueAt(nueva * precio, i, 4);
                TotalPagar();
                LimpiarVenta();
                txtCodigoVentas.requestFocus();
                return;
            }
        }
        if (cant > stock) {
            Validacion.error(this, "Stock insuficiente: solo hay " + stock + " piezas.");
            return;
        }
        tmp.addRow(new Object[]{cod, txtDescripcion.getText(), cant, precio, cant * precio});
        TotalPagar();
        LimpiarVenta();
        txtCodigoVentas.requestFocus();
    }//GEN-LAST:event_txtCantidadVentaKeyPressed

    private void btnEliminarVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarVentaActionPerformed
        int fila = TableVenta.getSelectedRow();
        if (fila < 0) {
            Validacion.error(this, "Selecciona en la tabla la fila que quieres quitar.");
            return;
        }
        ((DefaultTableModel) TableVenta.getModel()).removeRow(fila);
        TotalPagar();
        txtCodigoVentas.requestFocus();
    }//GEN-LAST:event_btnEliminarVentaActionPerformed

    private void txtIdentificacionVentaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtIdentificacionVentaKeyPressed
        if (evt.getKeyCode() != KeyEvent.VK_ENTER) {
            return;
        }
        String dni = txtIdentificacionVenta.getText().trim();
        if (dni.isEmpty()) {
            return;
        }
        Cliente encontrado = Client.BuscarCliente(dni);
        if (encontrado.getNombre() != null) {
            ponerCliente(encontrado);
        } else {
            LimpiarClienteventa();
            Validacion.error(this, "No existe un cliente con la identificación " + dni + ".\n"
                    + "Regístralo primero en la sección Clientes.");
        }
    }//GEN-LAST:event_txtIdentificacionVentaKeyPressed

    private void btnGenerarVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerarVentaActionPerformed
        if (TableVenta.getRowCount() == 0) {
            Validacion.error(this, "No hay productos ni servicios en la venta.");
            return;
        }
        // Sin cliente: venta de mostrador a "Publico en general"
        if ("".equals(txtNombreCliente.getText())) {
            Cliente publico = Client.BuscarCliente(PUBLICO_GENERAL);
            if (publico.getNombre() == null) {
                Validacion.error(this, "Busca al cliente: escribe su identificación y presiona Enter.");
                txtIdentificacionVenta.requestFocus();
                return;
            }
            ponerCliente(publico);
        }
        List<Detalle> detalle = detalleVenta();
        Config datos = prodao.BuscarDatos();
        boolean permiteCredito = cl.getId() > 0 && !PUBLICO_GENERAL.equals(cl.getDni());
        DialogoCobro.Resultado cobro = DialogoCobro.cobrar(this, Totalpagar, permiteCredito, datos);
        if (cobro == null) {
            return; // Se cerro la ventana de cobro: la venta sigue en pantalla
        }
        Venta venta = new Venta();
        venta.setIdCliente(cl.getId());
        venta.setCliente(txtNombreCliente.getText());
        venta.setVendedor(nombreVendedor());
        venta.setSubtotal(cobro.subtotal);
        venta.setDescuento(cobro.descuento);
        venta.setIva(cobro.iva);
        venta.setTotal(cobro.total);
        int id;
        try {
            id = Vdao.GuardarVenta(venta, detalle, cobro.pagos);
        } catch (SQLException e) {
            Validacion.errorBD(this, "registrar la venta (no se guardó nada)", e);
            return;
        }

        // Si venia de una cotizacion u orden de servicio, se marca como vendida
        String origen = "";
        if (origenVenta != null) {
            try {
                if (Navegador.COTIZACION.equals(origenVenta)) {
                    docs.MarcarCotizacionVendida(idOrigenVenta, id);
                } else {
                    docs.CambiarEstadoOrden(idOrigenVenta, Orden.TERMINADA, id);
                }
                origen = " · " + origenVenta + " N.º " + idOrigenVenta;
            } catch (SQLException e) {
                Validacion.errorBD(this, "marcar la " + origenVenta + " como vendida (la venta sí se guardó)", e);
            }
        }
        double cambio = 0;
        StringBuilder formas = new StringBuilder();
        for (Pago p : cobro.pagos) {
            cambio += p.getCambio();
            formas.append(formas.length() == 0 ? "" : " + ").append(p.getForma()).append(" ").append(Formato.dinero(p.getMonto()));
        }
        if (venta.getSaldo() > 0.004) {
            formas.append(formas.length() == 0 ? "" : " + ").append("crédito ").append(Formato.dinero(venta.getSaldo()));
        }
        Bitacora.registrar("Venta", "Venta N.º " + id + " a " + venta.getCliente() + " por " + Formato.dinero(venta.getTotal())
                + " · " + formas + origen);

        LimpiarTableVenta();
        LimpiarClienteventa();
        quitarOrigen();
        try {
            ComprobantePDF.abrir(id);
        } catch (IOException e) {
            Validacion.error(this, "La venta se guardó, pero no se pudo crear o abrir el comprobante:\n" + e.getMessage());
        }
        String mensaje = "Venta N.º " + id + " registrada por " + Formato.dinero(venta.getTotal()) + ".";
        if (cambio > 0.004) {
            mensaje += "\n\nCAMBIO A ENTREGAR: " + Formato.dinero(cambio);
        }
        if (venta.getSaldo() > 0.004) {
            mensaje += "\n\nQuedó a crédito un saldo de " + Formato.dinero(venta.getSaldo()) + ".\nLos abonos se registran en Cobranza.";
        }
        Validacion.exito(this, mensaje);
    }//GEN-LAST:event_btnGenerarVentaActionPerformed

    private void txtCodigoVentasKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoVentasKeyTyped
        // Se permiten letras y numeros en el codigo
    }//GEN-LAST:event_txtCodigoVentasKeyTyped

    private void txtDescripcionKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescripcionKeyTyped
        event.textKeyPress(evt);
    }//GEN-LAST:event_txtDescripcionKeyTyped

    private void txtCantidadVentaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantidadVentaKeyTyped
        event.numberKeyPress(evt);
    }//GEN-LAST:event_txtCantidadVentaKeyTyped

    private void txtPrecioProKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioProKeyTyped
        event.numberDecimalKeyPress(evt, txtPrecioPro);
    }//GEN-LAST:event_txtPrecioProKeyTyped

    private void btnActualizarConfigActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarConfigActionPerformed
        if (!Validacion.requeridos(this, txtRucConfig, "RFC", txtNombreConfig, "Nombre",
                txtTelefonoConfig, "Teléfono", txtDireccionConfig, "Dirección", txtRazonConfig, "Razón social")) {
            return;
        }
        Double iva = porcentajeConfig(txtIvaConfig, "IVA");
        Double comDebito = iva == null ? null : porcentajeConfig(txtComDebitoConfig, "Comisión tarjeta de débito");
        Double comCredito = comDebito == null ? null : porcentajeConfig(txtComCreditoConfig, "Comisión tarjeta de crédito");
        if (comCredito == null) {
            return;
        }
        conf.setIvaPorcentaje(iva);
        conf.setPreciosConIva(chkPreciosConIva.isSelected());
        conf.setComisionDebito(comDebito);
        conf.setComisionCredito(comCredito);
        conf.setFormatoComprobante(String.valueOf(cbxFormatoConfig.getSelectedItem()));
        conf.setRuc(txtRucConfig.getText().trim());
        conf.setNombre(txtNombreConfig.getText().trim());
        conf.setTelefono(txtTelefonoConfig.getText().trim());
        conf.setDireccion(txtDireccionConfig.getText().trim());
        conf.setRazon(txtRazonConfig.getText().trim());
        conf.setId(Integer.parseInt(txtIdConfig.getText()));
        try {
            prodao.ModificarDatos(conf);
            Bitacora.registrar("Configuración", conf.getNombre() + " · IVA " + numeroConfig(conf.getIvaPorcentaje()) + "%"
                    + (conf.isPreciosConIva() ? " incluido" : " aparte") + " · comisiones " + numeroConfig(conf.getComisionDebito())
                    + "% / " + numeroConfig(conf.getComisionCredito()) + "% · comprobante " + conf.getFormatoComprobante());
            ListarConfig();
            Validacion.exito(this, "Configuración guardada.");
        } catch (SQLException e) {
            Validacion.errorBD(this, "guardar los datos de la empresa", e);
        }
    }//GEN-LAST:event_btnActualizarConfigActionPerformed

    private void btnConfigActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfigActionPerformed
        mostrar(1);
    }//GEN-LAST:event_btnConfigActionPerformed

    private void TableVentasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TableVentasMouseClicked
        int fila = TableVentas.rowAtPoint(evt.getPoint());
        if (fila < 0) {
            return;
        }
        txtIdVentas.setText(TableVentas.getValueAt(fila, 0).toString());
        if (evt.getClickCount() == 2) {
            btnPdfVentasActionPerformed(null);
        }
    }//GEN-LAST:event_TableVentasMouseClicked

    private void btnPdfVentasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPdfVentasActionPerformed
        int idVenta = idVentaSeleccionada();
        if (idVenta == 0) {
            return;
        }
        try {
            ComprobantePDF.abrirCarta(idVenta);
        } catch (IOException ex) {
            Validacion.error(this, "No se pudo abrir el comprobante:\n" + ex.getMessage());
        }
    }//GEN-LAST:event_btnPdfVentasActionPerformed

    private void txtRucConfigActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtRucConfigActionPerformed
    }//GEN-LAST:event_txtRucConfigActionPerformed

    private void LimpiarCliente1() {
        txtIdCliente.setText("");
        txtIdentificacionCliente.setText("");
        txtNombre.setText("");
        txtTelefonoCliente.setText("");
        txtDireccion.setText("");
        txtRazonSocialCliente.setText("");
    }

    private void LimpiarProveedor() {
        txtIdProveedor.setText("");
        txtRucProveedor.setText("");
        txtNombreProveedor.setText("");
        txtTelefonoProveedor.setText("");
        txtDireccionProveedor.setText("");
        txtRazonSocialProveedor.setText("");
    }

    private void LimpiarProductos() {
        txtIdPro.setText("");
        txtCodigoPro.setText("");
        cbxProveedoorPro.setSelectedItem(null);
        txtDescripcionPro.setText("");
        txtCantidadPro.setText("");
        txtPrecioPro.setText("");
        txtCostoPro.setText("");
        txtBarrasPro.setText("");
    }
    
    private void TotalPagar(){
        Totalpagar = 0.00;
        int numFila = TableVenta.getRowCount();
        for(int i = 0;  i<numFila;  i++){
            double cal = Double.parseDouble(String.valueOf(TableVenta.getModel().getValueAt(i, 4)));
            Totalpagar = Totalpagar + cal;
        }
        LabelTotal.setText(Formato.dinero(Totalpagar));
    }
    
    private void LimpiarVenta(){
        txtCodigoVentas.setText("");
        txtDescripcion.setText("");
        txtCantidadVenta.setText("");
        txtStockDisponibleVenta.setText("");
        txtPrecioVenta.setText("");
        ventaEsServicio = false;
    }
    
    
    
    
    
    private void LimpiarTableVenta() {
        ((DefaultTableModel) TableVenta.getModel()).setRowCount(0);
        TotalPagar();
    }
    
    private void LimpiarClienteventa(){
        cl = new Cliente();
        txtIdentificacionVenta.setText("");
        txtNombreCliente.setText("");
        txtTelefonoCV.setText("");
        txtDireccionCV.setText("");
        txtRazonCV.setText("");
    
    }
    
    
    

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        // Tema visual de la aplicacion (ver Vista/Tema.java)
        Tema.instalar();

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Sistema().setVisible(true);
            }
        });
    }


    // ---------------------------------------------------------------- utilidades

    /** Nombre del usuario que inicio sesion (se guarda como vendedor). */
    private String nombreVendedor() {
        if (usuario != null && usuario.getNombre() != null && !usuario.getNombre().trim().isEmpty()) {
            return usuario.getNombre().trim();
        }
        return "Administrador";
    }

    /** Administrador, o sin sesion (cuando se abre Sistema directamente desde NetBeans). */
    @Override
    public boolean esAdmin() {
        return usuario == null || usuario.esAdmin();
    }

    private void actualizarSesion() {
        String rol = usuario == null ? login.ROL_ADMIN : usuario.getRol();
        lblSesion.setText("<html><span style='color:#64748B'>Sesión iniciada como</span><br>"
                + nombreVendedor() + " <span style='color:#64748B'>· " + rol + "</span></html>");
    }

    /** Valida el formulario de clientes y llena "cl". Devuelve false si hay errores. */
    private boolean llenarCliente() {
        if (!Validacion.requeridos(this, txtIdentificacionCliente, "Identificación", txtNombre, "Nombre",
                txtTelefonoCliente, "Teléfono", txtDireccion, "Dirección", txtRazonSocialCliente, "Razón social")) {
            return false;
        }
        cl = new Cliente();
        cl.setDni(txtIdentificacionCliente.getText().trim());
        cl.setNombre(txtNombre.getText().trim());
        cl.setTelefono(txtTelefonoCliente.getText().trim());
        cl.setDireccion(txtDireccion.getText().trim());
        cl.setRazon(txtRazonSocialCliente.getText().trim());
        return true;
    }

    /** Valida el formulario de proveedores y llena "pr". Devuelve false si hay errores. */
    private boolean llenarProveedor() {
        if (!Validacion.requeridos(this, txtRucProveedor, "RUC", txtNombreProveedor, "Nombre",
                txtTelefonoProveedor, "Teléfono", txtDireccionProveedor, "Dirección", txtRazonSocialProveedor, "Razón social")) {
            return false;
        }
        pr = new Proveedor();
        pr.setRuc(txtRucProveedor.getText().trim());
        pr.setNombre(txtNombreProveedor.getText().trim());
        pr.setTelefono(txtTelefonoProveedor.getText().trim());
        pr.setDireccion(txtDireccionProveedor.getText().trim());
        pr.setRazon(txtRazonSocialProveedor.getText().trim());
        return true;
    }

    /** Valida el formulario de productos y llena "pro". Devuelve false si hay errores. */
    private boolean llenarProducto() {
        if (!Validacion.requeridos(this, txtCodigoPro, "Código", txtDescripcionPro, "Descripción",
                txtCantidadPro, "Cantidad", txtPrecioPro, "Precio")) {
            return false;
        }
        if (cbxProveedoorPro.getSelectedItem() == null || cbxProveedoorPro.getSelectedItem().toString().trim().isEmpty()) {
            Validacion.error(this, "Selecciona un proveedor (si no hay, regístralo en Proveedores).");
            return false;
        }
        Integer stock = Validacion.entero(this, txtCantidadPro, "Cantidad", 0);
        if (stock == null) {
            return false;
        }
        Double precio = Validacion.decimal(this, txtPrecioPro, "Precio", 0);
        if (precio == null) {
            return false;
        }
        // El costo es opcional (vacio = 0); sirve para calcular la ganancia
        double costo = 0;
        if (!txtCostoPro.getText().trim().isEmpty()) {
            Double c = Ui.leer(txtCostoPro);
            if (c == null || c < 0) {
                Validacion.error(this, "\"Costo\" debe ser un número (por ejemplo 85.50) o quedar vacío.");
                txtCostoPro.requestFocusInWindow();
                return false;
            }
            costo = c;
        }
        String barras = txtBarrasPro.getText().trim();
        int idActual = txtIdPro.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtIdPro.getText().trim());
        if (!barras.isEmpty() && (prodao.ExisteBarras(barras, idActual) || prodao.ExisteCodigo(barras, idActual)
                || servDao.ExisteCodigo(barras, 0))) {
            Validacion.error(this, "El código de barras " + barras + " ya lo usa otro producto o servicio.");
            txtBarrasPro.requestFocusInWindow();
            return false;
        }
        if (costo > precio && !Validacion.confirmar(this, "El costo (" + Formato.dinero(costo)
                + ") es mayor que el precio de venta (" + Formato.dinero(precio) + ").\n¿Guardar de todos modos?")) {
            return false;
        }
        pro = new Productos();
        pro.setCodigo(txtCodigoPro.getText().trim());
        pro.setNombre(txtDescripcionPro.getText().trim());
        pro.setProveedor(cbxProveedoorPro.getSelectedItem().toString());
        pro.setStock(stock);
        pro.setPrecio(precio);
        pro.setCosto(costo);
        pro.setCodigoBarras(barras.isEmpty() ? null : barras);
        return true;
    }

    /** Muestra una seccion y carga sus datos. */
    private void mostrar(int seccion) {
        // Configuracion, Usuarios y Reportes solo para administradores
        if (!esAdmin() && (seccion == 1 || seccion == 8 || seccion == 14)) {
            return;
        }
        jTabbedPane1.setSelectedIndex(seccion);
        switch (seccion) {
            case 0:
                ListarProveedor();
                break;
            case 1:
                ListarConfig();
                break;
            case 2:
                ListarCliente();
                break;
            case 3:
                ListarVentas();
                break;
            case 4:
                prodao.ConsultarProveedor(cbxProveedoorPro);
                LimpiarProductos();
                ListarProductos();
                break;
            case 5:
                txtCodigoVentas.requestFocusInWindow();
                break;
            case 6:
                panelInicio.refrescar();
                break;
            case 7:
                LimpiarServicio();
                ListarServicios();
                break;
            case 8:
                LimpiarUsuario();
                ListarUsuarios();
                break;
            case 9:
                panelCotizaciones.refrescar();
                break;
            case 10:
                panelOrdenes.refrescar();
                break;
            case 11:
                panelCobranza.refrescar();
                break;
            case 12:
                panelCorte.refrescar();
                break;
            case 13:
                panelEntradas.refrescar();
                break;
            case 14:
                panelReportes.refrescar();
                break;
            default:
        }
    }

    // =====================================================================
    //  DISENO DE LA INTERFAZ
    //  Todo el estilo se aplica aqui, despues de initComponents(), para no
    //  modificar el codigo generado por el editor visual de NetBeans.
    //  Colores y componentes reutilizables: ver Vista/Tema.java
    // =====================================================================

    private static final String[] TITULOS = {
        "Proveedores", "Configuración", "Clientes", "Historial de ventas", "Productos", "Nueva venta", "Inicio",
        "Servicios", "Usuarios", "Cotizaciones", "Órdenes de servicio", "Cobranza", "Corte de caja",
        "Entradas de mercancía", "Reportes"};
    private static final String[] SUBTITULOS = {
        "Registra y administra a tus proveedores",
        "Datos de la empresa, IVA, comisiones de la terminal y respaldo",
        "Registra y administra a tus clientes",
        "Consulta las ventas, reimprime su comprobante o cancélalas",
        "Inventario, precios y existencias",
        "Escanea o escribe el código (o parte del nombre), agrega y cobra",
        "Resumen del negocio",
        "Servicios que ofrece la cerrajería y sus precios",
        "Cuentas para iniciar sesión y lo que cada una puede hacer",
        "Presupuestos guardados: imprímelos o conviértelos en venta",
        "Servicios a domicilio programados, por técnico y estado",
        "Ventas a crédito con saldo pendiente y registro de abonos",
        "Lo cobrado en el día por forma de pago y vendedor",
        "Mercancía que llega de los proveedores: suma al stock y registra el costo",
        "Más vendidos, ventas por vendedor, ganancia por mes y bitácora"};

    private final javax.swing.JLabel lblSubtitulo = new javax.swing.JLabel();
    private final javax.swing.JButton btnInicio = new javax.swing.JButton(Tema.icono("/Img/inicio.png", 20));
    private final javax.swing.JButton btnServicios = new javax.swing.JButton(Tema.icono("/Img/servicios.png", 20));
    private final javax.swing.JButton btnUsuarios = new javax.swing.JButton(Tema.icono("/Img/usuarios.png", 20));
    private final javax.swing.JLabel lblSesion = new javax.swing.JLabel();
    private final javax.swing.JButton btnCotizaciones = new javax.swing.JButton(Tema.icono("/Img/cotizaciones.png", 20));
    private final javax.swing.JButton btnOrdenes = new javax.swing.JButton(Tema.icono("/Img/ordenes.png", 20));
    private final javax.swing.JButton btnCobranza = new javax.swing.JButton(Tema.icono("/Img/cobranza.png", 20));
    private final javax.swing.JButton btnCorte = new javax.swing.JButton(Tema.icono("/Img/corte.png", 20));
    private final javax.swing.JButton btnEntradas = new javax.swing.JButton(Tema.icono("/Img/entradas.png", 20));
    private final javax.swing.JButton btnReportes = new javax.swing.JButton(Tema.icono("/Img/reportes.png", 20));
    private final DocumentosDAO docs = new DocumentosDAO();
    private final PanelCotizaciones panelCotizaciones = new PanelCotizaciones(this);
    private final PanelOrdenes panelOrdenes = new PanelOrdenes(this);
    private final PanelCobranza panelCobranza = new PanelCobranza();
    private final PanelCorte panelCorte = new PanelCorte();
    private final PanelEntradas panelEntradas = new PanelEntradas();
    private final PanelReportes panelReportes = new PanelReportes();
    /** Panel desplazable con las opciones del menu lateral. */
    private javax.swing.JPanel menuLateral;
    private com.toedter.calendar.JDateChooser fechaDesde;
    private com.toedter.calendar.JDateChooser fechaHasta;
    private javax.swing.JButton[] navPorPestana;

    private void aplicarDiseno() {
        Tema.aplicar(getContentPane());
        setTitle("Cerrajería Cazares · Sistema de ventas");
        java.net.URL icono = getClass().getResource("/Img/IconoCerrajeria_1.png");
        if (icono != null) {
            setIconImage(new javax.swing.ImageIcon(icono).getImage());
        }

        // Estructura: menu lateral | (encabezado arriba, contenido abajo)
        javax.swing.JPanel derecha = new javax.swing.JPanel(new java.awt.BorderLayout());
        derecha.setBackground(Tema.FONDO);
        getContentPane().removeAll();
        derecha.add(jPanel2, java.awt.BorderLayout.NORTH);
        derecha.add(jTabbedPane1, java.awt.BorderLayout.CENTER);
        getContentPane().setLayout(new java.awt.BorderLayout());
        getContentPane().add(jPanel1, java.awt.BorderLayout.WEST);
        getContentPane().add(derecha, java.awt.BorderLayout.CENTER);
        getContentPane().setPreferredSize(new java.awt.Dimension(1180, 740));

        jTabbedPane1.addTab("Inicio", panelInicio); // indice 6
        jTabbedPane1.addTab("Servicios", panelServicios); // indice 7
        jTabbedPane1.addTab("Usuarios", panelUsuarios); // indice 8
        jTabbedPane1.addTab("Cotizaciones", panelCotizaciones); // indice 9
        jTabbedPane1.addTab("Órdenes", panelOrdenes); // indice 10
        jTabbedPane1.addTab("Cobranza", panelCobranza); // indice 11
        jTabbedPane1.addTab("Corte de caja", panelCorte); // indice 12
        jTabbedPane1.addTab("Entradas", panelEntradas); // indice 13
        jTabbedPane1.addTab("Reportes", panelReportes); // indice 14
        construirMenuLateral();
        construirEncabezado();
        Tema.ocultarPestanas(jTabbedPane1);

        for (javax.swing.JPanel p : new javax.swing.JPanel[]{jPanel3, jPanel4, jPanel5, jPanel6, jPanel7, jPanel8, panelServicios, panelUsuarios}) {
            p.setBackground(Tema.FONDO);
            p.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        }

        disenoProveedores();
        disenoClientes();
        disenoProductos();
        disenoServicios();
        disenoUsuarios();
        disenoVentas();
        disenoNuevaVenta();
        disenoConfiguracion();

        // Solo lectura en los campos que se llenan solos
        txtDescripcion.setEditable(false);
        txtStockDisponibleVenta.setEditable(false);
        txtNombreCliente.setEditable(false);
        // Solo numeros en cantidad del producto
        txtCantidadPro.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                event.numberKeyPress(e);
            }
        });
        txtPrecioVenta.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                event.numberDecimalKeyPress(e, txtPrecioVenta);
            }
        });

        jTabbedPane1.addChangeListener(e -> actualizarSeccion());
        mostrar(6); // Inicia en el resumen
        actualizarSeccion();

        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private void construirMenuLateral() {
        jPanel1.removeAll();
        jPanel1.setLayout(new javax.swing.BoxLayout(jPanel1, javax.swing.BoxLayout.Y_AXIS));
        jPanel1.setBackground(Tema.SIDEBAR);
        jPanel1.setPreferredSize(new java.awt.Dimension(232, 0));
        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(22, 0, 18, 0));

        // Marca: logo + nombre del negocio
        javax.swing.JPanel marca = new javax.swing.JPanel(new java.awt.BorderLayout(12, 0));
        marca.setOpaque(false);
        marca.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 16));
        javax.swing.Icon logo = jLabel2.getIcon();
        if (logo instanceof javax.swing.ImageIcon) {
            jLabel2.setIcon(new javax.swing.ImageIcon(((javax.swing.ImageIcon) logo).getImage()
                    .getScaledInstance(44, 48, java.awt.Image.SCALE_SMOOTH)));
        }
        marca.add(jLabel2, java.awt.BorderLayout.WEST);
        javax.swing.JPanel nombre = new javax.swing.JPanel();
        nombre.setOpaque(false);
        nombre.setLayout(new javax.swing.BoxLayout(nombre, javax.swing.BoxLayout.Y_AXIS));
        LabelVendedor.setFont(Tema.fuenteNegrita(15));
        LabelVendedor.setForeground(java.awt.Color.WHITE);
        javax.swing.JLabel lema = new javax.swing.JLabel("Sistema de ventas");
        lema.setFont(Tema.fuente(12));
        lema.setForeground(Tema.TEXTO_SUAVE);
        nombre.add(javax.swing.Box.createVerticalGlue());
        nombre.add(LabelVendedor);
        nombre.add(javax.swing.Box.createVerticalStrut(2));
        nombre.add(lema);
        nombre.add(javax.swing.Box.createVerticalGlue());
        marca.add(nombre, java.awt.BorderLayout.CENTER);
        marca.setAlignmentX(LEFT_ALIGNMENT);
        marca.setMaximumSize(new java.awt.Dimension(Short.MAX_VALUE, 52));
        jPanel1.add(marca);
        jPanel1.add(javax.swing.Box.createVerticalStrut(16));

        // Opciones agrupadas; si no caben (pantallas bajas) el menu se desplaza
        menuLateral = new MenuDesplazable();
        menuLateral.setOpaque(false);
        menuLateral.setLayout(new javax.swing.BoxLayout(menuLateral, javax.swing.BoxLayout.Y_AXIS));
        btnInicio.addActionListener(e -> mostrar(6));
        btnServicios.addActionListener(e -> mostrar(7));
        btnUsuarios.addActionListener(e -> mostrar(8));
        btnCotizaciones.addActionListener(e -> mostrar(9));
        btnOrdenes.addActionListener(e -> mostrar(10));
        btnCobranza.addActionListener(e -> mostrar(11));
        btnCorte.addActionListener(e -> mostrar(12));
        btnEntradas.addActionListener(e -> mostrar(13));
        btnReportes.addActionListener(e -> mostrar(14));
        menuLateral.add(nav(btnInicio, "Inicio"));
        menuLateral.add(tituloMenu("VENTAS"));
        menuLateral.add(nav(btnNuevaVenta, "Nueva venta"));
        menuLateral.add(nav(btnVentas, "Historial de ventas"));
        menuLateral.add(nav(btnCotizaciones, "Cotizaciones"));
        menuLateral.add(nav(btnOrdenes, "Órdenes de servicio"));
        menuLateral.add(nav(btnCobranza, "Cobranza"));
        menuLateral.add(nav(btnCorte, "Corte de caja"));
        menuLateral.add(tituloMenu("INVENTARIO"));
        menuLateral.add(nav(btnProductos, "Productos"));
        menuLateral.add(nav(btnServicios, "Servicios"));
        menuLateral.add(nav(btnEntradas, "Entradas de mercancía"));
        menuLateral.add(tituloMenu("CONTACTOS"));
        menuLateral.add(nav(btnClientes, "Clientes"));
        menuLateral.add(nav(btnProovedor, "Proveedores"));
        // Un vendedor no ve las secciones de administracion
        if (esAdmin()) {
            menuLateral.add(tituloMenu("ADMINISTRACIÓN"));
            menuLateral.add(nav(btnReportes, "Reportes"));
            menuLateral.add(nav(btnUsuarios, "Usuarios"));
            menuLateral.add(nav(btnConfig, "Configuración"));
            btnConfig.setIcon(Tema.iconoTenido(btnConfig.getIcon(), Tema.SIDEBAR_TEXTO));
        }
        menuLateral.add(javax.swing.Box.createVerticalStrut(8));

        javax.swing.JScrollPane desplazar = new javax.swing.JScrollPane(menuLateral,
                javax.swing.JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        desplazar.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        desplazar.setOpaque(false);
        desplazar.getViewport().setOpaque(false);
        desplazar.setAlignmentX(LEFT_ALIGNMENT);
        javax.swing.JScrollBar barra = desplazar.getVerticalScrollBar();
        barra.setUnitIncrement(18);
        barra.setOpaque(false);
        barra.setPreferredSize(new java.awt.Dimension(6, 0));
        barra.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void paintTrack(java.awt.Graphics g, javax.swing.JComponent c, java.awt.Rectangle r) {
            }

            @Override
            protected void paintThumb(java.awt.Graphics g, javax.swing.JComponent c, java.awt.Rectangle r) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new java.awt.Color(0x475569));
                g2.fillRoundRect(r.x + 1, r.y, r.width - 2, r.height, 4, 4);
                g2.dispose();
            }

            private javax.swing.JButton sinBoton() {
                javax.swing.JButton b = new javax.swing.JButton();
                b.setPreferredSize(new java.awt.Dimension(0, 0));
                return b;
            }

            @Override
            protected javax.swing.JButton createDecreaseButton(int o) {
                return sinBoton();
            }

            @Override
            protected javax.swing.JButton createIncreaseButton(int o) {
                return sinBoton();
            }
        });
        jPanel1.add(desplazar);

        // Pie: sesion, cambiar contrasena y cerrar sesion
        javax.swing.JPanel linea = new javax.swing.JPanel();
        linea.setBackground(Tema.SIDEBAR_ACTIVO);
        linea.setPreferredSize(new java.awt.Dimension(1, 1));
        linea.setMaximumSize(new java.awt.Dimension(Short.MAX_VALUE, 1));
        linea.setAlignmentX(LEFT_ALIGNMENT);
        jPanel1.add(linea);
        jPanel1.add(javax.swing.Box.createVerticalStrut(12));

        javax.swing.JLabel sesion = lblSesion;
        actualizarSesion();
        sesion.setFont(Tema.fuenteSemi(13));
        sesion.setForeground(java.awt.Color.WHITE);
        sesion.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 8, 12));
        sesion.setAlignmentX(LEFT_ALIGNMENT);
        jPanel1.add(sesion);

        javax.swing.JButton btnClave = pieMenu("Contraseña", "Cambiar mi contraseña");
        btnClave.addActionListener(e -> Dialogos.cambiarClave(this, usuario));
        btnClave.setVisible(usuario != null);
        javax.swing.JButton btnSalir = pieMenu("Cerrar sesión", "Salir y volver a la pantalla de inicio de sesión");
        btnSalir.setIcon(Tema.icono("/Img/salir.png", 16));
        btnSalir.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "¿Deseas cerrar sesión?", "Cerrar sesión",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                Bitacora.registrar("Cierre de sesión", nombreVendedor());
                new InicioDeSesion().setVisible(true);
                dispose();
            }
        });
        javax.swing.JPanel pie = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        pie.setOpaque(false);
        pie.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 8));
        pie.add(btnClave);
        pie.add(btnSalir);
        pie.setAlignmentX(LEFT_ALIGNMENT);
        pie.setMaximumSize(new java.awt.Dimension(Short.MAX_VALUE, 34));
        jPanel1.add(pie);

        navPorPestana = new javax.swing.JButton[]{
            btnProovedor, btnConfig, btnClientes, btnVentas, btnProductos, btnNuevaVenta, btnInicio, btnServicios, btnUsuarios,
            btnCotizaciones, btnOrdenes, btnCobranza, btnCorte, btnEntradas, btnReportes};
    }

    /** Boton pequeno del pie del menu lateral. */
    private javax.swing.JButton pieMenu(String texto, String descripcion) {
        javax.swing.JButton b = new javax.swing.JButton(texto);
        b.setToolTipText(descripcion);
        Tema.variante(b, Tema.NAV_V);
        b.setFont(Tema.fuenteSemi(12));
        b.setIconTextGap(6);
        b.setFocusPainted(false);
        b.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 8, 6, 8));
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return b;
    }

    /** Panel del menu que se ajusta al ancho de la barra (solo se desplaza en vertical). */
    private static class MenuDesplazable extends javax.swing.JPanel implements javax.swing.Scrollable {

        @Override
        public java.awt.Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return r.height - 36;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private javax.swing.JLabel tituloMenu(String texto) {
        javax.swing.JLabel l = new javax.swing.JLabel(texto);
        l.setFont(Tema.fuenteSemi(11));
        l.setForeground(new java.awt.Color(0x64748B));
        l.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 24, 4, 0));
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setMaximumSize(new java.awt.Dimension(Short.MAX_VALUE, l.getPreferredSize().height));
        return l;
    }

    private javax.swing.JButton nav(javax.swing.JButton b, String texto) {
        Tema.variante(b, Tema.NAV_V);
        b.setText(texto);
        javax.swing.ImageIcon ic = Tema.icono(b.getIcon(), 20);
        if (ic != null) {
            b.setIcon(ic);
        }
        b.setFont(Tema.fuenteSemi(14));
        b.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        b.setIconTextGap(12);
        b.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 12));
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        b.setFocusPainted(false);
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.setPreferredSize(new java.awt.Dimension(220, 36));
        b.setMaximumSize(new java.awt.Dimension(Short.MAX_VALUE, 36));
        return b;
    }

    private void construirEncabezado() {
        jPanel2.removeAll();
        jPanel2.setLayout(new java.awt.BorderLayout());
        jPanel2.setBackground(Tema.SUPERFICIE);
        jPanel2.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDE),
                javax.swing.BorderFactory.createEmptyBorder(18, 28, 18, 28)));

        javax.swing.JPanel textos = new javax.swing.JPanel();
        textos.setOpaque(false);
        textos.setLayout(new javax.swing.BoxLayout(textos, javax.swing.BoxLayout.Y_AXIS));
        jLabel1.setFont(Tema.fuenteNegrita(24));
        jLabel1.setForeground(Tema.TEXTO);
        lblSubtitulo.setFont(Tema.fuente(13));
        lblSubtitulo.setForeground(Tema.TEXTO_2);
        textos.add(jLabel1);
        textos.add(javax.swing.Box.createVerticalStrut(2));
        textos.add(lblSubtitulo);
        jPanel2.add(textos, java.awt.BorderLayout.CENTER);

        String fecha = new SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy",
                java.util.Locale.forLanguageTag("es-MX")).format(new Date());
        javax.swing.JLabel lblFecha = new javax.swing.JLabel(
                Character.toUpperCase(fecha.charAt(0)) + fecha.substring(1));
        lblFecha.setFont(Tema.fuente(13));
        lblFecha.setForeground(Tema.TEXTO_2);
        jPanel2.add(lblFecha, java.awt.BorderLayout.EAST);
    }

    private void actualizarSeccion() {
        int sel = jTabbedPane1.getSelectedIndex();
        if (sel < 0 || navPorPestana == null) {
            return;
        }
        for (int i = 0; i < navPorPestana.length; i++) {
            navPorPestana[i].putClientProperty(Tema.ACTIVO, i == sel);
            navPorPestana[i].repaint();
        }
        jLabel1.setText(TITULOS[sel]);
        lblSubtitulo.setText(SUBTITULOS[sel]);
        if (menuLateral != null && sel < navPorPestana.length && navPorPestana[sel].getParent() == menuLateral) {
            // Con margen, para que se vea tambien el titulo del grupo
            java.awt.Rectangle r = navPorPestana[sel].getBounds();
            menuLateral.scrollRectToVisible(new java.awt.Rectangle(r.x, r.y - 40, r.width, r.height + 80));
        }
    }

    /** Boton de accion con icono pequeno y texto. */
    private javax.swing.JButton accion(javax.swing.JButton b, String texto, String descripcion, String variante) {
        b.setText(texto);
        b.setToolTipText(descripcion);
        javax.swing.ImageIcon ic = Tema.icono(b.getIcon(), 18);
        if (ic != null) {
            b.setIcon(ic);
        }
        b.setFont(Tema.fuenteSemi(13));
        b.setIconTextGap(6);
        b.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 10, 8, 10));
        Tema.variante(b, variante);
        if (Tema.PELIGRO_V.equals(variante)) {
            // Eliminar: boton claro con texto rojo, menos agresivo visualmente
            Tema.variante(b, Tema.SECUNDARIO_V);
            b.setForeground(Tema.PELIGRO);
        }
        return b;
    }

    /**
     * Reorganiza una pestana de catalogo: formulario en tarjeta a la
     * izquierda y la tabla a la derecha.
     */
    private void pantallaCatalogo(javax.swing.JPanel panel, String titulo, javax.swing.JLabel[] etiquetas,
            javax.swing.JComponent[] campos, javax.swing.JButton[] botones, javax.swing.JButton extra,
            javax.swing.JScrollPane tabla, javax.swing.JComponent... ocultos) {
        panel.removeAll();
        panel.setLayout(new java.awt.BorderLayout(20, 0));

        javax.swing.JPanel tarjeta = Tema.tarjeta();
        tarjeta.setLayout(new java.awt.GridBagLayout());
        tarjeta.setBorder(javax.swing.BorderFactory.createEmptyBorder(22, 22, 22, 22));
        java.awt.GridBagConstraints g = new java.awt.GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        g.weightx = 1;
        g.fill = java.awt.GridBagConstraints.HORIZONTAL;
        g.anchor = java.awt.GridBagConstraints.NORTHWEST;

        javax.swing.JLabel lblTitulo = new javax.swing.JLabel(titulo);
        lblTitulo.setFont(Tema.fuenteNegrita(16));
        lblTitulo.setForeground(Tema.TEXTO);
        g.insets = new java.awt.Insets(0, 0, 4, 0);
        tarjeta.add(lblTitulo, g);
        javax.swing.JLabel ayuda = new javax.swing.JLabel("Selecciona una fila para editarla");
        ayuda.setFont(Tema.fuente(12));
        ayuda.setForeground(Tema.TEXTO_SUAVE);
        g.gridy++;
        g.insets = new java.awt.Insets(0, 0, 18, 0);
        tarjeta.add(ayuda, g);

        for (int i = 0; i < etiquetas.length; i++) {
            // Sin etiqueta: el "campo" es una fila con varios campos que ya traen la suya
            if (etiquetas[i] != null) {
                g.gridy++;
                g.insets = new java.awt.Insets(0, 0, 6, 0);
                tarjeta.add(etiquetas[i], g);
                campos[i].setPreferredSize(new java.awt.Dimension(240, 36));
            }
            g.gridy++;
            g.insets = new java.awt.Insets(0, 0, 14, 0);
            tarjeta.add(campos[i], g);
        }

        g.gridwidth = 1;
        for (int i = 0; i < botones.length; i++) {
            if (i % 2 == 0) {
                g.gridy++;
            }
            g.gridx = i % 2;
            g.insets = new java.awt.Insets(i < 2 ? 8 : 0, i % 2 == 0 ? 0 : 5, 10, i % 2 == 0 ? 5 : 0);
            tarjeta.add(botones[i], g);
        }
        g.gridx = 0;
        g.gridwidth = 2;
        if (extra != null) {
            g.gridy++;
            g.insets = new java.awt.Insets(0, 0, 0, 0);
            tarjeta.add(extra, g);
        }
        for (javax.swing.JComponent c : ocultos) {
            g.gridy++;
            tarjeta.add(c, g);
        }
        g.gridy++;
        g.weighty = 1;
        tarjeta.add(javax.swing.Box.createGlue(), g);

        tarjeta.setPreferredSize(new java.awt.Dimension(310, 10));
        panel.add(tarjeta, java.awt.BorderLayout.WEST);
        javax.swing.JTable jt = (javax.swing.JTable) tabla.getViewport().getView();
        javax.swing.JPanel derecha = new javax.swing.JPanel(new java.awt.BorderLayout(0, 12));
        derecha.setOpaque(false);
        javax.swing.JPanel barra = new javax.swing.JPanel(new java.awt.BorderLayout());
        barra.setOpaque(false);
        barra.add(Tema.buscador(jt, "Buscar..."), java.awt.BorderLayout.WEST);
        javax.swing.JLabel orden = new javax.swing.JLabel("Clic en un encabezado para ordenar");
        orden.setFont(Tema.fuente(12));
        orden.setForeground(Tema.TEXTO_SUAVE);
        barra.add(orden, java.awt.BorderLayout.EAST);
        derecha.add(barra, java.awt.BorderLayout.NORTH);
        derecha.add(tabla, java.awt.BorderLayout.CENTER);
        panel.add(derecha, java.awt.BorderLayout.CENTER);
    }

    private void disenoProveedores() {
        Tema.etiqueta(jLabel17, "RUC");
        Tema.etiqueta(jLabel18, "Nombre");
        Tema.etiqueta(jLabel19, "Teléfono");
        Tema.etiqueta(jLabel20, "Dirección");
        Tema.etiqueta(jLabel21, "Razón social");
        pantallaCatalogo(jPanel6, "Datos del proveedor",
                new javax.swing.JLabel[]{jLabel17, jLabel18, jLabel19, jLabel20, jLabel21},
                new javax.swing.JComponent[]{txtRucProveedor, txtNombreProveedor, txtTelefonoProveedor,
                    txtDireccionProveedor, txtRazonSocialProveedor},
                new javax.swing.JButton[]{
                    accion(btnGuardarProveedoor, "Guardar", "Registrar un proveedor nuevo", Tema.PRIMARIO_V),
                    accion(btnEditarProveedoor, "Actualizar", "Guardar cambios del proveedor seleccionado", Tema.SECUNDARIO_V),
                    accion(btnEliminarProveedor, "Eliminar", "Eliminar el proveedor seleccionado", Tema.PELIGRO_V),
                    accion(btnNuevoProveedoor, "Limpiar", "Limpiar el formulario", Tema.SECUNDARIO_V)},
                null, jScrollPane3, txtIdProveedor);
    }

    private void disenoClientes() {
        Tema.etiqueta(jLabel12, "Identificación");
        Tema.etiqueta(jLabel13, "Nombre");
        Tema.etiqueta(jLabel14, "Teléfono");
        Tema.etiqueta(jLabel15, "Dirección");
        Tema.etiqueta(jLabel16, "Razón social");
        javax.swing.JButton historial = Ui.boton("Historial de compras", "/Img/reporte_1.png", Tema.SECUNDARIO_V);
        historial.setToolTipText("Compras, pagos y saldo del cliente seleccionado");
        historial.addActionListener(e -> {
            if (txtIdCliente.getText().trim().isEmpty()) {
                Validacion.error(this, "Selecciona un cliente de la tabla.");
                return;
            }
            Cliente c = Client.BuscarPorId(Integer.parseInt(txtIdCliente.getText().trim()));
            if (c != null && c.getNombre() != null) {
                Dialogos.historialCliente(this, c);
            }
        });
        pantallaCatalogo(jPanel7, "Datos del cliente",
                new javax.swing.JLabel[]{jLabel12, jLabel13, jLabel14, jLabel15, jLabel16},
                new javax.swing.JComponent[]{txtIdentificacionCliente, txtNombre, txtTelefonoCliente,
                    txtDireccion, txtRazonSocialCliente},
                new javax.swing.JButton[]{
                    accion(btnGuardarCliente, "Guardar", "Registrar un cliente nuevo", Tema.PRIMARIO_V),
                    accion(btnEditarCliente, "Actualizar", "Guardar cambios del cliente seleccionado", Tema.SECUNDARIO_V),
                    accion(btnEliminarCliente, "Eliminar", "Eliminar el cliente seleccionado", Tema.PELIGRO_V),
                    accion(btnNuevoCliente, "Limpiar", "Limpiar el formulario", Tema.SECUNDARIO_V)},
                historial, jScrollPane2, txtIdCliente);
    }

    private void disenoProductos() {
        Tema.etiqueta(jLabel23, "Descripción");
        Tema.etiqueta(jLabel26, "Proveedor");
        Tema.aplicar(txtCostoPro);
        Tema.aplicar(txtBarrasPro);
        txtBarrasPro.setToolTipText("Opcional: escanéalo con el lector para vender sin escribir el código");
        txtCostoPro.setToolTipText("Opcional: lo que te cuesta cada pieza (para calcular la ganancia)");
        txtCantidadPro.setToolTipText("Existencias actuales");
        javax.swing.JPanel filaCodigos = Ui.rejilla(2, 10, Ui.campo("Código", txtCodigoPro, 0),
                Ui.campo("Código de barras", txtBarrasPro, 0));
        javax.swing.JPanel filaNumeros = Ui.rejilla(3, 8, Ui.campo("Existencias", txtCantidadPro, 0),
                Ui.campo("Costo", txtCostoPro, 0), Ui.campo("Precio", txtPrecioPro, 0));
        javax.swing.JButton excel = accion(btnExcelPro, "Exportar a Excel", "Exportar el inventario a Excel", Tema.SECUNDARIO_V);
        excel.setForeground(Tema.EXITO);
        pantallaCatalogo(jPanel5, "Datos del producto",
                new javax.swing.JLabel[]{null, jLabel23, null, jLabel26},
                new javax.swing.JComponent[]{filaCodigos, txtDescripcionPro, filaNumeros, cbxProveedoorPro},
                new javax.swing.JButton[]{
                    accion(btnGuardarPro, "Guardar", "Registrar un producto nuevo", Tema.PRIMARIO_V),
                    accion(btnEditarPro, "Actualizar", "Guardar cambios del producto seleccionado", Tema.SECUNDARIO_V),
                    accion(btnEliminarPro, "Eliminar", "Eliminar el producto seleccionado", Tema.PELIGRO_V),
                    accion(btnNuevoPro, "Limpiar", "Limpiar el formulario", Tema.SECUNDARIO_V)},
                excel, jScrollPane4, txtIdPro);

        final int minimo = Modelo.ConexionBD.stockMinimo();
        TableProducto.setDefaultRenderer(Object.class, new Tema.CeldaRenderer(5) {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable t, Object v,
                    boolean sel, boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(t, v, sel, foco, fila, col);
                Object stock = t.getValueAt(fila, 4);
                if (stock instanceof Integer && (Integer) stock < minimo) {
                    if (!sel) {
                        setBackground(Tema.PELIGRO_SUAVE);
                    }
                    if (col == 4) {
                        setForeground(Tema.PELIGRO);
                        setFont(Tema.fuenteSemi(13));
                        setText(stock + "  · stock bajo");
                    }
                }
                return this;
            }
        });
    }

    // =====================================================================
    //  SERVICIOS (pantalla creada en codigo, no esta en el .form)
    // =====================================================================

    private final javax.swing.JTextField txtCostoPro = new javax.swing.JTextField();
    private final javax.swing.JTextField txtIvaConfig = Ui.numero();
    private final javax.swing.JCheckBox chkPreciosConIva = new javax.swing.JCheckBox("Los precios ya incluyen IVA");
    private final javax.swing.JTextField txtComDebitoConfig = Ui.numero();
    private final javax.swing.JTextField txtComCreditoConfig = Ui.numero();
    private final javax.swing.JComboBox<String> cbxFormatoConfig = new javax.swing.JComboBox<>(
            new String[]{Config.CARTA, Config.TICKET});
    private final javax.swing.JTextField txtBarrasPro = new javax.swing.JTextField();

    private final javax.swing.JPanel panelServicios = new javax.swing.JPanel();
    private final javax.swing.JTextField txtIdServicio = new javax.swing.JTextField();
    private final javax.swing.JTextField txtCodigoServicio = new javax.swing.JTextField();
    private final javax.swing.JTextField txtNombreServicio = new javax.swing.JTextField();
    private final javax.swing.JTextField txtPrecioServicio = new javax.swing.JTextField();
    private final javax.swing.JTable TableServicio = new javax.swing.JTable(
            new DefaultTableModel(new Object[]{"ID", "CODIGO", "DESCRIPCION", "PRECIO"}, 0));
    private Servicio sv = new Servicio();

    public void ListarServicios() {
        DefaultTableModel m = (DefaultTableModel) TableServicio.getModel();
        m.setRowCount(0);
        for (Servicio s : servDao.ListarServicios()) {
            m.addRow(new Object[]{s.getId(), s.getCodigo(), s.getNombre(), s.getPrecio()});
        }
    }

    private void LimpiarServicio() {
        txtIdServicio.setText("");
        txtCodigoServicio.setText("");
        txtNombreServicio.setText("");
        txtPrecioServicio.setText("");
        TableServicio.clearSelection();
    }

    /** Valida el formulario de servicios y llena "sv". Devuelve false si hay errores. */
    private boolean llenarServicio() {
        if (!Validacion.requeridos(this, txtCodigoServicio, "Código", txtNombreServicio, "Descripción",
                txtPrecioServicio, "Precio")) {
            return false;
        }
        Double precio = Validacion.decimal(this, txtPrecioServicio, "Precio", 0);
        if (precio == null) {
            return false;
        }
        sv = new Servicio();
        sv.setCodigo(txtCodigoServicio.getText().trim());
        sv.setNombre(txtNombreServicio.getText().trim());
        sv.setPrecio(precio);
        if (!txtIdServicio.getText().trim().isEmpty()) {
            sv.setId(Integer.parseInt(txtIdServicio.getText().trim()));
        }
        // El codigo no puede repetirse ni entre servicios ni con un producto
        if (servDao.ExisteCodigo(sv.getCodigo(), sv.getId()) || prodao.ExisteCodigo(sv.getCodigo(), 0)) {
            Validacion.error(this, "Ya existe un producto o servicio con el código " + sv.getCodigo() + ".");
            return false;
        }
        return true;
    }

    private void guardarServicio() {
        txtIdServicio.setText("");
        if (!llenarServicio()) {
            return;
        }
        try {
            servDao.RegistrarServicio(sv);
            Bitacora.registrar("Servicio registrado", sv.getCodigo() + " · " + sv.getNombre() + " · " + Formato.dinero(sv.getPrecio()));
            ListarServicios();
            LimpiarServicio();
            Validacion.exito(this, "Servicio registrado.");
        } catch (SQLException e) {
            Validacion.errorBD(this, "registrar el servicio", e);
        }
    }

    private void actualizarServicio() {
        if (txtIdServicio.getText().trim().isEmpty()) {
            Validacion.error(this, "Selecciona un servicio de la tabla.");
            return;
        }
        if (!llenarServicio()) {
            return;
        }
        try {
            servDao.ModificarServicio(sv);
            Bitacora.registrar("Servicio modificado", sv.getCodigo() + " · " + sv.getNombre() + " · " + Formato.dinero(sv.getPrecio()));
            ListarServicios();
            LimpiarServicio();
            Validacion.exito(this, "Servicio actualizado.");
        } catch (SQLException e) {
            Validacion.errorBD(this, "actualizar el servicio", e);
        }
    }

    private void eliminarServicio() {
        if (txtIdServicio.getText().trim().isEmpty()) {
            Validacion.error(this, "Selecciona un servicio de la tabla.");
            return;
        }
        if (Validacion.confirmar(this, "¿Eliminar el servicio \"" + txtNombreServicio.getText() + "\"?")) {
            try {
                servDao.EliminarServicio(Integer.parseInt(txtIdServicio.getText().trim()));
                Bitacora.registrar("Servicio eliminado", txtCodigoServicio.getText() + " · " + txtNombreServicio.getText());
                ListarServicios();
                LimpiarServicio();
            } catch (SQLException e) {
                Validacion.errorBD(this, "eliminar el servicio", e);
            }
        }
    }

    private void disenoServicios() {
        javax.swing.JLabel lCodigo = new javax.swing.JLabel();
        javax.swing.JLabel lNombre = new javax.swing.JLabel();
        javax.swing.JLabel lPrecio = new javax.swing.JLabel();
        Tema.etiqueta(lCodigo, "Código");
        Tema.etiqueta(lNombre, "Descripción");
        Tema.etiqueta(lPrecio, "Precio");
        txtIdServicio.setVisible(false);

        javax.swing.JButton guardar = new javax.swing.JButton(Tema.icono("/Img/Guardar_1.png", 18));
        javax.swing.JButton actualizar = new javax.swing.JButton(Tema.icono("/Img/editar_1.png", 18));
        javax.swing.JButton eliminar = new javax.swing.JButton(Tema.icono("/Img/borrar_1.png", 18));
        javax.swing.JButton limpiar = new javax.swing.JButton(Tema.icono("/Img/nuevo_1.png", 18));
        guardar.addActionListener(e -> guardarServicio());
        actualizar.addActionListener(e -> actualizarServicio());
        eliminar.addActionListener(e -> eliminarServicio());
        limpiar.addActionListener(e -> LimpiarServicio());

        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(TableServicio);
        Tema.aplicar(scroll);
        Tema.aplicar(txtCodigoServicio);
        Tema.aplicar(txtNombreServicio);
        Tema.aplicar(txtPrecioServicio);
        pantallaCatalogo(panelServicios, "Datos del servicio",
                new javax.swing.JLabel[]{lCodigo, lNombre, lPrecio},
                new javax.swing.JComponent[]{txtCodigoServicio, txtNombreServicio, txtPrecioServicio},
                new javax.swing.JButton[]{
                    accion(guardar, "Guardar", "Registrar un servicio nuevo", Tema.PRIMARIO_V),
                    accion(actualizar, "Actualizar", "Guardar cambios del servicio seleccionado", Tema.SECUNDARIO_V),
                    accion(eliminar, "Eliminar", "Eliminar el servicio seleccionado", Tema.PELIGRO_V),
                    accion(limpiar, "Limpiar", "Limpiar el formulario", Tema.SECUNDARIO_V)},
                null, scroll, txtIdServicio);

        TableServicio.setDefaultRenderer(Object.class, new Tema.CeldaRenderer(3));
        TableServicio.getColumnModel().getColumn(1).setPreferredWidth(90);
        TableServicio.getColumnModel().getColumn(2).setPreferredWidth(360);
        TableServicio.getColumnModel().getColumn(3).setPreferredWidth(110);
        TableServicio.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int fila = TableServicio.rowAtPoint(e.getPoint());
                if (fila < 0) {
                    return;
                }
                txtIdServicio.setText(Formato.texto(TableServicio.getValueAt(fila, 0)));
                txtCodigoServicio.setText(Formato.texto(TableServicio.getValueAt(fila, 1)));
                txtNombreServicio.setText(Formato.texto(TableServicio.getValueAt(fila, 2)));
                txtPrecioServicio.setText(Formato.texto(TableServicio.getValueAt(fila, 3)));
            }
        });
        txtPrecioServicio.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                event.numberDecimalKeyPress(e, txtPrecioServicio);
            }
        });
    }

    // =====================================================================
    //  USUARIOS (solo administradores; pantalla creada en codigo)
    // =====================================================================

    private final UsuarioDAO usuDao = new UsuarioDAO();
    private final javax.swing.JPanel panelUsuarios = new javax.swing.JPanel();
    private final javax.swing.JTextField txtIdUsuario = new javax.swing.JTextField();
    private final javax.swing.JTextField txtNombreUsuario = new javax.swing.JTextField();
    private final javax.swing.JTextField txtLoginUsuario = new javax.swing.JTextField();
    private final javax.swing.JComboBox<String> cbxRolUsuario = new javax.swing.JComboBox<>(
            new String[]{login.ROL_VENDEDOR, login.ROL_ADMIN});
    private final javax.swing.JPasswordField txtClaveUsuario = new javax.swing.JPasswordField();
    private final javax.swing.JPasswordField txtClave2Usuario = new javax.swing.JPasswordField();
    private final javax.swing.JLabel lblClaveUsuario = new javax.swing.JLabel();
    private final javax.swing.JTable TableUsuario = new javax.swing.JTable(
            new DefaultTableModel(new Object[]{"ID", "NOMBRE", "USUARIO", "ROL"}, 0));

    public void ListarUsuarios() {
        DefaultTableModel m = (DefaultTableModel) TableUsuario.getModel();
        m.setRowCount(0);
        for (login u : usuDao.ListarUsuarios()) {
            m.addRow(new Object[]{u.getId(), u.getNombre(), u.getCorreo(), u.getRol()});
        }
    }

    private void LimpiarUsuario() {
        txtIdUsuario.setText("");
        txtNombreUsuario.setText("");
        txtLoginUsuario.setText("");
        cbxRolUsuario.setSelectedItem(login.ROL_VENDEDOR);
        txtClaveUsuario.setText("");
        txtClave2Usuario.setText("");
        lblClaveUsuario.setText("Contraseña");
        TableUsuario.clearSelection();
    }

    private int idUsuarioSeleccionado() {
        String id = txtIdUsuario.getText().trim();
        return id.isEmpty() ? 0 : Integer.parseInt(id);
    }

    private boolean esUsuarioActual(int id) {
        return usuario != null && usuario.getId() == id;
    }

    /** Valida el formulario. La contrasena es obligatoria solo al registrar. */
    private login llenarUsuario(boolean nuevo) {
        if (!Validacion.requeridos(this, txtNombreUsuario, "Nombre", txtLoginUsuario, "Usuario")) {
            return null;
        }
        String clave = new String(txtClaveUsuario.getPassword());
        String clave2 = new String(txtClave2Usuario.getPassword());
        if (nuevo && clave.isEmpty()) {
            Validacion.error(this, "Escribe una contraseña para el usuario nuevo.");
            txtClaveUsuario.requestFocusInWindow();
            return null;
        }
        if (!clave.isEmpty() && clave.length() < 6) {
            Validacion.error(this, "La contraseña debe tener al menos 6 caracteres.");
            txtClaveUsuario.requestFocusInWindow();
            return null;
        }
        if (!clave.equals(clave2)) {
            Validacion.error(this, "Las contraseñas no coinciden.");
            txtClave2Usuario.requestFocusInWindow();
            return null;
        }
        login u = new login();
        u.setId(nuevo ? 0 : idUsuarioSeleccionado());
        u.setNombre(txtNombreUsuario.getText().trim());
        u.setCorreo(txtLoginUsuario.getText().trim());
        u.setRol(String.valueOf(cbxRolUsuario.getSelectedItem()));
        u.setPass(clave);
        if (usuDao.ExisteUsuario(u.getCorreo(), u.getId())) {
            Validacion.error(this, "Ya existe un usuario \"" + u.getCorreo() + "\". Elige otro.");
            return null;
        }
        return u;
    }

    private void guardarUsuario() {
        login u = llenarUsuario(true);
        if (u == null) {
            return;
        }
        try {
            usuDao.RegistrarUsuario(u);
            Bitacora.registrar("Usuario registrado", u.getNombre() + " (" + u.getCorreo() + ", " + u.getRol() + ")");
            ListarUsuarios();
            LimpiarUsuario();
            Validacion.exito(this, "Usuario registrado. Ya puede iniciar sesión como \"" + u.getCorreo() + "\".");
        } catch (SQLException e) {
            Validacion.errorBD(this, "registrar el usuario", e);
        }
    }

    private void actualizarUsuario() {
        if (idUsuarioSeleccionado() == 0) {
            Validacion.error(this, "Selecciona un usuario de la tabla.");
            return;
        }
        login u = llenarUsuario(false);
        if (u == null) {
            return;
        }
        boolean yo = esUsuarioActual(u.getId());
        if (yo && !u.getRol().equals(usuario.getRol())) {
            Validacion.error(this, "No puedes cambiar tu propio rol.\nPídeselo a otro administrador.");
            return;
        }
        try {
            usuDao.ModificarUsuario(u);
            Bitacora.registrar("Usuario modificado", u.getNombre() + " (" + u.getCorreo() + ", " + u.getRol() + ")"
                    + (u.getPass().isEmpty() ? "" : " · contraseña cambiada"));
            if (yo) {
                usuario.setNombre(u.getNombre());
                usuario.setCorreo(u.getCorreo());
                actualizarSesion();
            }
            ListarUsuarios();
            LimpiarUsuario();
            Validacion.exito(this, "Usuario actualizado.");
        } catch (SQLException e) {
            Validacion.errorBD(this, "actualizar el usuario", e);
        }
    }

    private void eliminarUsuario() {
        int id = idUsuarioSeleccionado();
        if (id == 0) {
            Validacion.error(this, "Selecciona un usuario de la tabla.");
            return;
        }
        if (esUsuarioActual(id)) {
            Validacion.error(this, "No puedes eliminar el usuario con el que iniciaste sesión.");
            return;
        }
        if (Validacion.confirmar(this, "¿Eliminar al usuario \"" + txtNombreUsuario.getText()
                + "\"? Ya no podrá iniciar sesión.")) {
            try {
                usuDao.EliminarUsuario(id);
                Bitacora.registrar("Usuario eliminado", txtNombreUsuario.getText() + " (" + txtLoginUsuario.getText() + ")");
                ListarUsuarios();
                LimpiarUsuario();
            } catch (SQLException e) {
                Validacion.errorBD(this, "eliminar el usuario", e);
            }
        }
    }

    private void disenoUsuarios() {
        javax.swing.JLabel lNombre = new javax.swing.JLabel();
        javax.swing.JLabel lLogin = new javax.swing.JLabel();
        javax.swing.JLabel lRol = new javax.swing.JLabel();
        javax.swing.JLabel lClave2 = new javax.swing.JLabel();
        Tema.etiqueta(lNombre, "Nombre (aparece como vendedor)");
        Tema.etiqueta(lLogin, "Usuario para iniciar sesión");
        Tema.etiqueta(lRol, "Rol");
        Tema.etiqueta(lblClaveUsuario, "Contraseña");
        Tema.etiqueta(lClave2, "Confirmar contraseña");
        txtIdUsuario.setVisible(false);
        cbxRolUsuario.setToolTipText("Administrador: todo, incluidos Usuarios y Configuración. Vendedor: lo demás.");

        javax.swing.JButton guardar = new javax.swing.JButton(Tema.icono("/Img/Guardar_1.png", 18));
        javax.swing.JButton actualizar = new javax.swing.JButton(Tema.icono("/Img/editar_1.png", 18));
        javax.swing.JButton eliminar = new javax.swing.JButton(Tema.icono("/Img/borrar_1.png", 18));
        javax.swing.JButton limpiar = new javax.swing.JButton(Tema.icono("/Img/nuevo_1.png", 18));
        guardar.addActionListener(e -> guardarUsuario());
        actualizar.addActionListener(e -> actualizarUsuario());
        eliminar.addActionListener(e -> eliminarUsuario());
        limpiar.addActionListener(e -> LimpiarUsuario());

        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(TableUsuario);
        for (javax.swing.JComponent c : new javax.swing.JComponent[]{scroll, txtNombreUsuario, txtLoginUsuario,
            cbxRolUsuario, txtClaveUsuario, txtClave2Usuario}) {
            Tema.aplicar(c);
        }
        pantallaCatalogo(panelUsuarios, "Datos del usuario",
                new javax.swing.JLabel[]{lNombre, lLogin, lRol, lblClaveUsuario, lClave2},
                new javax.swing.JComponent[]{txtNombreUsuario, txtLoginUsuario, cbxRolUsuario,
                    txtClaveUsuario, txtClave2Usuario},
                new javax.swing.JButton[]{
                    accion(guardar, "Guardar", "Registrar un usuario nuevo", Tema.PRIMARIO_V),
                    accion(actualizar, "Actualizar", "Guardar cambios del usuario seleccionado", Tema.SECUNDARIO_V),
                    accion(eliminar, "Eliminar", "Eliminar el usuario seleccionado", Tema.PELIGRO_V),
                    accion(limpiar, "Limpiar", "Limpiar el formulario", Tema.SECUNDARIO_V)},
                null, scroll, txtIdUsuario);

        TableUsuario.setDefaultRenderer(Object.class, new Tema.CeldaRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable t, Object v,
                    boolean sel, boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(t, v, sel, foco, fila, col);
                if (col == 3 && login.ROL_ADMIN.equals(v)) {
                    setForeground(Tema.PRIMARIO);
                    setFont(Tema.fuenteSemi(13));
                }
                return this;
            }
        });
        TableUsuario.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int fila = TableUsuario.rowAtPoint(e.getPoint());
                if (fila < 0) {
                    return;
                }
                txtIdUsuario.setText(Formato.texto(TableUsuario.getValueAt(fila, 0)));
                txtNombreUsuario.setText(Formato.texto(TableUsuario.getValueAt(fila, 1)));
                txtLoginUsuario.setText(Formato.texto(TableUsuario.getValueAt(fila, 2)));
                cbxRolUsuario.setSelectedItem(Formato.texto(TableUsuario.getValueAt(fila, 3)));
                txtClaveUsuario.setText("");
                txtClave2Usuario.setText("");
                lblClaveUsuario.setText("Contraseña nueva (vacía = no cambiarla)");
            }
        });
    }

    private void disenoVentas() {
        btnPdfVentas.setText("Comprobante");
        btnPdfVentas.setIcon(Tema.icono("/Img/Pdf.png", 18));
        btnPdfVentas.setToolTipText("Abre el comprobante de la venta seleccionada");
        Tema.variante(btnPdfVentas, Tema.PRIMARIO_V);

        btnPdfVentas.setToolTipText("Abre el comprobante de la venta seleccionada (o haz doble clic en la fila)");

        // Tabla con fecha, forma de pago y estado; el total es numero (ordena bien)
        TableVentas.setModel(new DefaultTableModel(new String[]{"ID", "FECHA", "CLIENTE", "VENDEDOR", "PAGO", "ESTADO", "TOTAL"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int c) {
                return c == 0 ? Integer.class : c == 6 ? Double.class : Object.class;
            }
        });
        Tema.tabla(TableVentas);
        Tema.CeldaRenderer rVentas = Ui.rendererEstado(5, 6);
        TableVentas.setDefaultRenderer(Object.class, rVentas);
        TableVentas.setDefaultRenderer(Integer.class, rVentas);
        TableVentas.setDefaultRenderer(Double.class, rVentas);
        Ui.anchos(TableVentas, 45, 135, 190, 120, 200, 95, 100);

        fechaDesde = selectorFecha();
        fechaHasta = selectorFecha();
        javax.swing.JButton filtrar = new javax.swing.JButton("Filtrar");
        javax.swing.JButton quitar = new javax.swing.JButton("Limpiar");
        Tema.variante(filtrar, Tema.SECUNDARIO_V);
        Tema.variante(quitar, Tema.ENLACE_V);
        for (javax.swing.JButton b : new javax.swing.JButton[]{filtrar, quitar}) {
            b.setFont(Tema.fuenteSemi(13));
            b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        }
        filtrar.addActionListener(e -> ListarVentas());
        quitar.addActionListener(e -> {
            fechaDesde.setDate(null);
            fechaHasta.setDate(null);
            ListarVentas();
        });

        javax.swing.JPanel izq = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        izq.setOpaque(false);
        javax.swing.JTextField buscarVenta = Tema.buscador(TableVentas, "Buscar cliente o vendedor...");
        buscarVenta.setPreferredSize(new java.awt.Dimension(210, 36));
        izq.add(buscarVenta);
        izq.add(javax.swing.Box.createHorizontalStrut(8));
        izq.add(etiquetaFiltro("Desde"));
        izq.add(fechaDesde);
        izq.add(etiquetaFiltro("Hasta"));
        izq.add(fechaHasta);
        izq.add(filtrar);
        izq.add(quitar);

        javax.swing.JPanel barra = new javax.swing.JPanel(new java.awt.BorderLayout(12, 0));
        barra.setOpaque(false);
        barra.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 14, 0));
        barra.add(izq, java.awt.BorderLayout.CENTER);
        javax.swing.JButton ticket = Ui.boton("Ticket", "/Img/impresora.png", Tema.SECUNDARIO_V);
        ticket.setToolTipText("Ticket de 80 mm para impresora térmica");
        ticket.addActionListener(e -> {
            int id = idVentaSeleccionada();
            if (id > 0) {
                try {
                    ComprobantePDF.abrirTicket(id);
                } catch (IOException ex) {
                    Validacion.error(this, "No se pudo crear el ticket:\n" + ex.getMessage());
                }
            }
        });
        javax.swing.JButton pagos = Ui.boton("Ver pagos", "/Img/Dinero.png", Tema.SECUNDARIO_V);
        pagos.setToolTipText("Formas de pago, autorizaciones de tarjeta, cambio y abonos de la venta");
        pagos.addActionListener(e -> {
            int id = idVentaSeleccionada();
            if (id > 0) {
                Dialogos.pagosDeVenta(this, Vdao.BuscarVenta(id));
            }
        });
        javax.swing.JButton cancelar = Ui.boton("Cancelar venta", null, Tema.PELIGRO_V);
        cancelar.setToolTipText("Devuelve los productos al inventario; la venta queda en el historial como cancelada");
        cancelar.addActionListener(e -> cancelarVenta());
        cancelar.setVisible(esAdmin());

        javax.swing.JPanel pie = new javax.swing.JPanel(new java.awt.BorderLayout());
        pie.setOpaque(false);
        pie.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 0, 0));
        pie.add(Ui.fila(0, cancelar, txtIdVentas), java.awt.BorderLayout.WEST);
        txtIdVentas.setVisible(false);
        pie.add(Ui.filaDerecha(8, pagos, ticket, btnPdfVentas), java.awt.BorderLayout.EAST);

        jPanel4.removeAll();
        jPanel4.setLayout(new java.awt.BorderLayout());
        jPanel4.add(barra, java.awt.BorderLayout.NORTH);
        jPanel4.add(jScrollPane5, java.awt.BorderLayout.CENTER);
        jPanel4.add(pie, java.awt.BorderLayout.SOUTH);
    }

    private com.toedter.calendar.JDateChooser selectorFecha() {
        com.toedter.calendar.JDateChooser f = new com.toedter.calendar.JDateChooser();
        f.setDateFormatString("dd/MM/yyyy");
        f.setPreferredSize(new java.awt.Dimension(136, 36));
        f.setOpaque(false);
        Tema.aplicar(f);
        javax.swing.JComponent editor = (javax.swing.JComponent) f.getDateEditor().getUiComponent();
        editor.setBorder(new Tema.BordeCampo());
        editor.setFont(Tema.fuente(13));
        return f;
    }

    private javax.swing.JLabel etiquetaFiltro(String texto) {
        javax.swing.JLabel l = new javax.swing.JLabel(texto);
        l.setFont(Tema.fuenteSemi(13));
        l.setForeground(Tema.TEXTO_2);
        return l;
    }

    private void disenoNuevaVenta() {
        Tema.etiqueta(jLabel3, "Código");
        Tema.etiqueta(jLabel4, "Descripción");
        Tema.etiqueta(jLabel5, "Cantidad");
        Tema.etiqueta(jLabel6, "Precio");
        Tema.etiqueta(jLabel7, "Stock disponible");
        Tema.etiqueta(jLabel8, "Identificación");
        Tema.etiqueta(jLabel9, "Nombre del cliente (vacío = Público en general)");
        txtCodigoVentas.setToolTipText("Escanea o escribe el código (o parte del nombre) y presiona Enter. F2 = buscar");
        txtCantidadVenta.setToolTipText("Escribe la cantidad y presiona Enter para agregar");
        txtIdentificacionVenta.setToolTipText("Escribe la identificación y presiona Enter");

        // Precio e importe con formato de moneda (el valor guardado sigue siendo numero)
        TableVenta.setDefaultRenderer(Object.class, new Tema.CeldaRenderer(3, 4));

        btnEliminarVenta.setText("Quitar");
        btnEliminarVenta.setToolTipText("Quita el producto seleccionado de la venta");
        btnEliminarVenta.setFont(Tema.fuenteSemi(13));
        Tema.variante(btnEliminarVenta, Tema.SECUNDARIO_V);
        btnEliminarVenta.setForeground(Tema.PELIGRO);

        btnGenerarVenta.setText("Cobrar");
        btnGenerarVenta.setToolTipText("Elegir forma de pago, descuento y generar la venta");
        btnGenerarVenta.setIcon(Tema.icono(btnGenerarVenta.getIcon(), 22));
        btnGenerarVenta.setFont(Tema.fuenteSemi(15));
        btnGenerarVenta.setIconTextGap(10);
        btnGenerarVenta.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 22, 12, 22));
        Tema.variante(btnGenerarVenta, Tema.EXITO_V);

        Tema.etiqueta(jLabel10, "TOTAL A PAGAR");
        jLabel10.setFont(Tema.fuenteSemi(12));
        LabelTotal.setFont(Tema.fuenteNegrita(30));
        LabelTotal.setForeground(Tema.EXITO);
        LabelTotal.setText(Formato.dinero(Totalpagar));

        // ---- Tarjeta superior: busqueda de producto
        javax.swing.JPanel producto = Tema.tarjeta();
        producto.setLayout(new java.awt.GridBagLayout());
        producto.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 18, 18, 18));
        Object[][] columnas = {
            {jLabel3, txtCodigoVentas, 110, 0.0},
            {jLabel4, txtDescripcion, 260, 1.0},
            {jLabel5, txtCantidadVenta, 90, 0.0},
            {jLabel6, txtPrecioVenta, 100, 0.0},
            {jLabel7, txtStockDisponibleVenta, 120, 0.0}};
        java.awt.GridBagConstraints g = new java.awt.GridBagConstraints();
        g.anchor = java.awt.GridBagConstraints.WEST;
        g.fill = java.awt.GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < columnas.length; i++) {
            g.gridx = i == 0 ? 0 : i + 1;
            g.weightx = (Double) columnas[i][3];
            g.insets = new java.awt.Insets(0, i == 0 ? 0 : 12, 6, 0);
            g.gridy = 0;
            producto.add((javax.swing.JComponent) columnas[i][0], g);
            g.gridy = 1;
            g.insets = new java.awt.Insets(0, i == 0 ? 0 : 12, 0, 0);
            javax.swing.JComponent campo = (javax.swing.JComponent) columnas[i][1];
            campo.setPreferredSize(new java.awt.Dimension((Integer) columnas[i][2], 36));
            campo.setMinimumSize(new java.awt.Dimension((Integer) columnas[i][2], 36));
            producto.add(campo, g);
        }
        g.gridx = columnas.length + 1;
        g.gridy = 1;
        g.weightx = 0;
        g.fill = java.awt.GridBagConstraints.NONE;
        g.insets = new java.awt.Insets(0, 12, 0, 0);
        btnEliminarVenta.setPreferredSize(new java.awt.Dimension(90, 36));
        producto.add(btnEliminarVenta, g);
        g.gridx = 1;
        g.gridy = 1;
        g.insets = new java.awt.Insets(0, 6, 0, 0);
        javax.swing.JButton buscar = Ui.boton("", "/Img/lupa.png", Tema.SECUNDARIO_V);
        buscar.setToolTipText("Buscar producto o servicio por nombre (F2)");
        buscar.setPreferredSize(new java.awt.Dimension(40, 36));
        buscar.addActionListener(e -> buscarEnVenta(""));
        producto.add(buscar, g);
        txtCodigoVentas.getInputMap().put(javax.swing.KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "buscarNombre");
        txtCodigoVentas.getActionMap().put("buscarNombre", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                buscarEnVenta("");
            }
        });
        g.gridy = 0;
        g.gridx = columnas.length + 2;
        g.gridx++;
        producto.add(txtIdProducto, g); // oculto

        // ---- Tarjeta inferior: cliente y total
        javax.swing.JPanel pie = Tema.tarjeta();
        pie.setLayout(new java.awt.GridBagLayout());
        pie.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 18, 16, 18));
        g = new java.awt.GridBagConstraints();
        g.anchor = java.awt.GridBagConstraints.WEST;
        g.fill = java.awt.GridBagConstraints.HORIZONTAL;
        g.gridy = 0;
        g.gridx = 0;
        g.insets = new java.awt.Insets(0, 0, 6, 0);
        pie.add(jLabel8, g);
        g.gridx = 1;
        g.insets = new java.awt.Insets(0, 12, 6, 0);
        pie.add(jLabel9, g);
        g.gridy = 1;
        g.gridx = 0;
        g.insets = new java.awt.Insets(0, 0, 0, 0);
        txtIdentificacionVenta.setPreferredSize(new java.awt.Dimension(150, 36));
        txtIdentificacionVenta.setMinimumSize(new java.awt.Dimension(150, 36));
        pie.add(txtIdentificacionVenta, g);
        g.gridx = 1;
        g.insets = new java.awt.Insets(0, 12, 0, 0);
        txtNombreCliente.setPreferredSize(new java.awt.Dimension(240, 36));
        txtNombreCliente.setMinimumSize(new java.awt.Dimension(180, 36));
        pie.add(txtNombreCliente, g);

        // Campos auxiliares del cliente: se siguen llenando, pero no se muestran
        for (javax.swing.JComponent c : new javax.swing.JComponent[]{txtTelefonoCV, txtDireccionCV, txtRazonCV}) {
            c.setVisible(false);
            g.gridx++;
            pie.add(c, g);
        }

        g.gridx++;
        g.weightx = 1;
        pie.add(javax.swing.Box.createHorizontalGlue(), g);

        javax.swing.JPanel total = new javax.swing.JPanel();
        total.setOpaque(false);
        total.setLayout(new javax.swing.BoxLayout(total, javax.swing.BoxLayout.Y_AXIS));
        jLabel10.setAlignmentX(RIGHT_ALIGNMENT);
        LabelTotal.setAlignmentX(RIGHT_ALIGNMENT);
        total.add(jLabel10);
        total.add(LabelTotal);
        g.gridx++;
        g.gridy = 0;
        g.gridheight = 2;
        g.weightx = 0;
        g.fill = java.awt.GridBagConstraints.NONE;
        g.anchor = java.awt.GridBagConstraints.EAST;
        g.insets = new java.awt.Insets(0, 12, 0, 20);
        pie.add(total, g);
        g.gridx++;
        g.insets = new java.awt.Insets(0, 0, 0, 10);
        javax.swing.JButton cotizar = Ui.boton("Cotizar", "/Img/cotizaciones.png", Tema.SECUNDARIO_V);
        cotizar.setToolTipText("Guarda los productos como cotización (PDF) sin descontar inventario");
        cotizar.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 16, 12, 16));
        cotizar.setFont(Tema.fuenteSemi(14));
        cotizar.addActionListener(e -> cotizar());
        pie.add(cotizar, g);
        g.gridx++;
        g.insets = new java.awt.Insets(0, 0, 0, 0);
        pie.add(btnGenerarVenta, g);

        // Aviso cuando se esta cobrando una cotizacion u orden de servicio
        bannerOrigen.setOpaque(true);
        bannerOrigen.setBackground(new java.awt.Color(0xEFF6FF));
        bannerOrigen.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xBFDBFE)),
                javax.swing.BorderFactory.createEmptyBorder(6, 14, 6, 8)));
        lblOrigen.setFont(Tema.fuenteSemi(13));
        lblOrigen.setForeground(new java.awt.Color(0x1D4ED8));
        javax.swing.JButton desvincular = Ui.boton("Desvincular", null, Tema.ENLACE_V);
        desvincular.setToolTipText("Seguir con la venta sin marcar la cotización u orden como vendida");
        desvincular.addActionListener(e -> quitarOrigen());
        bannerOrigen.add(lblOrigen, java.awt.BorderLayout.CENTER);
        bannerOrigen.add(desvincular, java.awt.BorderLayout.EAST);
        bannerOrigen.setVisible(false);
        javax.swing.JPanel arriba = new javax.swing.JPanel(new java.awt.BorderLayout(0, 10));
        arriba.setOpaque(false);
        arriba.add(bannerOrigen, java.awt.BorderLayout.NORTH);
        arriba.add(producto, java.awt.BorderLayout.CENTER);

        jPanel8.removeAll();
        jPanel8.setLayout(new java.awt.BorderLayout(0, 14));
        jPanel8.add(arriba, java.awt.BorderLayout.NORTH);
        jPanel8.add(jScrollPane1, java.awt.BorderLayout.CENTER);
        jPanel8.add(pie, java.awt.BorderLayout.SOUTH);
    }

    private void disenoConfiguracion() {
        // Se reorganiza en una tarjeta centrada de dos columnas.
        jPanel3.removeAll();
        jPanel3.setLayout(new java.awt.GridBagLayout());

        javax.swing.JPanel tarjeta = Tema.tarjeta();
        tarjeta.setLayout(new java.awt.GridBagLayout());
        tarjeta.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 32, 28, 32));

        jLabel32.setText("Datos de la empresa");
        jLabel32.setFont(Tema.fuenteNegrita(20));
        jLabel32.setForeground(Tema.TEXTO);
        javax.swing.JLabel ayuda = new javax.swing.JLabel("Esta información se imprime en los comprobantes de venta.");
        ayuda.setFont(Tema.fuente(13));
        ayuda.setForeground(Tema.TEXTO_2);

        Tema.etiqueta(jLabel27, "RFC");
        Tema.etiqueta(jLabel28, "Nombre");
        Tema.etiqueta(jLabel29, "Teléfono");
        Tema.etiqueta(jLabel30, "Dirección");
        Tema.etiqueta(jLabel31, "Razón social");

        java.awt.GridBagConstraints g = new java.awt.GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        g.anchor = java.awt.GridBagConstraints.WEST;
        g.fill = java.awt.GridBagConstraints.HORIZONTAL;
        tarjeta.add(jLabel32, g);
        g.gridy = 1;
        g.insets = new java.awt.Insets(4, 0, 22, 0);
        tarjeta.add(ayuda, g);

        g.gridwidth = 1;
        g.weightx = 1;
        campoConfig(tarjeta, g, 0, 2, jLabel27, txtRucConfig);
        campoConfig(tarjeta, g, 1, 2, jLabel28, txtNombreConfig);
        campoConfig(tarjeta, g, 0, 4, jLabel29, txtTelefonoConfig);
        campoConfig(tarjeta, g, 1, 4, jLabel30, txtDireccionConfig);
        campoConfig(tarjeta, g, 0, 6, jLabel31, txtRazonConfig);
        g.gridx = 1;
        g.gridy = 7;
        tarjeta.add(txtIdConfig, g); // oculto
        g.gridy = 8;
        g.weighty = 1;
        tarjeta.add(javax.swing.Box.createGlue(), g);

        // ---- Segunda tarjeta: IVA, comisiones, formato y respaldo
        javax.swing.JPanel cobro = Tema.tarjeta();
        cobro.setLayout(new java.awt.BorderLayout());
        cobro.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 28, 28, 28));
        for (javax.swing.JComponent c : new javax.swing.JComponent[]{txtIvaConfig, txtComDebitoConfig, txtComCreditoConfig,
            cbxFormatoConfig, chkPreciosConIva}) {
            Tema.aplicar(c);
        }
        chkPreciosConIva.setOpaque(false);
        chkPreciosConIva.setFont(Tema.fuente(13));
        chkPreciosConIva.setForeground(Tema.TEXTO);
        chkPreciosConIva.setToolTipText("Marcado: el precio de cada producto ya trae el IVA y el comprobante lo desglosa. "
                + "Sin marcar: el IVA se suma al cobrar.");
        txtComDebitoConfig.setToolTipText("Lo que cobra la terminal bancaria por cada pago con tarjeta de débito");
        txtComCreditoConfig.setToolTipText("Lo que cobra la terminal bancaria por cada pago con tarjeta de crédito");
        cbxFormatoConfig.setToolTipText("Comprobante que se abre al terminar una venta");
        javax.swing.JButton respaldo = Ui.boton("Respaldar base de datos", "/Img/Guardar_1.png", Tema.SECUNDARIO_V);
        respaldo.addActionListener(e -> respaldar());
        javax.swing.JLabel tCobro = new javax.swing.JLabel("Ventas y cobro");
        tCobro.setFont(Tema.fuenteNegrita(20));
        tCobro.setForeground(Tema.TEXTO);
        javax.swing.JLabel tRespaldo = new javax.swing.JLabel("Respaldo");
        tRespaldo.setFont(Tema.fuenteNegrita(16));
        tRespaldo.setForeground(Tema.TEXTO);
        cobro.add(Ui.columna(12,
                tCobro,
                Ui.ayuda("IVA, comisiones de la terminal y comprobante"),
                Ui.rejilla(2, 10, Ui.campo("IVA (%)", txtIvaConfig, 0), Ui.campo("Comprobante", cbxFormatoConfig, 0)),
                chkPreciosConIva,
                Ui.rejilla(2, 10, Ui.campo("Comisión débito (%)", txtComDebitoConfig, 0),
                        Ui.campo("Comisión crédito (%)", txtComCreditoConfig, 0)),
                Ui.ayuda("La tarjeta nunca se guarda completa: solo"),
                Ui.ayuda("la autorización y, opcional, los últimos 4 dígitos."),
                (javax.swing.JComponent) javax.swing.Box.createVerticalStrut(6),
                tRespaldo,
                Ui.ayuda("Copia de toda la información en un archivo .sql"),
                Ui.fila(0, respaldo)), java.awt.BorderLayout.NORTH);

        btnActualizarConfig.setText("Guardar cambios");
        Tema.variante(btnActualizarConfig, Tema.PRIMARIO_V);

        // Mismo alto para las dos tarjetas: el de la mas alta
        int alto = Math.max(tarjeta.getPreferredSize().height, cobro.getPreferredSize().height);
        tarjeta.setPreferredSize(new java.awt.Dimension(470, alto));
        cobro.setPreferredSize(new java.awt.Dimension(400, alto));
        java.awt.GridBagConstraints p = new java.awt.GridBagConstraints();
        p.gridy = 0;
        p.fill = java.awt.GridBagConstraints.BOTH;
        p.weighty = 0;
        p.gridx = 0;
        p.insets = new java.awt.Insets(0, 0, 0, 16);
        jPanel3.add(tarjeta, p);
        p.gridx = 1;
        p.insets = new java.awt.Insets(0, 0, 0, 0);
        jPanel3.add(cobro, p);
        p.gridx = 0;
        p.gridy = 1;
        p.gridwidth = 2;
        p.fill = java.awt.GridBagConstraints.NONE;
        p.anchor = java.awt.GridBagConstraints.EAST;
        p.insets = new java.awt.Insets(16, 0, 0, 0);
        jPanel3.add(btnActualizarConfig, p);
    }

    private void campoConfig(javax.swing.JPanel tarjeta, java.awt.GridBagConstraints g,
            int col, int fila, javax.swing.JLabel etiqueta, javax.swing.JTextField campo) {
        g.gridx = col;
        g.gridy = fila;
        g.fill = java.awt.GridBagConstraints.HORIZONTAL;
        g.insets = new java.awt.Insets(0, col == 0 ? 0 : 10, 6, col == 0 ? 10 : 0);
        tarjeta.add(etiqueta, g);
        g.gridy = fila + 1;
        g.insets = new java.awt.Insets(0, col == 0 ? 0 : 10, 16, col == 0 ? 10 : 0);
        campo.setPreferredSize(new java.awt.Dimension(240, 36));
        tarjeta.add(campo, g);
    }

    // =====================================================================
    //  VENTA: busqueda, cliente, cotizacion, origen y cancelacion
    // =====================================================================

    /** RFC generico de "Publico en general" (venta de mostrador). */
    private static final String PUBLICO_GENERAL = "XAXX010101000";
    private final javax.swing.JPanel bannerOrigen = new javax.swing.JPanel(new java.awt.BorderLayout(10, 0));
    private final javax.swing.JLabel lblOrigen = new javax.swing.JLabel();
    /** Cotizacion u orden que se esta cobrando (null si es una venta normal). */
    private String origenVenta;
    private int idOrigenVenta;

    /**
     * Busca por codigo o codigo de barras; si no existe (o esta vacio) abre
     * la busqueda por nombre.
     */
    private void buscarEnVenta(String cod) {
        if (!cod.isEmpty()) {
            pro = prodao.BuscarPro(cod);
            Servicio s = pro.getNombre() == null ? servDao.BuscarServicio(cod) : null;
            if (pro.getNombre() != null || s != null) {
                ponerEnVenta(pro, s);
                return;
            }
        }
        Object[] fila = DialogoBuscar.elegir(this, cod, true);
        if (fila == null) {
            txtCodigoVentas.requestFocusInWindow();
            txtCodigoVentas.selectAll();
            return;
        }
        String codigo = String.valueOf(fila[1]);
        pro = prodao.BuscarPro(codigo);
        ponerEnVenta(pro, pro.getNombre() == null ? servDao.BuscarServicio(codigo) : null);
    }

    private void ponerEnVenta(Productos p, Servicio s) {
        if (p.getNombre() == null && s == null) {
            LimpiarVenta();
            return;
        }
        ventaEsServicio = s != null;
        if (ventaEsServicio) {
            txtCodigoVentas.setText(s.getCodigo());
            txtDescripcion.setText(s.getNombre());
            txtPrecioVenta.setText(String.valueOf(s.getPrecio()));
            txtStockDisponibleVenta.setText("No aplica");
        } else {
            txtCodigoVentas.setText(p.getCodigo());
            txtDescripcion.setText(p.getNombre());
            txtPrecioVenta.setText(String.valueOf(p.getPrecio()));
            txtStockDisponibleVenta.setText(String.valueOf(p.getStock()));
        }
        txtCantidadVenta.setText("1");
        txtCantidadVenta.requestFocus();
        txtCantidadVenta.selectAll();
    }

    private void ponerCliente(Cliente c) {
        cl = c;
        txtIdentificacionVenta.setText(Formato.texto(c.getDni()));
        txtNombreCliente.setText(c.getNombre());
        txtTelefonoCV.setText(Formato.texto(c.getTelefono()));
        txtDireccionCV.setText(Formato.texto(c.getDireccion()));
        txtRazonCV.setText(Formato.texto(c.getRazon()));
    }

    /** Renglones de la tabla de Nueva venta. */
    private List<Detalle> detalleVenta() {
        List<Detalle> detalle = new ArrayList<>();
        DefaultTableModel m = (DefaultTableModel) TableVenta.getModel();
        for (int i = 0; i < m.getRowCount(); i++) {
            Detalle d = new Detalle();
            d.setCod_pro(m.getValueAt(i, 0).toString());
            d.setDescripcion(m.getValueAt(i, 1).toString());
            d.setCantidad(Integer.parseInt(m.getValueAt(i, 2).toString()));
            d.setPrecio(Double.parseDouble(m.getValueAt(i, 3).toString()));
            detalle.add(d);
        }
        return detalle;
    }

    /** Guarda lo que hay en Nueva venta como cotizacion (no descuenta inventario). */
    private void cotizar() {
        if (TableVenta.getRowCount() == 0) {
            Validacion.error(this, "Agrega productos o servicios para cotizar.");
            return;
        }
        String nombre = txtNombreCliente.getText().trim();
        if (nombre.isEmpty()) {
            nombre = JOptionPane.showInputDialog(this, "¿A nombre de quién es la cotización?\n"
                    + "(Si el cliente está registrado, búscalo antes por su identificación.)", "Cotizar",
                    JOptionPane.QUESTION_MESSAGE);
            if (nombre == null) {
                return;
            }
            nombre = nombre.trim().isEmpty() ? "Público en general" : nombre.trim();
        }
        Cotizacion c = new Cotizacion();
        c.setIdCliente(txtNombreCliente.getText().trim().isEmpty() ? 0 : cl.getId());
        c.setCliente(nombre);
        c.setVendedor(nombreVendedor());
        c.setTotal(prodao.BuscarDatos().totalDe(Totalpagar));
        c.setVigenciaDias(15);
        c.setDetalle(detalleVenta());
        try {
            new DocumentosDAO().GuardarCotizacion(c);
        } catch (SQLException e) {
            Validacion.errorBD(this, "guardar la cotización", e);
            return;
        }
        Bitacora.registrar("Cotización", "Cotización N.º " + c.getId() + " para " + nombre + " por " + Formato.dinero(c.getTotal()));
        try {
            ComprobantePDF.abrirArchivo(ComprobantePDF.cotizacion(c.getId()));
        } catch (IOException e) {
            Validacion.error(this, "La cotización se guardó, pero no se pudo crear el PDF:\n" + e.getMessage());
        }
        if (Validacion.confirmar(this, "Cotización N.º " + c.getId() + " guardada (válida 15 días).\n"
                + "La encuentras en Cotizaciones para convertirla en venta.\n\n¿Limpiar la venta actual?")) {
            LimpiarTableVenta();
            LimpiarVenta();
            LimpiarClienteventa();
            quitarOrigen();
        }
    }

    @Override
    public void cargarEnVenta(String dniCliente, String nombreCliente, List<Detalle> renglones, String origen, int idOrigen) {
        if (TableVenta.getRowCount() > 0 && !Validacion.confirmar(this,
                "Hay productos en Nueva venta. ¿Reemplazarlos por los de la " + origen + " N.º " + idOrigen + "?")) {
            return;
        }
        LimpiarTableVenta();
        LimpiarVenta();
        LimpiarClienteventa();
        DefaultTableModel m = (DefaultTableModel) TableVenta.getModel();
        StringBuilder faltantes = new StringBuilder();
        for (Detalle d : renglones) {
            Productos p = prodao.BuscarPro(d.getCod_pro());
            if (p.getNombre() != null && p.getStock() < d.getCantidad()) {
                faltantes.append("\n• ").append(d.getDescripcion()).append(": pide ").append(d.getCantidad())
                        .append(", hay ").append(p.getStock());
            }
            m.addRow(new Object[]{d.getCod_pro(), d.getDescripcion(), d.getCantidad(), d.getPrecio(),
                d.getCantidad() * d.getPrecio()});
        }
        TotalPagar();
        Cliente c = dniCliente == null || dniCliente.trim().isEmpty() ? null : Client.BuscarCliente(dniCliente);
        if (c != null && c.getNombre() != null) {
            ponerCliente(c);
        } else if (nombreCliente != null && !nombreCliente.trim().isEmpty()) {
            cl = new Cliente();
            cl.setNombre(nombreCliente.trim());
            txtNombreCliente.setText(nombreCliente.trim());
        }
        origenVenta = origen;
        idOrigenVenta = idOrigen;
        lblOrigen.setText("Cobrando la " + origen + " N.º " + idOrigen + ". Al cobrar se marcará como "
                + (Navegador.COTIZACION.equals(origen) ? "vendida." : "terminada."));
        bannerOrigen.setVisible(true);
        mostrar(5);
        if (faltantes.length() > 0) {
            Validacion.error(this, "No hay existencias suficientes de:" + faltantes
                    + "\n\nQuita o ajusta esos renglones (o registra una entrada de mercancía) antes de cobrar.");
        }
    }

    private void quitarOrigen() {
        origenVenta = null;
        idOrigenVenta = 0;
        bannerOrigen.setVisible(false);
    }

    private int idVentaSeleccionada() {
        int fila = TableVentas.getSelectedRow();
        if (fila < 0) {
            Validacion.error(this, "Selecciona una venta de la tabla.");
            return 0;
        }
        return Integer.parseInt(TableVentas.getValueAt(fila, 0).toString());
    }

    /** Cancela la venta seleccionada: regresa los productos al inventario y queda en el historial. */
    private void cancelarVenta() {
        if (!esAdmin()) {
            return;
        }
        int id = idVentaSeleccionada();
        if (id == 0) {
            return;
        }
        Venta v = Vdao.BuscarVenta(id);
        if (v == null) {
            return;
        }
        if (v.esCancelada()) {
            Validacion.error(this, "La venta N.º " + id + " ya está cancelada.");
            return;
        }
        String motivo = (String) JOptionPane.showInputDialog(this, "Cancelar la venta N.º " + id + " de " + v.getCliente()
                + " por " + Formato.dinero(v.getTotal()) + ".\nLos productos regresarán al inventario y la venta quedará "
                + "en el historial como cancelada.\n\nMotivo de la cancelación:", "Cancelar venta",
                JOptionPane.WARNING_MESSAGE, null, null, "");
        if (motivo == null) {
            return;
        }
        if (motivo.trim().isEmpty()) {
            Validacion.error(this, "Escribe el motivo de la cancelación.");
            return;
        }
        try {
            Vdao.CancelarVenta(id, motivo.trim(), nombreVendedor());
        } catch (SQLException e) {
            Validacion.errorBD(this, "cancelar la venta (no se cambió nada)", e);
            return;
        }
        Bitacora.registrar("Venta cancelada", "Venta N.º " + id + " de " + v.getCliente() + " por "
                + Formato.dinero(v.getTotal()) + ". Motivo: " + motivo.trim());
        ListarVentas();
        Validacion.exito(this, "Venta N.º " + id + " cancelada. Los productos regresaron al inventario."
                + (v.getPagado() > 0.004 ? "\nDevuelve al cliente lo que pagó: " + Formato.dinero(v.getPagado()) + "." : ""));
    }

    private Double porcentajeConfig(javax.swing.JTextField campo, String nombre) {
        Double v = campo.getText().trim().isEmpty() ? Double.valueOf(0) : Ui.leer(campo);
        if (v == null || v < 0 || v > 100) {
            Validacion.error(this, "\"" + nombre + "\" debe ser un porcentaje entre 0 y 100.");
            campo.requestFocusInWindow();
            return null;
        }
        return v;
    }

    /** Guarda un respaldo completo de la base de datos en un archivo .sql. */
    private void respaldar() {
        javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
        fc.setDialogTitle("Guardar respaldo de la base de datos");
        fc.setSelectedFile(new java.io.File(System.getProperty("user.home"), Respaldo.nombreSugerido()));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivo SQL (*.sql)", "sql"));
        if (fc.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;
        }
        java.io.File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".sql")) {
            f = new java.io.File(f.getPath() + ".sql");
        }
        if (f.exists() && !Validacion.confirmar(this, "El archivo " + f.getName() + " ya existe. ¿Reemplazarlo?")) {
            return;
        }
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        try {
            int n = Respaldo.generar(f);
            Bitacora.registrar("Respaldo", f.getName() + " · " + n + " registros");
            Validacion.exito(this, "Respaldo creado con " + n + " registros:\n" + f.getAbsolutePath()
                    + "\n\nPara restaurarlo, impórtalo en phpMyAdmin (pestaña Importar) sobre una base vacía.");
        } catch (SQLException | IOException e) {
            Validacion.error(this, "No se pudo crear el respaldo:\n" + e.getMessage());
        } finally {
            setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel LabelTotal;
    private javax.swing.JLabel LabelVendedor;
    private javax.swing.JTable TableCliente;
    private javax.swing.JTable TableProducto;
    private javax.swing.JTable TableProveedor;
    private javax.swing.JTable TableVenta;
    private javax.swing.JTable TableVentas;
    private javax.swing.JButton btnActualizarConfig;
    private javax.swing.JButton btnClientes;
    private javax.swing.JButton btnConfig;
    private javax.swing.JButton btnEditarCliente;
    private javax.swing.JButton btnEditarPro;
    private javax.swing.JButton btnEditarProveedoor;
    private javax.swing.JButton btnEliminarCliente;
    private javax.swing.JButton btnEliminarPro;
    private javax.swing.JButton btnEliminarProveedor;
    private javax.swing.JButton btnEliminarVenta;
    private javax.swing.JButton btnExcelPro;
    private javax.swing.JButton btnGenerarVenta;
    private javax.swing.JButton btnGuardarCliente;
    private javax.swing.JButton btnGuardarPro;
    private javax.swing.JButton btnGuardarProveedoor;
    private javax.swing.JButton btnNuevaVenta;
    private javax.swing.JButton btnNuevoCliente;
    private javax.swing.JButton btnNuevoPro;
    private javax.swing.JButton btnNuevoProveedoor;
    private javax.swing.JButton btnPdfVentas;
    private javax.swing.JButton btnProductos;
    private javax.swing.JButton btnProovedor;
    private javax.swing.JButton btnVentas;
    private javax.swing.JComboBox<String> cbxProveedoorPro;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTextField txtCantidadPro;
    private javax.swing.JTextField txtCantidadVenta;
    private javax.swing.JTextField txtCodigoPro;
    private javax.swing.JTextField txtCodigoVentas;
    private javax.swing.JTextField txtDescripcion;
    private javax.swing.JTextField txtDescripcionPro;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtDireccionCV;
    private javax.swing.JTextField txtDireccionConfig;
    private javax.swing.JTextField txtDireccionProveedor;
    private javax.swing.JTextField txtIdCliente;
    private javax.swing.JTextField txtIdConfig;
    private javax.swing.JTextField txtIdPro;
    private javax.swing.JTextField txtIdProducto;
    private javax.swing.JTextField txtIdProveedor;
    private javax.swing.JTextField txtIdVentas;
    private javax.swing.JTextField txtIdentificacionCliente;
    private javax.swing.JTextField txtIdentificacionVenta;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtNombreCliente;
    private javax.swing.JTextField txtNombreConfig;
    private javax.swing.JTextField txtNombreProveedor;
    private javax.swing.JTextField txtPrecioPro;
    private javax.swing.JTextField txtPrecioVenta;
    private javax.swing.JTextField txtRazonCV;
    private javax.swing.JTextField txtRazonConfig;
    private javax.swing.JTextField txtRazonSocialCliente;
    private javax.swing.JTextField txtRazonSocialProveedor;
    private javax.swing.JTextField txtRucConfig;
    private javax.swing.JTextField txtRucProveedor;
    private javax.swing.JTextField txtStockDisponibleVenta;
    private javax.swing.JTextField txtTelefonoCV;
    private javax.swing.JTextField txtTelefonoCliente;
    private javax.swing.JTextField txtTelefonoConfig;
    private javax.swing.JTextField txtTelefonoProveedor;
    // End of variables declaration//GEN-END:variables
}

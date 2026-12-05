package Modelo;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/** Cotizacion para un cliente (tablas "cotizaciones" y "cotizacion_detalle"). */
public class Cotizacion {

    public static final String PENDIENTE = "Pendiente";
    public static final String VENDIDA = "Vendida";

    private int id;
    private Date fecha;
    private int idCliente;
    private String cliente;
    private String vendedor;
    private double total;
    private int vigenciaDias = 15;
    private String estado = PENDIENTE;
    private int idVenta;
    private List<Detalle> detalle = new ArrayList<>();

    public Date getVence() {
        Calendar c = Calendar.getInstance();
        c.setTime(fecha == null ? new Date() : fecha);
        c.add(Calendar.DAY_OF_MONTH, vigenciaDias);
        return c.getTime();
    }

    public boolean estaVencida() {
        return PENDIENTE.equals(estado) && getVence().before(new Date());
    }

    /** Estado para mostrar: Pendiente, Vencida o Vendida. */
    public String getEstadoVisible() {
        return estaVencida() ? "Vencida" : estado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public String getVendedor() {
        return vendedor;
    }

    public void setVendedor(String vendedor) {
        this.vendedor = vendedor;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public int getVigenciaDias() {
        return vigenciaDias;
    }

    public void setVigenciaDias(int vigenciaDias) {
        this.vigenciaDias = vigenciaDias;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    public List<Detalle> getDetalle() {
        return detalle;
    }

    public void setDetalle(List<Detalle> detalle) {
        this.detalle = detalle;
    }
}

package Modelo;

import java.util.Date;

/**
 * Pago de una venta (tabla "pagos"). Una venta puede tener varios (pago
 * mixto) y, si fue a credito, abonos posteriores.
 *
 * Nunca se guarda el numero completo de la tarjeta, su vencimiento ni el
 * codigo de seguridad: solo el numero de autorizacion del voucher y,
 * opcionalmente, los ultimos 4 digitos.
 */
public class Pago {

    public static final String EFECTIVO = "Efectivo";
    public static final String DEBITO = "Tarjeta de débito";
    public static final String CREDITO = "Tarjeta de crédito";
    public static final String TRANSFERENCIA = "Transferencia";
    public static final String[] FORMAS = {EFECTIVO, DEBITO, CREDITO, TRANSFERENCIA};

    private int id;
    private int idVenta;
    private Date fecha;
    private String forma = EFECTIVO;
    private double monto;        // lo que se abona a la venta
    private double recibido;     // efectivo que entrego el cliente
    private double cambio;
    private String autorizacion; // autorizacion del voucher o referencia de la transferencia
    private String ultimos4;
    private double comision;
    private boolean abono;
    private String usuario;

    public boolean esTarjeta() {
        return DEBITO.equals(forma) || CREDITO.equals(forma);
    }

    /** Texto corto para comprobantes: "Tarjeta de débito ****1234 Aut. 123456". */
    public String descripcion() {
        StringBuilder sb = new StringBuilder(forma);
        if (ultimos4 != null && !ultimos4.isEmpty()) {
            sb.append(" ****").append(ultimos4);
        }
        if (autorizacion != null && !autorizacion.isEmpty()) {
            sb.append(TRANSFERENCIA.equals(forma) ? " Ref. " : " Aut. ").append(autorizacion);
        }
        return sb.toString();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getForma() {
        return forma;
    }

    public void setForma(String forma) {
        this.forma = forma;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public double getRecibido() {
        return recibido;
    }

    public void setRecibido(double recibido) {
        this.recibido = recibido;
    }

    public double getCambio() {
        return cambio;
    }

    public void setCambio(double cambio) {
        this.cambio = cambio;
    }

    public String getAutorizacion() {
        return autorizacion;
    }

    public void setAutorizacion(String autorizacion) {
        this.autorizacion = autorizacion;
    }

    public String getUltimos4() {
        return ultimos4;
    }

    public void setUltimos4(String ultimos4) {
        this.ultimos4 = ultimos4;
    }

    public double getComision() {
        return comision;
    }

    public void setComision(double comision) {
        this.comision = comision;
    }

    public boolean isAbono() {
        return abono;
    }

    public void setAbono(boolean abono) {
        this.abono = abono;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }
}

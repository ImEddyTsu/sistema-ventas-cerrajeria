package Modelo;

/** Datos de la empresa y opciones de venta (tabla "config", una sola fila). */
public class Config {

    public static final String CARTA = "Carta";
    public static final String TICKET = "Ticket";

    private int id;
    private String ruc;
    private String nombre;
    private String Telefono;
    private String direccion;
    private String razon;
    private double ivaPorcentaje = 16;
    private boolean preciosConIva = true;
    private double comisionDebito;
    private double comisionCredito;
    private String formatoComprobante = CARTA;

    public Config() {
    }

    public Config(int id, String ruc, String nombre, String Telefono, String direccion, String razon) {
        this.id = id;
        this.ruc = ruc;
        this.nombre = nombre;
        this.Telefono = Telefono;
        this.direccion = direccion;
        this.razon = razon;
    }

    /**
     * IVA contenido en un importe. Si los precios ya incluyen IVA se desglosa
     * del importe; si no, se calcula sobre el importe.
     */
    public double ivaDe(double importe) {
        double t = ivaPorcentaje / 100.0;
        return preciosConIva ? importe - importe / (1 + t) : importe * t;
    }

    /** Lo que paga el cliente por un importe (le suma el IVA si los precios no lo incluyen). */
    public double totalDe(double importe) {
        return preciosConIva ? importe : importe + ivaDe(importe);
    }

    /** Comision (en dinero) que cobra la terminal por un pago con tarjeta. */
    public double comisionDe(String forma, double monto) {
        if (Pago.DEBITO.equals(forma)) {
            return monto * comisionDebito / 100.0;
        }
        if (Pago.CREDITO.equals(forma)) {
            return monto * comisionCredito / 100.0;
        }
        return 0;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRuc() {
        return ruc;
    }

    public void setRuc(String ruc) {
        this.ruc = ruc;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return Telefono;
    }

    public void setTelefono(String Telefono) {
        this.Telefono = Telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getRazon() {
        return razon;
    }

    public void setRazon(String razon) {
        this.razon = razon;
    }

    public double getIvaPorcentaje() {
        return ivaPorcentaje;
    }

    public void setIvaPorcentaje(double ivaPorcentaje) {
        this.ivaPorcentaje = ivaPorcentaje;
    }

    public boolean isPreciosConIva() {
        return preciosConIva;
    }

    public void setPreciosConIva(boolean preciosConIva) {
        this.preciosConIva = preciosConIva;
    }

    public double getComisionDebito() {
        return comisionDebito;
    }

    public void setComisionDebito(double comisionDebito) {
        this.comisionDebito = comisionDebito;
    }

    public double getComisionCredito() {
        return comisionCredito;
    }

    public void setComisionCredito(double comisionCredito) {
        this.comisionCredito = comisionCredito;
    }

    public String getFormatoComprobante() {
        return formatoComprobante;
    }

    public void setFormatoComprobante(String formatoComprobante) {
        this.formatoComprobante = formatoComprobante;
    }
}

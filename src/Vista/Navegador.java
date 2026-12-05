package Vista;

import Modelo.Detalle;
import java.util.List;

/** Lo que las pantallas secundarias necesitan de la ventana principal. */
interface Navegador {

    String COTIZACION = "cotización";
    String ORDEN = "orden de servicio";

    /**
     * Abre Nueva venta con estos renglones y este cliente, para cobrarlos.
     * Al generar la venta se marca el origen (cotizacion u orden) como vendido.
     */
    void cargarEnVenta(String dniCliente, String nombreCliente, List<Detalle> renglones, String origen, int idOrigen);

    boolean esAdmin();
}

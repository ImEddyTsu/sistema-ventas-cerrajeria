package Modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Formas de pago y el texto que sale en los comprobantes. */
class PagoTest {

    private static Pago pago(String forma, String ultimos4, String autorizacion) {
        Pago p = new Pago();
        p.setForma(forma);
        p.setUltimos4(ultimos4);
        p.setAutorizacion(autorizacion);
        return p;
    }

    @Test
    @DisplayName("Solo debito y credito cuentan como tarjeta")
    void esTarjeta() {
        assertTrue(pago(Pago.DEBITO, null, null).esTarjeta());
        assertTrue(pago(Pago.CREDITO, null, null).esTarjeta());
        assertFalse(pago(Pago.EFECTIVO, null, null).esTarjeta());
        assertFalse(pago(Pago.TRANSFERENCIA, null, null).esTarjeta());
    }

    @Test
    @DisplayName("Un pago nuevo es en efectivo")
    void efectivoPorDefecto() {
        assertEquals(Pago.EFECTIVO, new Pago().getForma());
    }

    @Test
    @DisplayName("Tarjeta: muestra los ultimos 4 digitos y la autorizacion")
    void descripcionTarjeta() {
        assertEquals("Tarjeta de débito ****1234 Aut. 998877",
                pago(Pago.DEBITO, "1234", "998877").descripcion());
    }

    @Test
    @DisplayName("Transferencia: muestra la referencia")
    void descripcionTransferencia() {
        assertEquals("Transferencia Ref. SPEI-42",
                pago(Pago.TRANSFERENCIA, null, "SPEI-42").descripcion());
    }

    @Test
    @DisplayName("Efectivo o datos vacios: solo la forma de pago")
    void descripcionSinDatos() {
        assertEquals("Efectivo", pago(Pago.EFECTIVO, null, null).descripcion());
        assertEquals("Tarjeta de crédito", pago(Pago.CREDITO, "", "").descripcion());
    }
}

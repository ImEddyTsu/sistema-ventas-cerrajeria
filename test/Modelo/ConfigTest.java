package Modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Calculo de IVA y comisiones de la terminal. */
class ConfigTest {

    private static final double CENTAVO = 0.005;

    private static Config config(double iva, boolean preciosConIva) {
        Config c = new Config();
        c.setIvaPorcentaje(iva);
        c.setPreciosConIva(preciosConIva);
        return c;
    }

    @Test
    @DisplayName("Con precios con IVA incluido, el IVA se desglosa del importe")
    void ivaIncluidoSeDesglosa() {
        Config c = config(16, true);
        assertEquals(16.00, c.ivaDe(116.00), CENTAVO);
        assertEquals(116.00, c.totalDe(116.00), CENTAVO);
    }

    @Test
    @DisplayName("Con precios sin IVA, el IVA se suma al total")
    void ivaNoIncluidoSeSuma() {
        Config c = config(16, false);
        assertEquals(16.00, c.ivaDe(100.00), CENTAVO);
        assertEquals(116.00, c.totalDe(100.00), CENTAVO);
    }

    @Test
    @DisplayName("Con IVA en 0 % el total no cambia")
    void ivaCero() {
        Config c = config(0, false);
        assertEquals(0.00, c.ivaDe(250.00), CENTAVO);
        assertEquals(250.00, c.totalDe(250.00), CENTAVO);
    }

    @Test
    @DisplayName("La comision depende de la forma de pago")
    void comisionPorFormaDePago() {
        Config c = new Config();
        c.setComisionDebito(2.5);
        c.setComisionCredito(3.5);

        assertEquals(25.00, c.comisionDe(Pago.DEBITO, 1000), CENTAVO);
        assertEquals(35.00, c.comisionDe(Pago.CREDITO, 1000), CENTAVO);
        assertEquals(0.00, c.comisionDe(Pago.EFECTIVO, 1000), CENTAVO);
        assertEquals(0.00, c.comisionDe(Pago.TRANSFERENCIA, 1000), CENTAVO);
    }

    @Test
    @DisplayName("Por defecto: IVA de 16 %, precios con IVA y comprobante tamano carta")
    void valoresPorDefecto() {
        Config c = new Config();
        assertEquals(16, c.getIvaPorcentaje(), 0);
        assertEquals(true, c.isPreciosConIva());
        assertEquals(Config.CARTA, c.getFormatoComprobante());
    }
}

package Modelo;

import java.util.Locale;

/** Formatos de texto que se usan en toda la aplicacion (pantallas y PDF). */
public final class Formato {

    private Formato() {
    }

    /** 1234.5 -> "$1,234.50" */
    public static String dinero(double valor) {
        return String.format(Locale.US, "$%,.2f", valor);
    }

    /** Convierte a texto sin "null". */
    public static String texto(Object valor) {
        return valor == null ? "" : valor.toString();
    }
}

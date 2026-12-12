package Modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Hash de contrasenas con PBKDF2. */
class SeguridadTest {

    @Test
    @DisplayName("El hash tiene el formato pbkdf2$iteraciones$sal$hash y no contiene la contrasena")
    void formatoDelHash() {
        String h = Seguridad.hash("admin123");
        String[] partes = h.split("\\$");

        assertEquals(4, partes.length);
        assertEquals("pbkdf2", partes[0]);
        assertTrue(Integer.parseInt(partes[1]) >= 100000, "pocas iteraciones");
        assertFalse(h.contains("admin123"));
        assertTrue(Seguridad.esHash(h));
    }

    @Test
    @DisplayName("Solo la contrasena correcta pasa la verificacion")
    void verificaContrasena() {
        String h = Seguridad.hash("Cerrajeria#2026");

        assertTrue(Seguridad.verificar("Cerrajeria#2026", h));
        assertFalse(Seguridad.verificar("cerrajeria#2026", h));
        assertFalse(Seguridad.verificar("", h));
        assertFalse(Seguridad.verificar(null, h));
    }

    @Test
    @DisplayName("La misma contrasena genera hashes distintos (sal aleatoria)")
    void salAleatoria() {
        String a = Seguridad.hash("misma");
        String b = Seguridad.hash("misma");

        assertNotEquals(a, b);
        assertTrue(Seguridad.verificar("misma", a));
        assertTrue(Seguridad.verificar("misma", b));
    }

    @Test
    @DisplayName("Las contrasenas antiguas en texto plano siguen funcionando para migrarlas")
    void textoPlanoAntiguo() {
        assertFalse(Seguridad.esHash("admin123"));
        assertTrue(Seguridad.verificar("admin123", "admin123"));
        assertFalse(Seguridad.verificar("otra", "admin123"));
    }

    @Test
    @DisplayName("Un hash danado no deja entrar ni lanza excepcion")
    void hashDanado() {
        assertFalse(Seguridad.verificar("x", "pbkdf2$abc"));
        assertFalse(Seguridad.verificar("x", "pbkdf2$no-es-numero$AAAA$AAAA"));
        assertFalse(Seguridad.verificar("x", null));
    }
}

package Modelo;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash de contrasenas con PBKDF2 (incluido en Java, no requiere librerias).
 *
 * Formato guardado en la columna "pass":  pbkdf2$iteraciones$sal$hash
 */
public final class Seguridad {

    private static final String PREFIJO = "pbkdf2";
    private static final int ITERACIONES = 120000;
    private static final int BYTES_SAL = 16;
    private static final int BITS_HASH = 256;

    private Seguridad() {
    }

    public static String hash(String clave) {
        byte[] sal = new byte[BYTES_SAL];
        new SecureRandom().nextBytes(sal);
        byte[] h = pbkdf2(clave.toCharArray(), sal, ITERACIONES);
        Base64.Encoder b64 = Base64.getEncoder();
        return PREFIJO + "$" + ITERACIONES + "$" + b64.encodeToString(sal) + "$" + b64.encodeToString(h);
    }

    /** true si el valor guardado ya es un hash (y no texto plano). */
    public static boolean esHash(String guardado) {
        return guardado != null && guardado.startsWith(PREFIJO + "$");
    }

    public static boolean verificar(String clave, String guardado) {
        if (clave == null || guardado == null) {
            return false;
        }
        if (!esHash(guardado)) {
            // Contrasena antigua en texto plano (se convierte a hash al iniciar sesion)
            return MessageDigest.isEqual(clave.getBytes(), guardado.getBytes());
        }
        String[] partes = guardado.split("\\$");
        if (partes.length != 4) {
            return false;
        }
        try {
            int iter = Integer.parseInt(partes[1]);
            byte[] sal = Base64.getDecoder().decode(partes[2]);
            byte[] esperado = Base64.getDecoder().decode(partes[3]);
            return MessageDigest.isEqual(esperado, pbkdf2(clave.toCharArray(), sal, iter));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] clave, byte[] sal, int iter) {
        try {
            PBEKeySpec spec = new PBEKeySpec(clave, sal, iter, BITS_HASH);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("PBKDF2 no disponible", e);
        }
    }
}

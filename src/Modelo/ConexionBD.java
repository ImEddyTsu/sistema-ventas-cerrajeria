package Modelo;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Conexion a MySQL.
 *
 * Los datos de conexion se leen de "config.properties" (en la carpeta desde
 * donde se ejecuta el programa, o en la carpeta padre). Si el archivo no
 * existe se usan los valores por defecto de abajo.
 */
public class ConexionBD {

    private static final Properties CONFIG = cargarConfig();

    private static Properties cargarConfig() {
        Properties p = new Properties();
        p.setProperty("db.url", "jdbc:mysql://localhost:3306/sistemacerrajeria");
        p.setProperty("db.usuario", "root");
        p.setProperty("db.clave", "");
        p.setProperty("stock.minimo", "5");
        for (File f : new File[]{new File("config.properties"), new File("../config.properties")}) {
            if (f.isFile()) {
                try (InputStream in = new FileInputStream(f)) {
                    p.load(in);
                    break;
                } catch (Exception e) {
                    System.out.println("No se pudo leer " + f + ": " + e);
                }
            }
        }
        // Permite cambiar la conexion sin tocar el archivo, por ejemplo en las
        // pruebas automaticas: java -Ddb.url=... -Ddb.usuario=... -Ddb.clave=...
        for (String clave : new String[]{"db.url", "db.usuario", "db.clave"}) {
            String valor = System.getProperty(clave);
            if (valor != null) {
                p.setProperty(clave, valor);
            }
        }
        return p;
    }

    /** Valor de config.properties (o el valor por defecto). */
    public static String config(String clave) {
        return CONFIG.getProperty(clave, "").trim();
    }

    /** Cantidad a partir de la cual un producto se considera con stock bajo. */
    public static int stockMinimo() {
        try {
            return Integer.parseInt(config("stock.minimo"));
        } catch (NumberFormatException e) {
            return 5;
        }
    }

    /** Abre una conexion nueva. Debe cerrarse (usar try-with-resources). */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url(), config("db.usuario"), config("db.clave"));
    }

    /**
     * MySQL guarda las fechas en la hora local de la computadora. Si no se
     * indica la zona horaria, se usa la de esta PC (antes se usaba UTC y las
     * horas salian corridas).
     */
    private static String url() {
        String url = config("db.url");
        if (!url.contains("serverTimezone")) {
            url += (url.contains("?") ? "&" : "?") + "serverTimezone="
                    + java.util.TimeZone.getDefault().getID();
        }
        return url;
    }
}

package Modelo;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Respaldo de la base de datos en un archivo .sql (estructura y datos),
 * sin depender de mysqldump. Se restaura en phpMyAdmin > Importar.
 */
public final class Respaldo {

    private Respaldo() {
    }

    /** Nombre sugerido: respaldo_cerrajeria_2026-12-05_1830.sql */
    public static String nombreSugerido() {
        return "respaldo_cerrajeria_" + new SimpleDateFormat("yyyy-MM-dd_HHmm").format(new Date()) + ".sql";
    }

    /** @return cantidad de registros respaldados */
    public static int generar(File destino) throws SQLException, IOException {
        int registros = 0;
        try (Connection con = new ConexionBD().getConnection();
                Statement st = con.createStatement();
                PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            String base = con.getCatalog();
            out.println("-- Respaldo de la base \"" + base + "\" - " + new Date());
            out.println("-- Para restaurarlo: phpMyAdmin > Importar, o MySQL Workbench > Run SQL Script.");
            out.println("SET NAMES utf8mb4;");
            out.println("SET FOREIGN_KEY_CHECKS = 0;");
            out.println("CREATE DATABASE IF NOT EXISTS `" + base + "` DEFAULT CHARACTER SET utf8mb4;");
            out.println("USE `" + base + "`;");
            out.println();

            List<String> tablas = new ArrayList<>();
            try (ResultSet rs = st.executeQuery("SHOW FULL TABLES WHERE Table_type = 'BASE TABLE'")) {
                while (rs.next()) {
                    tablas.add(rs.getString(1));
                }
            }
            for (String t : tablas) {
                try (ResultSet rs = st.executeQuery("SHOW CREATE TABLE `" + t + "`")) {
                    rs.next();
                    out.println("DROP TABLE IF EXISTS `" + t + "`;");
                    out.println(rs.getString(2) + ";");
                    out.println();
                }
                try (ResultSet rs = st.executeQuery("SELECT * FROM `" + t + "`")) {
                    ResultSetMetaData md = rs.getMetaData();
                    int n = md.getColumnCount();
                    while (rs.next()) {
                        StringBuilder sb = new StringBuilder("INSERT INTO `").append(t).append("` VALUES (");
                        for (int i = 1; i <= n; i++) {
                            if (i > 1) {
                                sb.append(',');
                            }
                            sb.append(valor(rs.getObject(i), md.getColumnType(i)));
                        }
                        out.println(sb.append(");"));
                        registros++;
                    }
                }
                out.println();
            }
            out.println("SET FOREIGN_KEY_CHECKS = 1;");
        }
        return registros;
    }

    private static String valor(Object o, int tipo) {
        if (o == null) {
            return "NULL";
        }
        if (o instanceof Number) {
            return o.toString();
        }
        if (o instanceof Boolean) {
            return ((Boolean) o) ? "1" : "0";
        }
        if (o instanceof java.sql.Timestamp) {
            return "'" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format((java.sql.Timestamp) o) + "'";
        }
        String s = o.toString()
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\u0000", "\\0");
        return "'" + s + "'";
    }
}

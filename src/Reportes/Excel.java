package Reportes;

import Modelo.ConexionBD;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Picture;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/** Reporte de productos en Excel (se guarda en Descargas y se abre). */
public class Excel {

    public static void reporte() {
        try (Workbook book = new XSSFWorkbook()) {
            Sheet sheet = book.createSheet("Productos");

            // Logo (se lee desde el classpath para que funcione en cualquier PC)
            try (InputStream is = Excel.class.getResourceAsStream("/Img/IconoCerrajeria_1.png")) {
                if (is != null) {
                    int imgIndex = book.addPicture(IOUtils.toByteArray(is), Workbook.PICTURE_TYPE_PNG);
                    CreationHelper help = book.getCreationHelper();
                    @SuppressWarnings("rawtypes") Drawing draw = sheet.createDrawingPatriarch();
                    ClientAnchor anchor = help.createClientAnchor();
                    anchor.setCol1(0);
                    anchor.setRow1(1);
                    Picture pict = draw.createPicture(anchor, imgIndex);
                    pict.resize(1, 3);
                }
            }

            CellStyle tituloEstilo = book.createCellStyle();
            tituloEstilo.setAlignment(HorizontalAlignment.CENTER);
            tituloEstilo.setVerticalAlignment(VerticalAlignment.CENTER);
            Font fuenteTitulo = book.createFont();
            fuenteTitulo.setFontName("Arial");
            fuenteTitulo.setBold(true);
            fuenteTitulo.setFontHeightInPoints((short) 14);
            tituloEstilo.setFont(fuenteTitulo);

            Row filaTitulo = sheet.createRow(1);
            Cell celdaTitulo = filaTitulo.createCell(1);
            celdaTitulo.setCellStyle(tituloEstilo);
            celdaTitulo.setCellValue("Reporte de Productos");
            sheet.addMergedRegion(new CellRangeAddress(1, 2, 1, 3));

            String[] cabecera = {"Código", "Nombre", "Precio", "Existencia"};
            CellStyle headerStyle = book.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            bordes(headerStyle);
            Font font = book.createFont();
            font.setFontName("Arial");
            font.setBold(true);
            font.setColor(IndexedColors.WHITE.getIndex());
            font.setFontHeightInPoints((short) 12);
            headerStyle.setFont(font);

            Row filaEncabezados = sheet.createRow(4);
            for (int i = 0; i < cabecera.length; i++) {
                Cell c = filaEncabezados.createCell(i);
                c.setCellStyle(headerStyle);
                c.setCellValue(cabecera[i]);
            }

            CellStyle datosEstilo = book.createCellStyle();
            bordes(datosEstilo);
            CellStyle precioEstilo = book.createCellStyle();
            bordes(precioEstilo);
            precioEstilo.setDataFormat(book.createDataFormat().getFormat("$#,##0.00"));

            int numFila = 5;
            try (Connection conn = new ConexionBD().getConnection();
                    PreparedStatement ps = conn.prepareStatement(
                            "SELECT codigo, nombre, precio, stock FROM productos ORDER BY nombre");
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Row fila = sheet.createRow(numFila++);
                    fila.createCell(0).setCellValue(rs.getString(1));
                    fila.createCell(1).setCellValue(rs.getString(2));
                    fila.createCell(2).setCellValue(rs.getDouble(3)); // numero: se puede sumar en Excel
                    fila.createCell(3).setCellValue(rs.getInt(4));
                    for (int a = 0; a < 4; a++) {
                        fila.getCell(a).setCellStyle(a == 2 ? precioEstilo : datosEstilo);
                    }
                }
            }
            for (int i = 0; i < 4; i++) {
                sheet.autoSizeColumn(i);
            }
            sheet.setZoom(150);

            File file = new File(System.getProperty("user.home") + File.separator + "Downloads"
                    + File.separator + "productos.xlsx");
            file.getParentFile().mkdirs();
            try (FileOutputStream out = new FileOutputStream(file)) {
                book.write(out);
            }
            Desktop.getDesktop().open(file);
        } catch (IOException | SQLException ex) {
            Logger.getLogger(Excel.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(null, "No se pudo generar el reporte:\n" + ex.getMessage(),
                    "Exportar a Excel", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void bordes(CellStyle s) {
        s.setBorderBottom(BorderStyle.THIN);
        s.setBorderTop(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN);
        s.setBorderRight(BorderStyle.THIN);
    }
}

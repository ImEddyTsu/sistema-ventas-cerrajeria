package Reportes;

import Modelo.Cliente;
import Modelo.ClienteDAO;
import Modelo.Config;
import Modelo.Cotizacion;
import Modelo.Detalle;
import Modelo.DocumentosDAO;
import Modelo.Formato;
import Modelo.Pago;
import Modelo.ProductosDAO;
import Modelo.ReporteDAO;
import Modelo.Venta;
import Modelo.VentaDAO;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.filechooser.FileSystemView;

/**
 * Genera los PDF de la aplicacion: comprobante de venta (carta o ticket de
 * 80 mm), cotizacion y corte de caja.
 *
 * Se guardan en  Documentos/Cerrajeria Cazares/Comprobantes
 * (o en la carpeta "comprobantes.carpeta" de config.properties).
 */
public final class ComprobantePDF {

    private static final BaseColor OSCURO = new BaseColor(0x0F, 0x17, 0x2A);
    private static final BaseColor GRIS = new BaseColor(0x47, 0x55, 0x69);
    private static final BaseColor BORDE = new BaseColor(0xE2, 0xE8, 0xF0);
    private static final BaseColor FONDO = new BaseColor(0xF8, 0xFA, 0xFC);
    private static final BaseColor ROJO = new BaseColor(0xDC, 0x26, 0x26);

    private static final Font TITULO = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, OSCURO);
    private static final Font NEGRITA = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, OSCURO);
    private static final Font NORMAL = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, OSCURO);
    private static final Font SUAVE = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, GRIS);
    private static final Font ENCABEZADO = new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, BaseColor.WHITE);
    private static final Font TOTAL = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, OSCURO);
    private static final Font CANCELADA = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, ROJO);

    // Ticket de 80 mm
    private static final Font T_TITULO = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.BLACK);
    private static final Font T_NORMAL = new Font(Font.FontFamily.HELVETICA, 7.5f, Font.NORMAL, BaseColor.BLACK);
    private static final Font T_NEGRITA = new Font(Font.FontFamily.HELVETICA, 7.5f, Font.BOLD, BaseColor.BLACK);
    private static final Font T_TOTAL = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, BaseColor.BLACK);

    private static final SimpleDateFormat FECHA_HORA = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private static final SimpleDateFormat FECHA = new SimpleDateFormat("dd/MM/yyyy");

    private ComprobantePDF() {
    }

    /** Carpeta donde se guardan los PDF (se crea si no existe). */
    public static File carpeta() {
        String configurada = Modelo.ConexionBD.config("comprobantes.carpeta");
        File docs = FileSystemView.getFileSystemView().getDefaultDirectory();
        File dir = configurada.isEmpty()
                ? new File(docs, "Cerrajeria Cazares" + File.separator + "Comprobantes")
                : new File(configurada);
        dir.mkdirs();
        return dir;
    }

    public static File archivo(int idVenta) {
        return new File(carpeta(), "venta" + idVenta + ".pdf");
    }

    /** Datos completos de una venta para imprimirla. */
    private static class DatosVenta {
        Venta venta;
        Cliente cliente;
        Config empresa;
        List<Detalle> detalle;
        List<Pago> pagos;
    }

    private static DatosVenta datos(int idVenta) throws IOException {
        VentaDAO vdao = new VentaDAO();
        DatosVenta d = new DatosVenta();
        d.venta = vdao.BuscarVenta(idVenta);
        if (d.venta == null) {
            throw new IOException("No existe la venta " + idVenta);
        }
        ClienteDAO cdao = new ClienteDAO();
        d.cliente = d.venta.getIdCliente() > 0 ? cdao.BuscarPorId(d.venta.getIdCliente()) : cdao.BuscarPorNombre(d.venta.getCliente());
        if (d.cliente.getNombre() == null) {
            d.cliente.setNombre(d.venta.getCliente());
        }
        d.empresa = new ProductosDAO().BuscarDatos();
        d.detalle = vdao.ListarDetalle(idVenta);
        d.pagos = vdao.ListarPagos(idVenta);
        return d;
    }

    /** Abre el comprobante en el formato elegido en Configuracion (carta o ticket). */
    public static void abrir(int idVenta) throws IOException {
        if (Config.TICKET.equals(new ProductosDAO().BuscarDatos().getFormatoComprobante())) {
            abrirArchivo(ticket(idVenta));
        } else {
            abrirArchivo(generar(idVenta));
        }
    }

    public static void abrirCarta(int idVenta) throws IOException {
        abrirArchivo(generar(idVenta));
    }

    public static void abrirTicket(int idVenta) throws IOException {
        abrirArchivo(ticket(idVenta));
    }

    public static void abrirArchivo(File f) throws IOException {
        Desktop.getDesktop().open(f);
    }

    // =============================================================== Carta

    /** Crea (o vuelve a crear) el comprobante tamaño carta con los datos de la base. */
    public static File generar(int idVenta) throws IOException {
        DatosVenta dv = datos(idVenta);
        Venta v = dv.venta;
        File file = archivo(idVenta);
        Document doc = new Document(PageSize.LETTER, 42, 42, 40, 40);
        try (OutputStream out = new FileOutputStream(file)) {
            PdfWriter.getInstance(doc, out);
            doc.open();
            List<String> extra = new java.util.ArrayList<>();
            extra.add(FECHA_HORA.format(v.getFecha() == null ? new Date() : v.getFecha()));
            if (v.getVendedor() != null && !v.getVendedor().isEmpty()) {
                extra.add("Atendió: " + v.getVendedor());
            }
            encabezado(doc, dv.empresa, "COMPROBANTE DE VENTA", String.format("N.º %06d", idVenta), extra);

            if (v.esCancelada()) {
                Paragraph c = new Paragraph("VENTA CANCELADA", CANCELADA);
                c.setAlignment(Element.ALIGN_CENTER);
                c.setSpacingBefore(10);
                doc.add(c);
                Paragraph m = new Paragraph("Cancelada el " + (v.getFechaCancelacion() == null ? "" : FECHA_HORA.format(v.getFechaCancelacion()))
                        + " por " + Formato.texto(v.getCanceladaPor()) + ". Motivo: " + Formato.texto(v.getMotivoCancelacion()), SUAVE);
                m.setAlignment(Element.ALIGN_CENTER);
                doc.add(m);
            }

            tablaCliente(doc, dv.cliente);
            tablaRenglones(doc, "PRODUCTOS Y SERVICIOS", dv.detalle);

            // ---- Totales
            PdfPTable tot = new PdfPTable(new float[]{70, 30});
            tot.setWidthPercentage(100);
            tot.setSpacingBefore(10);
            fila(tot, "Subtotal", Formato.dinero(v.getSubtotal() > 0 ? v.getSubtotal() : v.getTotal()));
            if (v.getDescuento() > 0) {
                fila(tot, "Descuento", "- " + Formato.dinero(v.getDescuento()));
            }
            if (v.getIva() > 0) {
                fila(tot, dv.empresa.isPreciosConIva()
                        ? "IVA incluido (" + porcentaje(dv.empresa.getIvaPorcentaje()) + ")"
                        : "IVA (" + porcentaje(dv.empresa.getIvaPorcentaje()) + ")", Formato.dinero(v.getIva()));
            }
            PdfPCell etiqueta = sinBorde(new PdfPCell(new Phrase("TOTAL", NEGRITA)));
            etiqueta.setHorizontalAlignment(Element.ALIGN_RIGHT);
            etiqueta.setVerticalAlignment(Element.ALIGN_MIDDLE);
            tot.addCell(etiqueta);
            PdfPCell monto = new PdfPCell(new Phrase(Formato.dinero(v.getTotal()), TOTAL));
            monto.setHorizontalAlignment(Element.ALIGN_RIGHT);
            monto.setBackgroundColor(FONDO);
            monto.setBorderColor(BORDE);
            monto.setPadding(8);
            tot.addCell(monto);
            doc.add(tot);

            // ---- Pagos
            if (!dv.pagos.isEmpty()) {
                doc.add(new Paragraph(" "));
                doc.add(new Paragraph("FORMA DE PAGO", SUAVE));
                PdfPTable pg = new PdfPTable(new float[]{18, 52, 30});
                pg.setWidthPercentage(100);
                pg.setSpacingBefore(4);
                pg.addCell(encabezado("Fecha"));
                pg.addCell(encabezado("Forma de pago"));
                pg.addCell(encabezado("Importe"));
                for (Pago p : dv.pagos) {
                    pg.addCell(celda(FECHA.format(p.getFecha()), Element.ALIGN_LEFT));
                    String desc = (p.isAbono() ? "Abono · " : "") + p.descripcion();
                    if (Pago.EFECTIVO.equals(p.getForma()) && p.getCambio() > 0) {
                        desc += "  (recibido " + Formato.dinero(p.getRecibido()) + ", cambio " + Formato.dinero(p.getCambio()) + ")";
                    }
                    pg.addCell(celda(desc, Element.ALIGN_LEFT));
                    pg.addCell(celda(Formato.dinero(p.getMonto()), Element.ALIGN_RIGHT));
                }
                doc.add(pg);
            }
            if (v.getSaldo() > 0 && !v.esCancelada()) {
                PdfPTable sal = new PdfPTable(new float[]{70, 30});
                sal.setWidthPercentage(100);
                sal.setSpacingBefore(6);
                fila(sal, "Pagado", Formato.dinero(v.getPagado()));
                PdfPCell e = sinBorde(new PdfPCell(new Phrase("SALDO PENDIENTE", new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, ROJO))));
                e.setHorizontalAlignment(Element.ALIGN_RIGHT);
                sal.addCell(e);
                PdfPCell m = sinBorde(new PdfPCell(new Phrase(Formato.dinero(v.getSaldo()), new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, ROJO))));
                m.setHorizontalAlignment(Element.ALIGN_RIGHT);
                sal.addCell(m);
                doc.add(sal);
            }

            // ---- Pie
            Paragraph firma = new Paragraph();
            firma.add(Chunk.NEWLINE);
            firma.add(Chunk.NEWLINE);
            firma.add(new Phrase("______________________________\n", NORMAL));
            firma.add(new Phrase("Firma de conformidad", SUAVE));
            firma.setAlignment(Element.ALIGN_CENTER);
            doc.add(firma);
            Paragraph gracias = new Paragraph("\n¡Gracias por su compra!", NEGRITA);
            gracias.setAlignment(Element.ALIGN_CENTER);
            doc.add(gracias);
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("No se pudo crear el PDF: " + e.getMessage(), e);
        }
        return file;
    }

    // ============================================================== Ticket

    /** Ticket de 80 mm para impresora termica. */
    public static File ticket(int idVenta) throws IOException {
        DatosVenta dv = datos(idVenta);
        Venta v = dv.venta;
        File file = new File(carpeta(), "venta" + idVenta + "_ticket.pdf");
        float alto = 330 + dv.detalle.size() * 26 + dv.pagos.size() * 24 + (v.esCancelada() ? 40 : 0);
        Document doc = new Document(new Rectangle(226, alto), 10, 10, 12, 12);
        try (OutputStream out = new FileOutputStream(file)) {
            PdfWriter.getInstance(doc, out);
            doc.open();
            centrado(doc, Formato.texto(dv.empresa.getNombre()), T_TITULO);
            centrado(doc, "RFC " + Formato.texto(dv.empresa.getRuc()), T_NORMAL);
            centrado(doc, Formato.texto(dv.empresa.getDireccion()), T_NORMAL);
            centrado(doc, "Tel. " + Formato.texto(dv.empresa.getTelefono()), T_NORMAL);
            linea(doc);
            centrado(doc, String.format("Venta N.º %06d", idVenta), T_NEGRITA);
            centrado(doc, FECHA_HORA.format(v.getFecha() == null ? new Date() : v.getFecha()), T_NORMAL);
            centrado(doc, "Cliente: " + Formato.texto(v.getCliente()), T_NORMAL);
            centrado(doc, "Atendió: " + Formato.texto(v.getVendedor()), T_NORMAL);
            if (v.esCancelada()) {
                linea(doc);
                centrado(doc, "*** VENTA CANCELADA ***", T_TITULO);
            }
            linea(doc);

            PdfPTable t = new PdfPTable(new float[]{14, 56, 30});
            t.setWidthPercentage(100);
            for (Detalle d : dv.detalle) {
                t.addCell(tCelda(String.valueOf(d.getCantidad()), T_NORMAL, Element.ALIGN_LEFT));
                t.addCell(tCelda(d.getDescripcion() + "\n" + Formato.dinero(d.getPrecio()) + " c/u", T_NORMAL, Element.ALIGN_LEFT));
                t.addCell(tCelda(Formato.dinero(d.getImporte()), T_NORMAL, Element.ALIGN_RIGHT));
            }
            doc.add(t);
            linea(doc);

            PdfPTable tot = new PdfPTable(new float[]{60, 40});
            tot.setWidthPercentage(100);
            tFila(tot, "Subtotal", Formato.dinero(v.getSubtotal() > 0 ? v.getSubtotal() : v.getTotal()), T_NORMAL);
            if (v.getDescuento() > 0) {
                tFila(tot, "Descuento", "-" + Formato.dinero(v.getDescuento()), T_NORMAL);
            }
            if (v.getIva() > 0) {
                tFila(tot, dv.empresa.isPreciosConIva() ? "IVA incluido" : "IVA", Formato.dinero(v.getIva()), T_NORMAL);
            }
            tFila(tot, "TOTAL", Formato.dinero(v.getTotal()), T_TOTAL);
            for (Pago p : dv.pagos) {
                tFila(tot, (p.isAbono() ? "Abono " : "") + p.descripcion(), Formato.dinero(p.getMonto()), T_NORMAL);
                if (Pago.EFECTIVO.equals(p.getForma()) && p.getCambio() > 0) {
                    tFila(tot, "  Recibido", Formato.dinero(p.getRecibido()), T_NORMAL);
                    tFila(tot, "  Cambio", Formato.dinero(p.getCambio()), T_NEGRITA);
                }
            }
            if (v.getSaldo() > 0 && !v.esCancelada()) {
                tFila(tot, "SALDO PENDIENTE", Formato.dinero(v.getSaldo()), T_NEGRITA);
            }
            doc.add(tot);
            linea(doc);
            centrado(doc, "¡Gracias por su compra!", T_NEGRITA);
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("No se pudo crear el ticket: " + e.getMessage(), e);
        }
        return file;
    }

    // ========================================================== Cotizacion

    public static File cotizacion(int idCotizacion) throws IOException {
        Cotizacion c = new DocumentosDAO().BuscarCotizacion(idCotizacion);
        if (c == null) {
            throw new IOException("No existe la cotización " + idCotizacion);
        }
        Config empresa = new ProductosDAO().BuscarDatos();
        ClienteDAO cdao = new ClienteDAO();
        Cliente cl = c.getIdCliente() > 0 ? cdao.BuscarPorId(c.getIdCliente()) : cdao.BuscarPorNombre(c.getCliente());
        if (cl.getNombre() == null) {
            cl.setNombre(c.getCliente());
        }
        File file = new File(carpeta(), "cotizacion" + idCotizacion + ".pdf");
        Document doc = new Document(PageSize.LETTER, 42, 42, 40, 40);
        try (OutputStream out = new FileOutputStream(file)) {
            PdfWriter.getInstance(doc, out);
            doc.open();
            List<String> extra = new java.util.ArrayList<>();
            extra.add(FECHA.format(c.getFecha()));
            extra.add("Válida hasta: " + FECHA.format(c.getVence()));
            if (c.getVendedor() != null) {
                extra.add("Atendió: " + c.getVendedor());
            }
            encabezado(doc, empresa, "COTIZACIÓN", String.format("N.º %06d", idCotizacion), extra);
            tablaCliente(doc, cl);
            tablaRenglones(doc, "PRODUCTOS Y SERVICIOS", c.getDetalle());
            PdfPTable tot = new PdfPTable(new float[]{70, 30});
            tot.setWidthPercentage(100);
            tot.setSpacingBefore(10);
            if (empresa.getIvaPorcentaje() > 0) {
                fila(tot, empresa.isPreciosConIva() ? "IVA incluido (" + porcentaje(empresa.getIvaPorcentaje()) + ")"
                        : "IVA (" + porcentaje(empresa.getIvaPorcentaje()) + ")",
                        Formato.dinero(empresa.ivaDe(sumar(c.getDetalle()))));
            }
            PdfPCell etiqueta = sinBorde(new PdfPCell(new Phrase("TOTAL", NEGRITA)));
            etiqueta.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tot.addCell(etiqueta);
            PdfPCell monto = new PdfPCell(new Phrase(Formato.dinero(c.getTotal()), TOTAL));
            monto.setHorizontalAlignment(Element.ALIGN_RIGHT);
            monto.setBackgroundColor(FONDO);
            monto.setBorderColor(BORDE);
            monto.setPadding(8);
            tot.addCell(monto);
            doc.add(tot);
            Paragraph nota = new Paragraph("\nPrecios sujetos a cambio sin previo aviso y a disponibilidad de existencias. "
                    + "Este documento no es un comprobante de venta.", SUAVE);
            doc.add(nota);
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("No se pudo crear la cotización: " + e.getMessage(), e);
        }
        return file;
    }

    // ========================================================= Corte de caja

    public static File corte(Date dia, String vendedor, ReporteDAO.Corte c) throws IOException {
        Config empresa = new ProductosDAO().BuscarDatos();
        File file = new File(carpeta(), "corte_" + new SimpleDateFormat("yyyy-MM-dd").format(dia)
                + (vendedor == null ? "" : "_" + vendedor.replaceAll("[^A-Za-z0-9]", "")) + ".pdf");
        Document doc = new Document(PageSize.LETTER, 42, 42, 40, 40);
        try (OutputStream out = new FileOutputStream(file)) {
            PdfWriter.getInstance(doc, out);
            doc.open();
            List<String> extra = new java.util.ArrayList<>();
            extra.add(vendedor == null ? "Todos los vendedores" : "Vendedor: " + vendedor);
            extra.add("Generado: " + FECHA_HORA.format(new Date()));
            encabezado(doc, empresa, "CORTE DE CAJA", FECHA.format(dia), extra);

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("RESUMEN", SUAVE));
            PdfPTable r = new PdfPTable(new float[]{60, 40});
            r.setWidthPercentage(70);
            r.setHorizontalAlignment(Element.ALIGN_LEFT);
            r.setSpacingBefore(4);
            Object[][] filas = {
                {"Ventas del día", String.valueOf(c.ventas)},
                {"Total vendido", Formato.dinero(c.vendido)},
                {"Descuentos otorgados", Formato.dinero(c.descuentos)},
                {"Vendido a crédito (por cobrar)", Formato.dinero(c.credito)},
                {"Abonos recibidos", Formato.dinero(c.abonos)},
                {"Total cobrado", Formato.dinero(c.cobrado)},
                {"Comisiones de terminal", Formato.dinero(c.comisiones)},
                {"EFECTIVO QUE DEBE HABER EN CAJA", Formato.dinero(c.efectivo)},
                {"Ventas canceladas", c.canceladas + " (" + Formato.dinero(c.montoCancelado) + ")"}};
            for (Object[] f : filas) {
                r.addCell(celda((String) f[0], Element.ALIGN_LEFT));
                r.addCell(celda((String) f[1], Element.ALIGN_RIGHT));
            }
            doc.add(r);

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("COBRADO POR FORMA DE PAGO", SUAVE));
            PdfPTable t = new PdfPTable(new float[]{34, 14, 18, 16, 18});
            t.setWidthPercentage(100);
            t.setSpacingBefore(4);
            for (String h : new String[]{"Forma de pago", "Movimientos", "Cobrado", "Comisión", "Neto"}) {
                t.addCell(encabezado(h));
            }
            for (Object[] f : c.porForma) {
                t.addCell(celda((String) f[0], Element.ALIGN_LEFT));
                t.addCell(celda(String.valueOf(f[1]), Element.ALIGN_CENTER));
                t.addCell(celda(Formato.dinero((Double) f[2]), Element.ALIGN_RIGHT));
                t.addCell(celda(Formato.dinero((Double) f[3]), Element.ALIGN_RIGHT));
                t.addCell(celda(Formato.dinero((Double) f[4]), Element.ALIGN_RIGHT));
            }
            doc.add(t);

            Paragraph firma = new Paragraph();
            firma.add(Chunk.NEWLINE);
            firma.add(Chunk.NEWLINE);
            firma.add(Chunk.NEWLINE);
            firma.add(new Phrase("______________________________          ______________________________\n", NORMAL));
            firma.add(new Phrase("Entrega                                                                    Recibe", SUAVE));
            firma.setAlignment(Element.ALIGN_CENTER);
            doc.add(firma);
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("No se pudo crear el corte: " + e.getMessage(), e);
        }
        return file;
    }

    // ============================================================ utilidades

    private static void encabezado(Document doc, Config empresa, String tipo, String folio, List<String> extra)
            throws DocumentException, IOException {
        PdfPTable enc = new PdfPTable(new float[]{14, 52, 34});
        enc.setWidthPercentage(100);
        PdfPCell logo = sinBorde(new PdfPCell());
        URL urlLogo = ComprobantePDF.class.getResource("/Img/IconoCerrajeria_1.png");
        if (urlLogo != null) {
            Image img = Image.getInstance(urlLogo);
            img.scaleToFit(60, 60);
            logo = sinBorde(new PdfPCell(img, false));
        }
        enc.addCell(logo);

        PdfPCell emp = sinBorde(new PdfPCell());
        emp.addElement(new Paragraph(Formato.texto(empresa.getNombre()), TITULO));
        emp.addElement(new Paragraph("RFC: " + Formato.texto(empresa.getRuc()), SUAVE));
        emp.addElement(new Paragraph(Formato.texto(empresa.getDireccion()), SUAVE));
        emp.addElement(new Paragraph("Tel. " + Formato.texto(empresa.getTelefono()), SUAVE));
        emp.addElement(new Paragraph(Formato.texto(empresa.getRazon()), SUAVE));
        enc.addCell(emp);

        PdfPCell fac = new PdfPCell();
        fac.setBorderColor(BORDE);
        fac.setBackgroundColor(FONDO);
        fac.setPadding(10);
        Paragraph p = new Paragraph(tipo, SUAVE);
        p.setAlignment(Element.ALIGN_RIGHT);
        fac.addElement(p);
        p = new Paragraph(folio, TITULO);
        p.setAlignment(Element.ALIGN_RIGHT);
        fac.addElement(p);
        for (String e : extra) {
            p = new Paragraph(e, extra.indexOf(e) == 0 ? NORMAL : SUAVE);
            p.setAlignment(Element.ALIGN_RIGHT);
            fac.addElement(p);
        }
        enc.addCell(fac);
        doc.add(enc);
    }

    private static void tablaCliente(Document doc, Cliente cliente) throws DocumentException {
        doc.add(new Paragraph(" "));
        doc.add(new Paragraph("CLIENTE", SUAVE));
        PdfPTable cli = new PdfPTable(new float[]{22, 38, 18, 22});
        cli.setWidthPercentage(100);
        cli.setSpacingBefore(4);
        for (String t : new String[]{"Identificación", "Nombre", "Teléfono", "Dirección"}) {
            cli.addCell(encabezado(t));
        }
        cli.addCell(celda(cliente == null ? "" : cliente.getDni(), Element.ALIGN_LEFT));
        cli.addCell(celda(cliente == null ? "" : cliente.getNombre(), Element.ALIGN_LEFT));
        cli.addCell(celda(cliente == null ? "" : cliente.getTelefono(), Element.ALIGN_LEFT));
        cli.addCell(celda(cliente == null ? "" : cliente.getDireccion(), Element.ALIGN_LEFT));
        doc.add(cli);
    }

    private static void tablaRenglones(Document doc, String titulo, List<Detalle> detalle) throws DocumentException {
        doc.add(new Paragraph(" "));
        doc.add(new Paragraph(titulo, SUAVE));
        PdfPTable pro = new PdfPTable(new float[]{10, 14, 40, 18, 18});
        pro.setWidthPercentage(100);
        pro.setSpacingBefore(4);
        pro.setHeaderRows(1);
        for (String h : new String[]{"Cant.", "Código", "Descripción", "Precio unit.", "Importe"}) {
            pro.addCell(encabezado(h));
        }
        for (Detalle d : detalle) {
            pro.addCell(celda(String.valueOf(d.getCantidad()), Element.ALIGN_CENTER));
            pro.addCell(celda(d.getCod_pro(), Element.ALIGN_LEFT));
            pro.addCell(celda(d.getDescripcion(), Element.ALIGN_LEFT));
            pro.addCell(celda(Formato.dinero(d.getPrecio()), Element.ALIGN_RIGHT));
            pro.addCell(celda(Formato.dinero(d.getImporte()), Element.ALIGN_RIGHT));
        }
        doc.add(pro);
    }

    private static double sumar(List<Detalle> detalle) {
        double s = 0;
        for (Detalle d : detalle) {
            s += d.getImporte();
        }
        return s;
    }

    private static String porcentaje(double p) {
        return (p == Math.floor(p) ? String.valueOf((int) p) : String.valueOf(p)) + "%";
    }

    private static void fila(PdfPTable t, String etiqueta, String valor) {
        PdfPCell e = sinBorde(new PdfPCell(new Phrase(etiqueta, NORMAL)));
        e.setHorizontalAlignment(Element.ALIGN_RIGHT);
        t.addCell(e);
        PdfPCell v = sinBorde(new PdfPCell(new Phrase(valor, NORMAL)));
        v.setHorizontalAlignment(Element.ALIGN_RIGHT);
        v.setPaddingRight(8);
        t.addCell(v);
    }

    private static void centrado(Document doc, String texto, Font f) throws DocumentException {
        Paragraph p = new Paragraph(texto, f);
        p.setAlignment(Element.ALIGN_CENTER);
        doc.add(p);
    }

    private static void linea(Document doc) throws DocumentException {
        centrado(doc, "- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -", T_NORMAL);
    }

    private static PdfPCell tCelda(String t, Font f, int alineacion) {
        PdfPCell c = sinBorde(new PdfPCell(new Phrase(t, f)));
        c.setHorizontalAlignment(alineacion);
        c.setPaddingBottom(3);
        return c;
    }

    private static void tFila(PdfPTable t, String etiqueta, String valor, Font f) {
        t.addCell(tCelda(etiqueta, f, Element.ALIGN_LEFT));
        t.addCell(tCelda(valor, f, Element.ALIGN_RIGHT));
    }

    private static PdfPCell sinBorde(PdfPCell c) {
        c.setBorder(Rectangle.NO_BORDER);
        return c;
    }

    private static PdfPCell encabezado(String t) {
        PdfPCell c = new PdfPCell(new Phrase(t, ENCABEZADO));
        c.setBackgroundColor(OSCURO);
        c.setBorderColor(OSCURO);
        c.setPadding(6);
        return c;
    }

    private static PdfPCell celda(String t, int alineacion) {
        PdfPCell c = new PdfPCell(new Phrase(Formato.texto(t), NORMAL));
        c.setBorderColor(BORDE);
        c.setBorder(Rectangle.BOTTOM);
        c.setPadding(6);
        c.setHorizontalAlignment(alineacion);
        return c;
    }
}

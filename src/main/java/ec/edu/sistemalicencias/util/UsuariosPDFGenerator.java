package ec.edu.sistemalicencias.util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import ec.edu.sistemalicencias.model.entities.Usuario;

import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Generador de PDF para reporte general de usuarios del sistema
 *
 * @author Sistema Licencias Ecuador
 * @version 1.0
 */
public class UsuariosPDFGenerator {

    private static final Font FONT_TITULO =
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.DARK_GRAY);

    private static final Font FONT_SUBTITULO =
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.BLUE);

    private static final Font FONT_NORMAL =
            FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);

    private static final Font FONT_HEADER =
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);

    /**
     * Genera el reporte PDF de usuarios
     */
    public static void generarReporteUsuarios(List<Usuario> usuarios, String rutaArchivo)
            throws Exception {

        Document documento = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(documento, new FileOutputStream(rutaArchivo));
        documento.open();

        agregarEncabezado(documento);
        agregarTablaUsuarios(documento, usuarios);
        agregarPiePagina(documento);

        documento.close();
    }

    // ================= ENCABEZADO =================

    private static void agregarEncabezado(Document documento) throws DocumentException {

        Paragraph titulo = new Paragraph("REPÚBLICA DEL ECUADOR", FONT_TITULO);
        titulo.setAlignment(Element.ALIGN_CENTER);
        documento.add(titulo);

        Paragraph subtitulo = new Paragraph("AGENCIA NACIONAL DE TRÁNSITO", FONT_SUBTITULO);
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        documento.add(subtitulo);

        Paragraph reporte = new Paragraph("REPORTE GENERAL DE USUARIOS DEL SISTEMA", FONT_SUBTITULO);
        reporte.setAlignment(Element.ALIGN_CENTER);
        reporte.setSpacingBefore(15);
        reporte.setSpacingAfter(15);
        documento.add(reporte);

        LineSeparator linea = new LineSeparator();
        linea.setLineColor(BaseColor.BLUE);
        documento.add(linea);
        documento.add(Chunk.NEWLINE);
    }

    // ================= TABLA =================

    private static void agregarTablaUsuarios(Document documento, List<Usuario> usuarios)
            throws DocumentException {

        PdfPTable tabla = new PdfPTable(7);
        tabla.setWidthPercentage(100);
        tabla.setSpacingBefore(10);

        tabla.setWidths(new float[]{1, 3, 3, 3, 3, 2, 2});

        agregarEncabezadoTabla(tabla, "ID");
        agregarEncabezadoTabla(tabla, "Nombres");
        agregarEncabezadoTabla(tabla, "Apellidos");
        agregarEncabezadoTabla(tabla, "Usuario");
        agregarEncabezadoTabla(tabla, "Rol");
        agregarEncabezadoTabla(tabla, "Estado");

        for (Usuario u : usuarios) {
            tabla.addCell(celda(u.getId().toString()));
            tabla.addCell(celda(u.getNombres()));
            tabla.addCell(celda(u.getApellidos()));
            tabla.addCell(celda(u.getUsername()));
            tabla.addCell(celda(u.getRol()));
            tabla.addCell(celda(u.isEstado() ? "Activo" : "Inactivo"));
        }

        documento.add(tabla);
    }

    private static void agregarEncabezadoTabla(PdfPTable tabla, String texto) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, FONT_HEADER));
        celda.setBackgroundColor(BaseColor.BLUE);
        celda.setHorizontalAlignment(Element.ALIGN_CENTER);
        celda.setPadding(5);
        tabla.addCell(celda);
    }

    private static PdfPCell celda(String texto) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, FONT_NORMAL));
        celda.setPadding(5);
        return celda;
    }

    // ================= PIE DE PÁGINA =================

    private static void agregarPiePagina(Document documento) throws DocumentException {

        documento.add(Chunk.NEWLINE);
        LineSeparator linea = new LineSeparator();
        linea.setLineColor(BaseColor.LIGHT_GRAY);
        documento.add(linea);

        Paragraph pie = new Paragraph(
                "Reporte generado automáticamente por el Sistema de Licencias de Conducir del Ecuador",
                FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY)
        );
        pie.setAlignment(Element.ALIGN_CENTER);
        pie.setSpacingBefore(10);
        documento.add(pie);

        Paragraph fecha = new Paragraph(
                "Fecha de generación: " +
                        java.time.LocalDateTime.now().format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
                        ),
                FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY)
        );
        fecha.setAlignment(Element.ALIGN_CENTER);
        documento.add(fecha);
    }
}

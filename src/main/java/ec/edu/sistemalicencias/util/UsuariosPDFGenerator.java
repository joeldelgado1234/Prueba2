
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

    // ======================== FUENTES ========================
    private static final Font FONT_TITULO =
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.DARK_GRAY);

    private static final Font FONT_SUBTITULO =
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new BaseColor(0, 82, 204)); // azul más legible

    private static final Font FONT_NORMAL =
            FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);

    private static final Font FONT_HEADER =
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);

    private static final Font FONT_PIE =
            FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY);

    // ======================== API ========================
    /**
     * Genera el reporte PDF de usuarios
     *
     * @param usuarios    lista de usuarios a reportar
     * @param rutaArchivo ruta completa del archivo PDF de salida (ej: "C:/reportes/usuarios.pdf")
     */
    public static void generarReporteUsuarios(List<Usuario> usuarios, String rutaArchivo)
            throws Exception {

        // Documento A4 apaisado con márgenes de 36 pts (≈ 0.5")
        Document documento = new Document(PageSize.A4.rotate(), 36, 36, 36, 36);
        PdfWriter.getInstance(documento, new FileOutputStream(rutaArchivo));
        documento.open();

        agregarEncabezado(documento);
        agregarTablaUsuarios(documento, usuarios);
        agregarPiePagina(documento);

        documento.close();
    }

    // ================= ENCABEZADO =================

    private static void agregarEncabezado(Document documento) throws DocumentException {

        Paragraph titulo = new Paragraph("USUARIOS", FONT_TITULO);
        titulo.setAlignment(Element.ALIGN_CENTER);
        documento.add(titulo);

        Paragraph reporte = new Paragraph("REPORTE GENERAL DE USUARIOS DEL SISTEMA", FONT_SUBTITULO);
        reporte.setAlignment(Element.ALIGN_CENTER);
        reporte.setSpacingBefore(15);
        reporte.setSpacingAfter(15);
        documento.add(reporte);

        LineSeparator linea = new LineSeparator();
        linea.setLineColor(new BaseColor(0, 82, 204)); // azul consistente
        documento.add(linea);
        documento.add(Chunk.NEWLINE);
    }

    // ================= TABLA =================

    private static void agregarTablaUsuarios(Document documento, List<Usuario> usuarios)
            throws DocumentException {

        // *** OJO: 6 columnas coherentes con los encabezados y las celdas ***
        PdfPTable tabla = new PdfPTable(6);
        tabla.setWidthPercentage(100);
        tabla.setSpacingBefore(10);
        tabla.setKeepTogether(false); // permite quebrar a la siguiente página si es necesario

        // Anchos relativos por columna (deben ser 6 valores)
        tabla.setWidths(new float[]{1.2f, 3f, 3f, 3f, 2.2f, 2f});

        // Encabezados (6)
        agregarEncabezadoTabla(tabla, "ID");
        agregarEncabezadoTabla(tabla, "Nombres");
        agregarEncabezadoTabla(tabla, "Apellidos");
        agregarEncabezadoTabla(tabla, "Usuario");
        agregarEncabezadoTabla(tabla, "Rol");
        agregarEncabezadoTabla(tabla, "Estado");

        // Marca que la primera fila es encabezado (se repetirá si la tabla se quiebra)
        tabla.setHeaderRows(1);

        // Filas
        for (Usuario u : usuarios) {
            tabla.addCell(celda(String.valueOf(u.getId())));
            tabla.addCell(celda(nvl(u.getNombres())));
            tabla.addCell(celda(nvl(u.getApellidos())));
            tabla.addCell(celda(nvl(u.getUsername())));
            tabla.addCell(celda(nvl(u.getRol())));
            tabla.addCell(celda(u.isEstado() ? "Activo" : "Inactivo"));
        }

        documento.add(tabla);
    }

    private static void agregarEncabezadoTabla(PdfPTable tabla, String texto) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, FONT_HEADER));
        celda.setBackgroundColor(new BaseColor(0, 82, 204)); // azul más legible
        celda.setHorizontalAlignment(Element.ALIGN_CENTER);
        celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celda.setPadding(6);
        celda.setBorderWidth(0.5f);
        tabla.addCell(celda);
    }

    private static PdfPCell celda(String texto) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, FONT_NORMAL));
        celda.setPadding(5);
        celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celda.setBorderWidth(0.5f);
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
                FONT_PIE
        );
        pie.setAlignment(Element.ALIGN_CENTER);
        pie.setSpacingBefore(10);
        documento.add(pie);

        Paragraph fecha = new Paragraph(
                "Fecha de generación: " +
                        java.time.LocalDateTime.now().format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
                        ),
                FONT_PIE
        );
        fecha.setAlignment(Element.ALIGN_CENTER);
        documento.add(fecha);
    }

    // ================= UTILIDADES =================

    /** Devuelve "" si el texto es null (para evitar "null" en el PDF). */
    private static String nvl(String s) {
        return s == null ? "" : s;
    }
}

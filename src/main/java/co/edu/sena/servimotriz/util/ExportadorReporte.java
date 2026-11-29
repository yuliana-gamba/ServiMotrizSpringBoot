package co.edu.sena.servimotriz.util;

import co.edu.sena.servimotriz.dto.ReporteServicioFila;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Genera el reporte de servicios en PDF y en Excel (.xlsx) SIN usar ninguna
 * librería externa: el PDF se escribe a mano con la fuente estándar Helvetica
 * y el .xlsx se arma con java.util.zip (un .xlsx es un ZIP de archivos XML).
 * Por eso el proyecto no necesita agregar ningún .jar nuevo.
 */
public class ExportadorReporte {

    // Ancho de cada carácter (cp1252, desde el 32 hasta el 255) en la fuente Helvetica, en milésimas de punto.
    private static final int[] ANCHO = {278,278,355,556,556,889,667,191,333,333,389,584,278,333,278,278,556,556,556,556,556,556,556,556,556,556,278,278,584,584,584,556,1015,667,667,722,722,667,611,778,722,278,500,667,556,833,722,778,667,778,722,667,611,722,667,944,667,667,611,278,278,278,469,556,333,556,556,500,556,556,278,556,556,222,222,500,222,833,556,556,556,556,333,500,278,556,500,722,500,500,500,334,260,334,584,761,556,761,222,556,333,1000,556,556,333,1000,667,333,1000,761,611,761,761,222,222,333,333,350,556,1000,333,1000,500,333,944,761,500,667,278,333,556,556,556,556,260,556,333,737,370,556,584,333,737,333,400,584,333,333,333,556,537,278,333,333,365,556,834,834,834,611,667,667,667,667,667,667,1000,722,667,667,667,667,278,278,278,278,722,722,778,778,778,778,778,584,778,722,722,722,722,667,667,611,556,556,556,556,556,556,889,500,556,556,556,556,278,278,278,278,556,556,556,556,556,556,556,584,611,556,556,556,556,500,556,500};

    private static final String[] ENCABEZADOS = {"N°", "Fecha", "Vehículo", "Descripción", "Medio de pago", "Mecánico", "Total"};

    private static DecimalFormat formatoDinero() {
        DecimalFormatSymbols s = new DecimalFormatSymbols(new Locale("es", "CO"));
        s.setGroupingSeparator('.');
        s.setDecimalSeparator(',');
        return new DecimalFormat("#,##0", s);
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }

    private static String vehiculo(ReporteServicioFila f) {
        return texto(f.getVehiculoPlaca()) + " (" + texto(f.getVehiculoMarca()) + ")";
    }

    private static String mecanico(ReporteServicioFila f) {
        return (f.getMecanicoNombre() == null || f.getMecanicoNombre().trim().isEmpty()) ? "-" : f.getMecanicoNombre();
    }

    // =====================================================================
    //  PDF
    // =====================================================================

    private static double anchoTexto(String t, double tam) {
        double suma = 0;
        for (int i = 0; i < t.length(); i++) {
            int c = t.charAt(i);
            if (c < 32 || c > 255) {
                c = '?';
            }
            suma += ANCHO[c - 32];
        }
        return suma * tam / 1000.0;
    }

    /** Recorta el texto con "..." para que quepa en el ancho indicado. */
    private static String ajustar(String t, double tam, double maxAncho) {
        if (anchoTexto(t, tam) <= maxAncho) {
            return t;
        }
        String puntos = "...";
        while (t.length() > 0 && anchoTexto(t + puntos, tam) > maxAncho) {
            t = t.substring(0, t.length() - 1);
        }
        return t + puntos;
    }

    private static String escaparPdf(String t) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c > 255) {
                c = '?';
            }
            if (c == '(' || c == ')' || c == '\\') {
                sb.append('\\');
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private static void escribir(StringBuilder pg, String fuente, double tam, double x, double y, String t) {
        pg.append("BT /").append(fuente).append(' ').append(tam).append(" Tf ")
          .append(x).append(' ').append(y).append(" Td (").append(escaparPdf(t)).append(") Tj ET\n");
    }

    private static void escribirDerecha(StringBuilder pg, String fuente, double tam, double xDerecha, double y, String t) {
        escribir(pg, fuente, tam, xDerecha - anchoTexto(t, tam), y, t);
    }

    private static void rectangulo(StringBuilder pg, double r, double g, double b, double x, double y, double w, double h) {
        pg.append(r).append(' ').append(g).append(' ').append(b).append(" rg ")
          .append(x).append(' ').append(y).append(' ').append(w).append(' ').append(h).append(" re f\n0 g\n");
    }

    public static byte[] generarPdf(List<ReporteServicioFila> filas, String filtros, double totalIngresos) throws IOException {
        final double PAG_W = 842, PAG_H = 595, MARGEN = 36, ALTO_FILA = 17, TAM = 9;
        // Columnas: x inicial y ancho (la última se alinea a la derecha)
        final double[] X = {36, 76, 140, 250, 490, 590, 734};
        final double[] A = {38, 62, 108, 238, 98, 140, 72};
        final double DERECHA = PAG_W - MARGEN;
        DecimalFormat dinero = formatoDinero();
        DateTimeFormatter fecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        List<StringBuilder> paginas = new ArrayList<>();
        StringBuilder pg = null;
        double y = 0;

        for (int i = 0; i <= filas.size(); i++) {
            // ¿Hace falta una página nueva? (la primera, o cuando no cabe otra fila + el total)
            boolean ultima = (i == filas.size());
            if (pg == null || y < MARGEN + 40 + (ultima ? 50 : 0)) {
                pg = new StringBuilder();
                paginas.add(pg);
                y = PAG_H - MARGEN;
                escribir(pg, "F2", 18, MARGEN, y - 14, "ServiMotriz - Reporte de servicios");
                escribir(pg, "F1", 9, MARGEN, y - 30, "Filtros: " + ajustar(filtros, 9, PAG_W - 2 * MARGEN - 40));
                escribir(pg, "F1", 9, MARGEN, y - 43, "Generado: " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
                y -= 62;
                // Encabezado de la tabla (amarillo de la marca)
                rectangulo(pg, 1, 0.8, 0, MARGEN, y - 4, PAG_W - 2 * MARGEN, ALTO_FILA);
                for (int c = 0; c < ENCABEZADOS.length; c++) {
                    if (c == 6) {
                        escribirDerecha(pg, "F2", TAM, X[c] + A[c], y, ENCABEZADOS[c]);
                    } else {
                        escribir(pg, "F2", TAM, X[c] + 2, y, ENCABEZADOS[c]);
                    }
                }
                y -= ALTO_FILA;
            }
            if (ultima) {
                break;
            }
            ReporteServicioFila f = filas.get(i);
            if (i % 2 == 1) {
                rectangulo(pg, 0.95, 0.95, 0.95, MARGEN, y - 4, PAG_W - 2 * MARGEN, ALTO_FILA);
            }
            escribir(pg, "F1", TAM, X[0] + 2, y, String.valueOf(f.getNumeroServicio()));
            escribir(pg, "F1", TAM, X[1] + 2, y, f.getFechaServicio() == null ? "" : fecha.format(f.getFechaServicio()));
            escribir(pg, "F1", TAM, X[2] + 2, y, ajustar(vehiculo(f), TAM, A[2] - 6));
            escribir(pg, "F1", TAM, X[3] + 2, y, ajustar(texto(f.getDescripcion()), TAM, A[3] - 6));
            escribir(pg, "F1", TAM, X[4] + 2, y, ajustar(texto(f.getMedioPago()), TAM, A[4] - 6));
            escribir(pg, "F1", TAM, X[5] + 2, y, ajustar(mecanico(f), TAM, A[5] - 6));
            escribirDerecha(pg, "F1", TAM, X[6] + A[6], y, "$" + dinero.format(f.getTotal()));
            y -= ALTO_FILA;
        }

        // Resumen final
        pg.append("0.5 w ").append(MARGEN).append(' ').append(y + 8).append(" m ").append(DERECHA).append(' ').append(y + 8).append(" l S\n");
        y -= 8;
        escribir(pg, "F2", 11, MARGEN, y, "Servicios encontrados: " + filas.size());
        escribirDerecha(pg, "F2", 11, DERECHA, y, "Total de ingresos: $" + dinero.format(totalIngresos));

        // Pie de página con numeración
        for (int p = 0; p < paginas.size(); p++) {
            String pie = "Página " + (p + 1) + " de " + paginas.size();
            escribirDerecha(paginas.get(p), "F1", 8, DERECHA, 20, pie);
        }

        // ---- Armado del archivo PDF ----
        List<byte[]> objetos = new ArrayList<>();
        objetos.add("<< /Type /Catalog /Pages 2 0 R >>".getBytes(StandardCharsets.ISO_8859_1));
        StringBuilder kids = new StringBuilder();
        for (int p = 0; p < paginas.size(); p++) {
            kids.append(5 + 2 * p).append(" 0 R ");
        }
        objetos.add(("<< /Type /Pages /Kids [" + kids + "] /Count " + paginas.size() + " >>").getBytes(StandardCharsets.ISO_8859_1));
        objetos.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>".getBytes(StandardCharsets.ISO_8859_1));
        objetos.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>".getBytes(StandardCharsets.ISO_8859_1));
        for (int p = 0; p < paginas.size(); p++) {
            int idContenido = 6 + 2 * p;
            objetos.add(("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + (int) PAG_W + " " + (int) PAG_H + "] "
                    + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + idContenido + " 0 R >>")
                    .getBytes(StandardCharsets.ISO_8859_1));
            byte[] contenido = paginas.get(p).toString().getBytes(StandardCharsets.ISO_8859_1);
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            o.write(("<< /Length " + contenido.length + " >>\nstream\n").getBytes(StandardCharsets.ISO_8859_1));
            o.write(contenido);
            o.write("\nendstream".getBytes(StandardCharsets.ISO_8859_1));
            objetos.add(o.toByteArray());
        }

        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        pdf.write("%PDF-1.4\n".getBytes(StandardCharsets.ISO_8859_1));
        long[] pos = new long[objetos.size()];
        for (int k = 0; k < objetos.size(); k++) {
            pos[k] = pdf.size();
            pdf.write(((k + 1) + " 0 obj\n").getBytes(StandardCharsets.ISO_8859_1));
            pdf.write(objetos.get(k));
            pdf.write("\nendobj\n".getBytes(StandardCharsets.ISO_8859_1));
        }
        long inicioXref = pdf.size();
        StringBuilder xref = new StringBuilder("xref\n0 " + (objetos.size() + 1) + "\n0000000000 65535 f \n");
        for (long p : pos) {
            xref.append(String.format("%010d 00000 n \n", p));
        }
        xref.append("trailer\n<< /Size ").append(objetos.size() + 1).append(" /Root 1 0 R >>\nstartxref\n")
            .append(inicioXref).append("\n%%EOF\n");
        pdf.write(xref.toString().getBytes(StandardCharsets.ISO_8859_1));
        return pdf.toByteArray();
    }

    // =====================================================================
    //  EXCEL (.xlsx)
    // =====================================================================

    private static String xml(String t) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            switch (c) {
                case '&': sb.append("&amp;"); break;
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '"': sb.append("&quot;"); break;
                default:
                    if (c >= 32 || c == '\t' || c == '\n') {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    private static String celdaTexto(String ref, String valor, int estilo) {
        return "<c r=\"" + ref + "\" s=\"" + estilo + "\" t=\"inlineStr\"><is><t>" + xml(valor) + "</t></is></c>";
    }

    private static String celdaNumero(String ref, double valor, int estilo) {
        return "<c r=\"" + ref + "\" s=\"" + estilo + "\"><v>" + valor + "</v></c>";
    }

    private static void agregar(ZipOutputStream zip, String nombre, String contenido) throws IOException {
        zip.putNextEntry(new ZipEntry(nombre));
        zip.write(contenido.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    public static byte[] generarXlsx(List<ReporteServicioFila> filas, String filtros, double totalIngresos) throws IOException {
        StringBuilder hoja = new StringBuilder();
        hoja.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        hoja.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");
        hoja.append("<cols><col min=\"1\" max=\"1\" width=\"8\" customWidth=\"1\"/><col min=\"2\" max=\"2\" width=\"13\" customWidth=\"1\"/>"
                + "<col min=\"3\" max=\"3\" width=\"22\" customWidth=\"1\"/><col min=\"4\" max=\"4\" width=\"40\" customWidth=\"1\"/>"
                + "<col min=\"5\" max=\"5\" width=\"20\" customWidth=\"1\"/><col min=\"6\" max=\"6\" width=\"26\" customWidth=\"1\"/>"
                + "<col min=\"7\" max=\"7\" width=\"16\" customWidth=\"1\"/></cols>");
        hoja.append("<sheetData>");
        hoja.append("<row r=\"1\">").append(celdaTexto("A1", "ServiMotriz - Reporte de servicios", 1)).append("</row>");
        hoja.append("<row r=\"2\">").append(celdaTexto("A2", "Filtros: " + filtros, 0)).append("</row>");
        hoja.append("<row r=\"3\">").append(celdaTexto("A3", "Generado: " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()), 0)).append("</row>");

        hoja.append("<row r=\"5\">");
        String[] cols = {"A", "B", "C", "D", "E", "F", "G"};
        for (int c = 0; c < ENCABEZADOS.length; c++) {
            hoja.append(celdaTexto(cols[c] + "5", ENCABEZADOS[c], 2));
        }
        hoja.append("</row>");

        int fila = 6;
        for (ReporteServicioFila f : filas) {
            String r = String.valueOf(fila);
            hoja.append("<row r=\"").append(r).append("\">");
            hoja.append(celdaNumero("A" + r, f.getNumeroServicio(), 0));
            if (f.getFechaServicio() != null) {
                LocalDate ld = f.getFechaServicio();
                long serie = ChronoUnit.DAYS.between(LocalDate.of(1899, 12, 30), ld);
                hoja.append(celdaNumero("B" + r, serie, 3));
            }
            hoja.append(celdaTexto("C" + r, vehiculo(f), 0));
            hoja.append(celdaTexto("D" + r, texto(f.getDescripcion()), 0));
            hoja.append(celdaTexto("E" + r, texto(f.getMedioPago()), 0));
            hoja.append(celdaTexto("F" + r, mecanico(f), 0));
            hoja.append(celdaNumero("G" + r, f.getTotal(), 4));
            hoja.append("</row>");
            fila++;
        }

        // Fila de total con fórmula (se recalcula si el usuario filtra o edita en Excel)
        int ultimaDatos = fila - 1;
        hoja.append("<row r=\"").append(fila + 1).append("\">");
        hoja.append(celdaTexto("F" + (fila + 1), "Total de ingresos", 2));
        if (filas.isEmpty()) {
            hoja.append(celdaNumero("G" + (fila + 1), 0, 5));
        } else {
            hoja.append("<c r=\"G").append(fila + 1).append("\" s=\"5\"><f>SUM(G6:G").append(ultimaDatos)
                .append(")</f><v>").append(totalIngresos).append("</v></c>");
        }
        hoja.append("</row>");
        hoja.append("</sheetData></worksheet>");

        String estilos = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                + "<numFmts count=\"2\"><numFmt numFmtId=\"164\" formatCode=\"&quot;$&quot;#,##0\"/>"
                + "<numFmt numFmtId=\"165\" formatCode=\"dd/mm/yyyy\"/></numFmts>"
                + "<fonts count=\"3\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"14\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"11\"/><name val=\"Calibri\"/></font></fonts>"
                + "<fills count=\"3\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill>"
                + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFFFCC00\"/><bgColor indexed=\"64\"/></patternFill></fill></fills>"
                + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
                + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
                + "<cellXfs count=\"6\">"
                + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
                + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/>"
                + "<xf numFmtId=\"0\" fontId=\"2\" fillId=\"2\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\"/>"
                + "<xf numFmtId=\"165\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/>"
                + "<xf numFmtId=\"164\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/>"
                + "<xf numFmtId=\"164\" fontId=\"2\" fillId=\"2\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\" applyFont=\"1\" applyFill=\"1\"/>"
                + "</cellXfs><cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles></styleSheet>";

        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(salida)) {
            agregar(zip, "[Content_Types].xml", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                    + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                    + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                    + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                    + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                    + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
                    + "</Types>");
            agregar(zip, "_rels/.rels", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                    + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                    + "</Relationships>");
            agregar(zip, "xl/workbook.xml", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
                    + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                    + "<sheets><sheet name=\"Reporte\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>");
            agregar(zip, "xl/_rels/workbook.xml.rels", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                    + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
                    + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
                    + "</Relationships>");
            agregar(zip, "xl/styles.xml", estilos);
            agregar(zip, "xl/worksheets/sheet1.xml", hoja.toString());
        }
        return salida.toByteArray();
    }
}

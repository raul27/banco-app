package com.banco.banco_api.reporte.service;

import com.banco.banco_api.reporte.controller.dto.ReporteCuentaItem;
import com.banco.banco_api.reporte.controller.dto.ReporteMovimientoItem;
import com.banco.banco_api.reporte.controller.dto.ReporteResponse;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

/**
 * Genera un PDF con bloques y tablas simples para el reporte de cuentas.
 */
@Component
public class PdfReporteRenderer {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final PDType1Font FONT = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private static final PDType1Font FONT_BOLD = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    public byte[] render(ReporteResponse reporte) {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.LETTER);
            doc.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                float margin = 42;
                float pageWidth = page.getMediaBox().getWidth() - (margin * 2);
                float y = page.getMediaBox().getHeight() - margin;

                y = writeText(cs, FONT_BOLD, 18, margin, y, "Estado de cuenta");
                y = writeText(cs, FONT, 11, margin, y, "Cliente: " + reporte.clienteNombre());
                y = writeText(cs, FONT, 11, margin, y,
                        "Rango: " + DATE_FMT.format(reporte.desde()) + " a " + DATE_FMT.format(reporte.hasta()));
                y -= 10;

                for (ReporteCuentaItem cuenta : reporte.cuentas()) {
                    y = writeCuentaHeader(cs, margin, y, pageWidth, cuenta);
                    y = writeTableHeader(cs, margin, y, pageWidth);

                    if (cuenta.movimientos().isEmpty()) {
                        y = writeEmptyRow(cs, margin, y, pageWidth, "No hubo movimientos en el rango seleccionado.");
                    } else {
                        for (ReporteMovimientoItem movimiento : cuenta.movimientos()) {
                            y = writeMovimientoRow(cs, margin, y, pageWidth, movimiento);
                        }
                    }

                    y -= 14;
                    if (y < 90) {
                        break;
                    }
                }
            }

            return finish(doc);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo generar el PDF", e);
        }
    }

    private float writeCuentaHeader(
            PDPageContentStream cs,
            float x,
            float y,
            float width,
            ReporteCuentaItem cuenta
    ) throws IOException {
        float boxHeight = 46;
        drawBox(cs, x, y - boxHeight, width, boxHeight);
        writeText(cs, FONT_BOLD, 12, x + 10, y - 14, "Cuenta " + cuenta.numeroCuenta() + " (" + cuenta.tipoCuenta() + ")");
        writeText(cs, FONT, 10, x + 10, y - 28,
                "Saldo: " + money(cuenta.saldo())
                        + "   Creditos: " + money(cuenta.totalCreditos())
                        + "   Debitos: " + money(cuenta.totalDebitos()));
        return y - boxHeight - 8;
    }

    private float writeTableHeader(PDPageContentStream cs, float x, float y, float width) throws IOException {
        float rowHeight = 20;
        drawBox(cs, x, y - rowHeight, width, rowHeight);
        float[] cols = columns(x, width);
        writeText(cs, FONT_BOLD, 9, cols[0] + 6, y - 13, "Fecha");
        writeText(cs, FONT_BOLD, 9, cols[1] + 6, y - 13, "Tipo");
        writeText(cs, FONT_BOLD, 9, cols[2] + 6, y - 13, "Valor");
        writeText(cs, FONT_BOLD, 9, cols[3] + 6, y - 13, "Saldo disponible");
        drawVerticals(cs, y, rowHeight, cols);
        return y - rowHeight;
    }

    private float writeMovimientoRow(
            PDPageContentStream cs,
            float x,
            float y,
            float width,
            ReporteMovimientoItem movimiento
    ) throws IOException {
        float rowHeight = 18;
        drawBox(cs, x, y - rowHeight, width, rowHeight);
        float[] cols = columns(x, width);
        writeText(cs, FONT, 9, cols[0] + 6, y - 12, DATE_FMT.format(movimiento.fecha()));
        writeText(cs, FONT, 9, cols[1] + 6, y - 12, movimiento.tipoMovimiento().name());
        writeText(cs, FONT, 9, cols[2] + 6, y - 12, money(movimiento.valor()));
        writeText(cs, FONT, 9, cols[3] + 6, y - 12, money(movimiento.saldoDisponible()));
        drawVerticals(cs, y, rowHeight, cols);
        return y - rowHeight;
    }

    private float writeEmptyRow(PDPageContentStream cs, float x, float y, float width, String text) throws IOException {
        float rowHeight = 18;
        drawBox(cs, x, y - rowHeight, width, rowHeight);
        writeText(cs, FONT, 9, x + 6, y - 12, text);
        return y - rowHeight;
    }

    private float[] columns(float x, float width) {
        return new float[] {
                x,
                x + (width * 0.26f),
                x + (width * 0.44f),
                x + (width * 0.66f)
        };
    }

    private void drawVerticals(PDPageContentStream cs, float y, float rowHeight, float[] cols) throws IOException {
        for (int i = 1; i < cols.length; i++) {
            cs.moveTo(cols[i], y);
            cs.lineTo(cols[i], y - rowHeight);
        }
        cs.stroke();
    }

    private void drawBox(PDPageContentStream cs, float x, float y, float width, float height) throws IOException {
        cs.addRect(x, y, width, height);
        cs.stroke();
    }

    private byte[] finish(PDDocument doc) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        doc.save(baos);
        return baos.toByteArray();
    }

    private float writeText(PDPageContentStream cs, PDType1Font font, int fontSize, float x, float y, String text)
            throws IOException {
        cs.beginText();
        cs.setFont(font, fontSize);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
        return y - (fontSize + 4);
    }

    private String money(BigDecimal value) {
        return value == null ? "0.00" : value.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }
}

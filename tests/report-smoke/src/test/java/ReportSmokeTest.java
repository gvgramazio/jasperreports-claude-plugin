import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TimeZone;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.export.HtmlExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleHtmlExporterOutput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.pdf.JRPdfExporter;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ReportSmokeTest {
    private static JasperReport report;

    @BeforeAll
    static void compileFixture() throws JRException, java.io.IOException {
        try (InputStream source = Objects.requireNonNull(
                ReportSmokeTest.class.getResourceAsStream("/reports/invoice.jrxml"))) {
            report = JasperCompileManager.compileReport(source);
        }
    }

    @Test
    void exportsDecimalTotalsAndUnicodeToIndependentlyParsedPdf() throws Exception {
        JasperPrint print = fill(List.of(row("Caf\u00e9", "0.10"), row("Tea", "0.20")));
        assertEquals(1, print.getPages().size());
        String text = pdfText(print, 1);
        assertTrue(text.contains("Synthetic invoice"));
        assertTrue(text.contains("Caf\u00e9"));
        assertTrue(text.contains("Tea"));
        assertTrue(text.contains("Total: 0.30"));
    }

    @Test
    void rendersEmptyInputWithoutDetailAndWithZeroTotal() throws Exception {
        String text = pdfText(fill(List.of()), 1);
        assertTrue(text.contains("Synthetic invoice"));
        assertTrue(text.contains("Total: 0.00"));
        assertFalse(text.contains("(no label)"));
    }

    @Test
    void handlesNullsAndLongTextWithoutLosingTrailingContent() throws Exception {
        String longLabel = "Long label ".repeat(30) + "END-OF-LABEL";
        JasperPrint print = fill(List.of(row(null, null), row(longLabel, "1.25")));
        String text = pdfText(print, 1);
        assertTrue(text.contains("(no label)"));
        assertTrue(text.contains("END-OF-LABEL"));
        assertTrue(text.contains("Total: 1.25"));
    }

    @Test
    void crossesPageBoundaryAndFreshFillsRepeatTheSameData() throws Exception {
        List<Map<String, ?>> rows = new ArrayList<>();
        for (int index = 1; index <= 50; index++) {
            rows.add(row("Item-" + index, "1.00"));
        }
        for (int run = 0; run < 2; run++) {
            String text = pdfText(fill(rows), 2);
            assertTrue(text.contains("Item-1"));
            assertTrue(text.contains("Item-50"));
            assertTrue(text.contains("Total: 50.00"));
        }
    }

    @Test
    void exportsExpectedValuesToHtml() throws Exception {
        JasperPrint print = fill(List.of(row("Tea", "1.25")));
        HtmlExporter exporter = new HtmlExporter();
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setExporterOutput(new SimpleHtmlExporterOutput(output));
        exporter.exportReport();
        String html = output.toString(StandardCharsets.UTF_8);
        assertTrue(html.contains("Tea"));
        assertTrue(html.contains("Total: 1.25"));
    }

    @Test
    void rejectsUndeclaredExpressionField() {
        String invalid = """
                <jasperReport name="Invalid" pageWidth="595" pageHeight="842"
                              columnWidth="555" leftMargin="20" rightMargin="20">
                  <detail>
                    <band height="20">
                      <element kind="textField" x="0" y="0" width="100" height="20">
                        <expression>$F{missing}</expression>
                      </element>
                    </band>
                  </detail>
                </jasperReport>
                """;
        JRException failure = assertThrows(JRException.class,
                () -> JasperCompileManager.compileReport(
                        new ByteArrayInputStream(invalid.getBytes(StandardCharsets.UTF_8))));
        assertTrue(failure.getMessage().contains("missing"));
    }

    private static Map<String, ?> row(String label, String amount) {
        Map<String, Object> row = new HashMap<>();
        row.put("label", label);
        row.put("amount", amount == null ? null : new BigDecimal(amount));
        return row;
    }

    private static JasperPrint fill(List<Map<String, ?>> rows) throws JRException {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("Title", "Synthetic invoice");
        parameters.put(JRParameter.REPORT_LOCALE, Locale.US);
        parameters.put(JRParameter.REPORT_TIME_ZONE, TimeZone.getTimeZone("UTC"));
        return JasperFillManager.fillReport(report, parameters, new JRMapCollectionDataSource(rows));
    }

    private static String pdfText(JasperPrint print, int expectedPages) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        JRPdfExporter exporter = new JRPdfExporter();
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(output));
        exporter.exportReport();
        try (PDDocument document = Loader.loadPDF(output.toByteArray())) {
            assertEquals(expectedPages, document.getNumberOfPages());
            return new PDFTextStripper().getText(document);
        }
    }
}

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TimeZone;
import java.util.regex.Pattern;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.export.HtmlExporter;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleHtmlExporterOutput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;
import net.sf.jasperreports.pdf.JRPdfExporter;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ReportSmokeTest {
    private static JasperReport report;

    @BeforeAll
    static void compileFixture() throws JRException, java.io.IOException {
        report = compileResource("/reports/invoice.jrxml");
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
        JasperPrint print = fill(List.of());
        String text = pdfText(print, 1);
        assertTrue(text.contains("Synthetic invoice"));
        assertTrue(text.contains("Total: 0.00"));
        assertFalse(text.contains("(no label)"));

        try (XSSFWorkbook workbook = xlsxWorkbook(print)) {
            XSSFSheet sheet = workbook.getSheet("Invoices");
            assertEquals(1, workbook.getNumberOfSheets());
            assertFalse(containsText(sheet, "(no label)"));
            assertTrue(containsText(sheet, "Total: 0.00"));
        }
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

        try (XSSFWorkbook workbook = xlsxWorkbook(fill(rows))) {
            assertEquals(1, workbook.getNumberOfSheets());
            XSSFSheet sheet = workbook.getSheet("Invoices");
            int previousRow = -1;
            for (int index = 1; index <= 50; index++) {
                Row item = findRowContaining(sheet, "Item-" + index);
                assertTrue(item.getRowNum() > previousRow);
                assertEquals(1.0, findAmountCell(item).getNumericCellValue(), 0.000001);
                previousRow = item.getRowNum();
            }
        }
    }

    @Test
    void exportsNumericAmountsAndDatesAsTypedXlsxCellsAndKeepsNullAmountsBlank()
            throws Exception {
        JasperPrint print = fill(List.of(row("Tea", "1.25"),
                row(null, null), row("No date", "2.50", null)));

        try (XSSFWorkbook workbook = xlsxWorkbook(print)) {
            assertEquals(1, workbook.getNumberOfSheets());
            XSSFSheet sheet = workbook.getSheet("Invoices");
            Row tea = findRowContaining(sheet, "Tea");
            Cell amount = findAmountCell(tea);
            assertEquals(CellType.NUMERIC, amount.getCellType());
            assertEquals(1.25, amount.getNumericCellValue(), 0.000001);

            Cell date = findDateCell(tea);
            assertEquals(CellType.NUMERIC, date.getCellType());
            assertTrue(DateUtil.isCellDateFormatted(date));
            assertEquals(LocalDate.of(2025, 1, 15),
                    DateUtil.getLocalDateTime(date.getNumericCellValue()).toLocalDate());

            Row nullAmount = findRowContaining(sheet, "(no label)");
            assertBlank(nullAmount.getCell(amount.getColumnIndex()));
            Row nullDate = findRowContaining(sheet, "No date");
            assertBlank(nullDate.getCell(date.getColumnIndex()));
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

    @Test
    void authoredInvoicePreservesTypedTotalsAcrossFreshFills() throws Exception {
        JasperReport authored = compileResource("/reports/authored-invoice.jrxml");
        List<Map<String, ?>> rows = List.of(row("Alpha", "0.10"), row("Beta", "0.20"));
        for (int run = 0; run < 2; run++) {
            assertAuthoredTotal(fill(authored, rows), "0.30");
        }
    }

    @Test
    void authoredInvoiceHandlesEmptyAndNullInput() throws Exception {
        JasperReport authored = compileResource("/reports/authored-invoice.jrxml");
        assertAuthoredTotal(fill(authored, List.of()), "0.00");
        assertAuthoredTotal(fill(authored, List.of(row(null, null), row("Gamma", "1.25"))),
                "1.25");
    }

    @Test
    void fixesStringDecimalExpressionsWithoutChangingTheInputContract() throws Exception {
        String source;
        try (InputStream input = Objects.requireNonNull(
                ReportSmokeTest.class.getResourceAsStream("/reports/string-amount.jrxml"))) {
            source = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
        String broken = source.replace("new java.math.BigDecimal($F{amount})", "$F{amount}");
        JRException compilation = assertThrows(JRException.class,
                () -> JasperCompileManager.compileReport(
                        new ByteArrayInputStream(broken.getBytes(StandardCharsets.UTF_8))));
        assertTrue(compilation.getMessage().contains("add"));
        assertTrue(compilation.getMessage().contains("String"));

        JasperReport corrected = compileResource("/reports/string-amount.jrxml");
        JasperPrint print = fill(corrected, List.of(Map.of("amount", "1.25")));
        assertEquals(new BigDecimal("2.25"), lastDecimalValue(print));
        assertTrue(pdfText(print, 1).contains("2.25"));

        JRException invalid = assertThrows(JRException.class,
                () -> fill(corrected, List.of(Map.of("amount", "not-a-decimal"))));
        Throwable cause = invalid;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        assertInstanceOf(NumberFormatException.class, cause);
    }

    private static JasperReport compileResource(String resource)
            throws JRException, java.io.IOException {
        try (InputStream source = Objects.requireNonNull(
                ReportSmokeTest.class.getResourceAsStream(resource))) {
            return JasperCompileManager.compileReport(source);
        }
    }

    private static void assertAuthoredTotal(JasperPrint print, String expected) throws Exception {
        assertEquals(0, new BigDecimal(expected).compareTo(lastDecimalValue(print)));
        String text = pdfText(print, 1);
        assertTrue(text.contains("Synthetic invoice"));
        assertTrue(text.matches("(?s).*Total\\s+" + Pattern.quote(expected) + "\\b.*"), text);
    }

    private static BigDecimal lastDecimalValue(JasperPrint print) {
        return print.getPages().stream()
                .flatMap(page -> page.getElements().stream())
                .filter(JRPrintText.class::isInstance)
                .map(JRPrintText.class::cast)
                .map(JRPrintText::getValue)
                .filter(BigDecimal.class::isInstance)
                .map(BigDecimal.class::cast)
                .reduce((previous, current) -> current)
                .orElseThrow(() -> new AssertionError("No decimal print value"));
    }

    private static Map<String, ?> row(String label, String amount) {
        return row(label, amount, Date.valueOf("2025-01-15"));
    }

    private static Map<String, ?> row(String label, String amount, Date invoiceDate) {
        Map<String, Object> row = new HashMap<>();
        row.put("label", label);
        row.put("amount", amount == null ? null : new BigDecimal(amount));
        row.put("invoiceDate", invoiceDate);
        return row;
    }

    private static JasperPrint fill(List<Map<String, ?>> rows) throws JRException {
        return fill(report, rows);
    }

    private static JasperPrint fill(JasperReport template, List<Map<String, ?>> rows)
            throws JRException {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("Title", "Synthetic invoice");
        parameters.put(JRParameter.REPORT_LOCALE, Locale.US);
        parameters.put(JRParameter.REPORT_TIME_ZONE, TimeZone.getTimeZone("UTC"));
        return JasperFillManager.fillReport(template, parameters, new JRMapCollectionDataSource(rows));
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

    private static XSSFWorkbook xlsxWorkbook(JasperPrint print) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        JRXlsxExporter exporter = new JRXlsxExporter();
        SimpleXlsxReportConfiguration configuration = new SimpleXlsxReportConfiguration();
        configuration.setDetectCellType(true);
        configuration.setOnePagePerSheet(false);
        configuration.setRemoveEmptySpaceBetweenRows(true);
        configuration.setRemoveEmptySpaceBetweenColumns(true);
        configuration.setSheetNames(new String[] {"Invoices"});
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setConfiguration(configuration);
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(output));
        exporter.exportReport();
        return new XSSFWorkbook(new ByteArrayInputStream(output.toByteArray()));
    }

    private static Row findRowContaining(XSSFSheet sheet, String value) {
        for (Row row : sheet) {
            if (containsText(row, value)) {
                return row;
            }
        }
        throw new AssertionError("No row contains: " + value);
    }

    private static boolean containsText(XSSFSheet sheet, String value) {
        for (Row row : sheet) {
            if (containsText(row, value)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsText(Row row, String value) {
        for (Cell cell : row) {
            if (cell.getCellType() == CellType.STRING
                    && value.equals(cell.getStringCellValue())) {
                return true;
            }
        }
        return false;
    }

    private static Cell findAmountCell(Row row) {
        for (Cell cell : row) {
            if (cell.getCellType() == CellType.NUMERIC
                    && !DateUtil.isCellDateFormatted(cell)) {
                return cell;
            }
        }
        throw new AssertionError("No numeric amount cell in row " + row.getRowNum());
    }

    private static Cell findDateCell(Row row) {
        for (Cell cell : row) {
            if (cell.getCellType() == CellType.NUMERIC
                    && DateUtil.isCellDateFormatted(cell)) {
                return cell;
            }
        }
        throw new AssertionError("No date cell in row " + row.getRowNum());
    }

    private static void assertBlank(Cell cell) {
        assertTrue(cell == null || cell.getCellType() == CellType.BLANK
                || (cell.getCellType() == CellType.STRING && cell.getStringCellValue().isEmpty()),
                "Expected a blank cell");
    }
}

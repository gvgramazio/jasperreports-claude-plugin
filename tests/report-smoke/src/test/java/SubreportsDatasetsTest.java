import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.util.JRSaver;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SubreportsDatasetsTest {
    private static final String MASTER = "/reports/customer-orders.jrxml";
    private static final List<String> EXPECTED = List.of("Customer Acme", "Line Acme A: 1.50",
            "Line Acme B: 2.00", "Total Acme: 3.50", "Item Acme A", "Item Acme B", "Customer Beta",
            "Line Beta C: 4.00", "Total Beta: 4.00", "Item Beta C", "Grand total: 7.50");

    private static JasperReport lines;

    @TempDir
    Path dir;

    @BeforeAll
    static void compileSubreport() throws Exception {
        lines = Reports.compileResource("/reports/order-lines.jrxml");
    }

    @Test
    void packagedSubreportLoadsThroughTheReportClassLoader() throws Exception {
        ByteArrayOutputStream compiled = new ByteArrayOutputStream();
        JRSaver.saveObject(lines, compiled);
        Path jar = dir.resolve("reports.jar");
        try (JarOutputStream out = new JarOutputStream(Files.newOutputStream(jar))) {
            out.putNextEntry(new JarEntry("reports/order-lines.jasper"));
            out.write(compiled.toByteArray());
        }
        try (URLClassLoader loader = new URLClassLoader(new URL[] {jar.toUri().toURL()}, null)) {
            Map<String, Object> parameters = new HashMap<>();
            parameters.put(JRParameter.REPORT_CLASS_LOADER, loader);
            assertEquals(EXPECTED, fill(Reports.compileResource(MASTER), parameters, orders()));
        }
    }

    @Test
    void missingSubreportFailsTheFill() throws Exception {
        JRException failure = assertThrows(JRException.class,
                () -> fill(Reports.compileResource(MASTER), new HashMap<>(), orders()));
        assertEquals("Resource not found at: reports/order-lines.jasper.", failure.getMessage());
    }

    @Test
    void compiledSubreportParameterFillsEachChildWithItsOwnDataAndReturnsTotals() throws Exception {
        assertEquals(EXPECTED, fill(Reports.compileResource(MASTER), withLines(), orders()));
    }

    @Test
    void returnedTotalInTheSameBandNeedsBandEvaluation() throws Exception {
        List<String> texts = fill(variant("\n               evaluationTime=\"Band\"", ""), withLines(), orders());
        assertEquals(List.of("Total Acme: null", "Total Beta: 3.50"), matching(texts, "Total "));
        assertTrue(texts.contains("Grand total: 7.50"));
    }

    @Test
    void sharedDataSourceIsConsumedByTheFirstChild() throws Exception {
        JasperReport shared = variant(
                "new net.sf.jasperreports.engine.data.JRMapCollectionDataSource($F{lines})", "$P{SharedLines}",
                "<parameter name=\"LinesReport\"",
                "<parameter name=\"SharedLines\" class=\"net.sf.jasperreports.engine.JRDataSource\"/>\n"
                        + "  <parameter name=\"LinesReport\"");
        Map<String, Object> parameters = withLines();
        parameters.put("SharedLines", lineSource("A", "1.50", "C", "4.00"));
        List<String> texts = fill(shared, parameters, orders());
        assertEquals(List.of("Line Acme A: 1.50", "Line Acme C: 4.00"), matching(texts, "Line "));
        assertEquals(List.of("Total Acme: 5.50", "Total Beta: null"), matching(texts, "Total "));
        assertEquals(List.of(), matching(texts, "Item "));
    }

    @Test
    void emptyChildDataReturnsNullTotals() throws Exception {
        assertEquals(List.of("Customer Empty", "Total Empty: null", "Grand total: null"),
                fill(Reports.compileResource(MASTER), withLines(), List.of(customer("Empty"))));
    }

    private static JasperReport variant(String... replacements) throws Exception {
        String source = Reports.readResource(MASTER);
        for (int i = 0; i < replacements.length; i += 2) {
            assertTrue(source.contains(replacements[i]), replacements[i]);
            source = source.replace(replacements[i], replacements[i + 1]);
        }
        return Reports.compileSource(source);
    }

    private static Map<String, Object> withLines() {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("LinesReport", lines);
        return parameters;
    }

    private static List<Map<String, ?>> orders() {
        return List.of(customer("Acme", "A", "1.50", "B", "2.00"), customer("Beta", "C", "4.00"));
    }

    private static Map<String, ?> customer(String name, String... productAmounts) {
        Map<String, Object> row = new HashMap<>();
        row.put("customer", name);
        row.put("lines", lineRows(productAmounts));
        return row;
    }

    private static JRDataSource lineSource(String... productAmounts) {
        return new JRMapCollectionDataSource(lineRows(productAmounts));
    }

    private static List<Map<String, ?>> lineRows(String... productAmounts) {
        List<Map<String, ?>> rows = new ArrayList<>();
        for (int i = 0; i < productAmounts.length; i += 2) {
            Map<String, Object> line = new HashMap<>();
            line.put("product", productAmounts[i]);
            line.put("amount", new BigDecimal(productAmounts[i + 1]));
            rows.add(line);
        }
        return rows;
    }

    private static List<String> matching(List<String> texts, String prefix) {
        return texts.stream().filter(text -> text.startsWith(prefix)).toList();
    }

    private static List<String> fill(JasperReport report, Map<String, Object> parameters,
            List<Map<String, ?>> rows) throws JRException {
        return Reports.printedTexts(JasperFillManager.fillReport(report, parameters,
                new JRMapCollectionDataSource(rows)));
    }
}

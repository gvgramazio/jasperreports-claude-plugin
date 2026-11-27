import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ExpressionsGroupsTest {
    private static final String RESOURCE = "/reports/regional-sales.jrxml";

    private static JasperReport report;

    @BeforeAll
    static void compileFixture() throws Exception {
        report = Reports.compileResource(RESOURCE);
    }

    @Test
    void orderedInputProducesExactSubtotalsAndReportTotals() throws Exception {
        List<String> texts = fill(report, List.of(sale("north", "A", "0.10"),
                sale("north", "B", "0.20"), sale("north", "C", null), sale("south", "D", "5.00")));
        assertEquals(List.of("Subtotal north: 0.30 (2 amounts)", "Subtotal south: 5.00 (1 amounts)"),
                matching(texts, "Subtotal "));
        assertEquals(List.of("Header total north: 0.30", "Header total south: 5.00"),
                matching(texts, "Header total "));
        assertTrue(texts.contains("Report total: 5.30"));
        assertTrue(texts.contains("Summary total: 5.30"));
    }

    @Test
    void groupHeaderWithoutDelayedEvaluationShowsTheResetValue() throws Exception {
        JasperReport early = Reports.compileSource(Reports.readResource(RESOURCE)
                .replace(" evaluationTime=\"Group\" evaluationGroup=\"Region\"", ""));
        List<String> texts = fill(early, List.of(sale("north", "A", "0.10"),
                sale("north", "B", "0.20")));
        assertEquals(List.of("Header total north: 0"), matching(texts, "Header total "));
        assertEquals(List.of("Subtotal north: 0.30 (2 amounts)"), matching(texts, "Subtotal "));
    }

    @Test
    void unsortedInputSplitsGroupsUnlessTheReportSortsIt() throws Exception {
        List<Map<String, ?>> unsorted = List.of(sale("north", "A", "0.10"),
                sale("south", "D", "5.00"), sale("north", "B", "0.20"));
        assertEquals(List.of("Subtotal north: 0.10 (1 amounts)", "Subtotal south: 5.00 (1 amounts)",
                "Subtotal north: 0.20 (1 amounts)"), matching(fill(report, unsorted), "Subtotal "));

        JasperReport sorted = Reports.compileSource(Reports.readResource(RESOURCE)
                .replaceFirst("  <variable ", "  <sortField name=\"region\"/>\n  <variable "));
        List<String> texts = fill(sorted, unsorted);
        assertEquals(List.of("Subtotal north: 0.30 (2 amounts)", "Subtotal south: 5.00 (1 amounts)"),
                matching(texts, "Subtotal "));
        assertTrue(texts.contains("Report total: 5.30"));
    }

    @Test
    void emptyInputUsesTheNoDataSectionInsteadOfNullGroups() throws Exception {
        assertEquals(List.of("No sales for the selected period. Report total: 0"),
                fill(report, List.of()));

        JasperReport allSections = Reports.compileSource(Reports.readResource(RESOURCE)
                .replace("whenNoDataType=\"NoDataSection\"", "whenNoDataType=\"AllSectionsNoDetail\""));
        List<String> texts = fill(allSections, List.of());
        assertEquals(List.of("Subtotal null: 0 (null amounts)"), matching(texts, "Subtotal "));
        assertTrue(texts.contains("Report total: 0"));
    }

    @Test
    void reportCountGuardHidesTheFirstGroupHeader() throws Exception {
        JasperReport guarded = Reports.compileSource(Reports.readResource(RESOURCE)
                .replaceFirst("<groupHeader>\\s*<band height=\"20\">",
                        "<groupHeader><band height=\"20\"><printWhenExpression><![CDATA[\\$V{REPORT_COUNT} > 0]]></printWhenExpression>"));
        List<String> texts = fill(guarded, List.of(sale("north", "A", "0.10"),
                sale("south", "B", "5.00")));
        assertEquals(List.of("Region south"), matching(texts, "Region "));
    }

    private static List<String> matching(List<String> texts, String prefix) {
        return texts.stream().filter(text -> text.startsWith(prefix)).toList();
    }

    private static Map<String, ?> sale(String region, String product, String amount) {
        Map<String, Object> row = new HashMap<>();
        row.put("region", region);
        row.put("product", product);
        row.put("amount", amount == null ? null : new BigDecimal(amount));
        return row;
    }

    private static List<String> fill(JasperReport template, List<Map<String, ?>> rows)
            throws JRException {
        return Reports.printedTexts(JasperFillManager.fillReport(template, new HashMap<>(),
                new JRMapCollectionDataSource(rows)));
    }
}

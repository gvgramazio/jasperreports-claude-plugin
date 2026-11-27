import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRPrintElement;
import net.sf.jasperreports.engine.JRPrintFrame;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import org.junit.jupiter.api.Test;

class TablesCrosstabsTest {
    @Test
    void crosstabPrintsCellsAndAllTotals() throws Exception {
        JasperPrint print = fillCrosstab(List.of(sale("North", "Q1", "1.10"), sale("North", "Q3", "2.00"), sale("South", "Q2", "3.00")));

        assertEquals(List.of("Column Q1", "Column Q2", "Column Q3", "Column total",
                "Row North", "North Q1: 1.10", "North Q2: 0", "North Q3: 2.00", "North all quarters: 3.10",
                "Row South", "South Q1: 0", "South Q2: 3.00", "South Q3: 0", "South all quarters: 3.00",
                "Row total", "All regions Q1: 1.10", "All regions Q2: 3.00", "All regions Q3: 2.00", "Grand total: 6.10"),
                Reports.printedTexts(print));
    }

    @Test
    void crosstabSumTreatsMissingAndNullMeasuresAsZero() throws Exception {
        JasperPrint print = fillCrosstab(List.of(sale("North", "Q1", "1.00"), sale("South", "Q2", null)));
        List<String> texts = Reports.printedTexts(print);

        assertTrue(texts.contains("North Q2: 0"), texts.toString());
        assertTrue(texts.contains("South Q2: 0"), texts.toString());
        assertTrue(texts.contains("Grand total: 1.00"), texts.toString());
    }

    @Test
    void countMeasureSeparatesMissingCellsFromZeroSales() throws Exception {
        String source = Reports.readResource("/reports/sales-crosstab.jrxml")
                .replace("</measure>", "</measure><measure name=\"Rows\" class=\"java.lang.Integer\" calculation=\"Count\"><expression><![CDATA[$F{amount}]]></expression></measure>")
                .replace("$V{Region} + \" \" + $V{Quarter} + \": \" + $V{Amount}", "$V{Region} + \" \" + $V{Quarter} + \": \" + ($V{Rows} == 0 ? \"-\" : String.valueOf($V{Amount}))")
                .replace("<element kind=\"crosstab\" ", "<element kind=\"crosstab\" repeatColumnHeaders=\"true\" repeatRowHeaders=\"true\" ");
        JasperPrint print = JasperFillManager.fillReport(Reports.compileSource(source), new HashMap<>(),
                new JRMapCollectionDataSource(List.of(sale("North", "Q1", "0.00"), sale("North", "Q2", "2.00"), sale("South", "Q1", null))));
        List<String> texts = Reports.printedTexts(print);

        assertTrue(texts.containsAll(List.of("North Q1: 0.00", "North Q2: 2.00", "South Q1: -", "South Q2: -")), texts.toString());
        assertTrue(texts.contains("Grand total: 2.00"), texts.toString());
    }

    @Test
    void crosstabWithoutRowsPrintsNothing() throws Exception {
        JasperPrint print = fillCrosstab(List.of());

        assertEquals(1, print.getPages().size());
        assertEquals(List.of(), Reports.printedTexts(print));
    }

    @Test
    void wideCrosstabBreaksColumnsAndRepeatsRowHeaders() throws Exception {
        List<Map<String, ?>> sales = new ArrayList<>();
        for (int quarter = 1; quarter <= 8; quarter++) {
            for (String region : List.of("North", "South")) {
                sales.add(sale(region, "Q" + quarter, "1.00"));
            }
        }
        List<String> texts = Reports.printedTexts(fillCrosstab(sales));

        assertEquals(3, texts.stream().filter("Row North"::equals).count(), texts.toString());
        assertTrue(texts.indexOf("Column Q5") > texts.indexOf("All regions Q4: 2.00"), texts.toString());
        assertEquals("Grand total: 16.00", texts.get(texts.size() - 1));
    }

    @Test
    void tablePrintsGroupSubtotalsAndRepeatsColumnHeaderOnEachPage() throws Exception {
        List<Map<String, ?>> rows = new ArrayList<>();
        for (int i = 1; i <= 14; i++) {
            rows.add(sale(i <= 7 ? "North" : "South", "P" + i, "1.00"));
        }
        JasperPrint print = fillTable(tableReport(null), rows);

        assertEquals(2, print.getPages().size());
        List<String> first = pageTexts(print, 0);
        List<String> second = pageTexts(print, 1);
        assertEquals(List.of("Product", "Amount"), first.subList(0, 2));
        assertEquals(List.of("Product", "Amount"), second.subList(0, 2));
        assertTrue(first.containsAll(List.of("Subtotal North", "= 7.00")), first.toString());
        assertEquals(List.of("Subtotal South", "= 7.00", "Total", "= 14.00"), second.subList(second.size() - 4, second.size()));
    }

    @Test
    void emptyTableIsBlankUnlessItsNoDataTypeKeepsSections() throws Exception {
        assertEquals(List.of(), Reports.printedTexts(fillTable(tableReport(null), List.of())));
        assertEquals(List.of("Product", "Amount", "Subtotal null", "= null", "Total", "= null"),
                Reports.printedTexts(fillTable(tableReport("AllSectionsNoDetail"), List.of())));
    }

    private static JasperPrint fillCrosstab(List<Map<String, ?>> sales) throws Exception {
        return JasperFillManager.fillReport(Reports.compileResource("/reports/sales-crosstab.jrxml"), new HashMap<>(), new JRMapCollectionDataSource(sales));
    }

    private static JasperReport tableReport(String whenNoDataType) throws Exception {
        if (whenNoDataType == null) {
            return Reports.compileResource("/reports/sales-table.jrxml");
        }
        return Reports.compileSource(Reports.readResource("/reports/sales-table.jrxml")
                .replace("<component kind=\"table\">", "<component kind=\"table\" whenNoDataType=\"" + whenNoDataType + "\">"));
    }

    private static JasperPrint fillTable(JasperReport report, List<Map<String, ?>> rows) throws Exception {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("Rows", rows);
        return JasperFillManager.fillReport(report, parameters, new JREmptyDataSource(1));
    }

    private static List<String> pageTexts(JasperPrint print, int page) {
        return texts(print.getPages().get(page).getElements());
    }

    private static List<String> texts(List<JRPrintElement> elements) {
        List<String> out = new ArrayList<>();
        for (JRPrintElement element : elements) {
            if (element instanceof JRPrintFrame frame) {
                out.addAll(texts(frame.getElements()));
            } else if (element instanceof JRPrintText text) {
                out.add(text.getFullText());
            }
        }
        return out;
    }

    private static Map<String, ?> sale(String region, String key, String amount) {
        Map<String, Object> sale = new HashMap<>();
        sale.put("region", region);
        sale.put("quarter", key);
        sale.put("product", key);
        sale.put("amount", amount == null ? null : new BigDecimal(amount));
        return sale;
    }
}

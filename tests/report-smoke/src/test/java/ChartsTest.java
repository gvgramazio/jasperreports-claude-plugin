import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sf.jasperreports.engine.JRPrintImage;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import org.jfree.data.category.CategoryDataset;
import org.junit.jupiter.api.Test;

class ChartsTest {
    private static final List<Map<String, ?>> DUPLICATED = List.of(sale("North", "Q1", "1.10"), sale("North", "Q2", "2.00"),
            sale("South", "Q1", "3.00"), sale("North", "Q1", "5.00"), sale("South", "Q2", null));

    @Test
    void chartSeriesMatchDistinctInputAndTheReportTotal() throws Exception {
        JasperPrint print = fill(Reports.compileResource("/reports/sales-chart.jrxml"),
                List.of(sale("North", "Q1", "1.10"), sale("North", "Q2", "2.00"), sale("South", "Q1", "3.00"), sale("South", "Q2", null)));
        CategoryDataset dataset = capturedDataset();

        assertEquals(List.of("North", "South"), dataset.getRowKeys());
        assertEquals(List.of("Q1", "Q2"), dataset.getColumnKeys());
        assertEquals(new BigDecimal("1.10"), dataset.getValue("North", "Q1"));
        assertEquals(new BigDecimal("3.00"), dataset.getValue("South", "Q1"));
        assertNull(dataset.getValue("South", "Q2"));
        assertEquals(new BigDecimal("6.10"), sum(dataset));
        assertEquals(List.of("Total: 6.10"), Reports.printedTexts(print));
        assertTrue(print.getPages().get(0).getElements().stream().anyMatch(JRPrintImage.class::isInstance));
        assertTrue(Reports.pdfBytes(print).length > 0);
    }

    @Test
    void duplicateCategoryKeepsOnlyTheLastValue() throws Exception {
        JasperPrint print = fill(Reports.compileResource("/reports/sales-chart.jrxml"), DUPLICATED);
        CategoryDataset dataset = capturedDataset();

        assertEquals(new BigDecimal("5.00"), dataset.getValue("North", "Q1"));
        assertEquals(new BigDecimal("10.00"), sum(dataset));
        assertEquals(List.of("Total: 11.10"), Reports.printedTexts(print));
        assertNotEquals(new BigDecimal("11.10"), sum(dataset));
    }

    @Test
    void groupIncrementedSumMakesTheChartMatchTheTotal() throws Exception {
        String source = Reports.readResource("/reports/sales-chart.jrxml")
                .replace("<field name=\"region\"", "<sortField name=\"region\"/><sortField name=\"quarter\"/><field name=\"region\"")
                .replace("<variable name=\"Total\"", "<variable name=\"CellTotal\" class=\"java.math.BigDecimal\" resetType=\"Group\" resetGroup=\"Cell\" calculation=\"Sum\">"
                        + "<expression><![CDATA[$F{amount}]]></expression></variable><variable name=\"Total\"")
                .replace("<summary", "<group name=\"Cell\"><expression><![CDATA[$F{region} + \"|\" + $F{quarter}]]></expression></group><summary")
                .replace("<dataset kind=\"category\">", "<dataset kind=\"category\" incrementType=\"Group\" incrementGroup=\"Cell\">")
                .replace("<valueExpression><![CDATA[$F{amount}]]>", "<valueExpression><![CDATA[$V{CellTotal}]]>");
        JasperPrint print = fill(Reports.compileSource(source), DUPLICATED);
        CategoryDataset dataset = capturedDataset();

        assertEquals(new BigDecimal("6.10"), dataset.getValue("North", "Q1"));
        assertEquals(new BigDecimal("11.10"), sum(dataset));
        assertEquals(List.of("Total: 11.10"), Reports.printedTexts(print));
    }

    @Test
    void missingChartsModuleFailsToCompileAndToLoadACompiledReport() throws Exception {
        byte[] source = Reports.readResource("/reports/sales-chart.jrxml").replace(" customizerClass=\"ChartCapture\"", "")
                .getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream compiled = new ByteArrayOutputStream();
        JasperCompileManager.compileReportToStream(new ByteArrayInputStream(source), compiled);

        String compileFailure = withoutChartsModule("net.sf.jasperreports.engine.JasperCompileManager", "compileReport", source);
        assertTrue(compileFailure.startsWith("Could not resolve type id 'chart' as a subtype of `net.sf.jasperreports.engine.JRChild`"), compileFailure);
        assertEquals("Class net.sf.jasperreports.charts.base.JRBaseChart is not visible to deserialization.",
                withoutChartsModule("net.sf.jasperreports.engine.util.JRLoader", "loadObject", compiled.toByteArray()));
    }

    private static String withoutChartsModule(String className, String method, byte[] input) throws Exception {
        List<URL> urls = new ArrayList<>();
        String classPath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        for (String entry : classPath.split(File.pathSeparator)) {
            if (!new File(entry).getName().startsWith("jasperreports-charts-")) {
                urls.add(new File(entry).toURI().toURL());
            }
        }
        Thread thread = Thread.currentThread();
        ClassLoader previous = thread.getContextClassLoader();
        try (URLClassLoader loader = new URLClassLoader(urls.toArray(new URL[0]), ClassLoader.getPlatformClassLoader())) {
            thread.setContextClassLoader(loader);
            try {
                loader.loadClass(className).getMethod(method, java.io.InputStream.class).invoke(null, new ByteArrayInputStream(input));
                throw new AssertionError("Expected a failure without jasperreports-charts");
            } catch (InvocationTargetException e) {
                // Read the message while the isolated loader is open; JasperReports resolves it lazily.
                return Reports.rootCause(e.getCause()).getMessage();
            }
        } finally {
            thread.setContextClassLoader(previous);
        }
    }

    private static JasperPrint fill(JasperReport report, List<Map<String, ?>> sales) throws Exception {
        ChartCapture.CHARTS.clear();
        return JasperFillManager.fillReport(report, new HashMap<>(), new JRMapCollectionDataSource(sales));
    }

    private static CategoryDataset capturedDataset() {
        assertEquals(1, ChartCapture.CHARTS.size());
        return ChartCapture.CHARTS.get(0).getCategoryPlot().getDataset();
    }

    private static BigDecimal sum(CategoryDataset dataset) {
        BigDecimal total = BigDecimal.ZERO;
        for (int row = 0; row < dataset.getRowCount(); row++) {
            for (int column = 0; column < dataset.getColumnCount(); column++) {
                Number value = dataset.getValue(row, column);
                if (value != null) {
                    total = total.add((BigDecimal) value);
                }
            }
        }
        return total;
    }

    private static Map<String, ?> sale(String region, String quarter, String amount) {
        Map<String, Object> sale = new HashMap<>();
        sale.put("region", region);
        sale.put("quarter", quarter);
        sale.put("amount", amount == null ? null : new BigDecimal(amount));
        return sale;
    }
}

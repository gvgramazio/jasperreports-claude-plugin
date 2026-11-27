import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.data.JRCsvDataSource;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.data.JRXmlDataSource;
import net.sf.jasperreports.json.data.JsonDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class DataSourcesTest {
    private static final String NORTH_SUMMARY = "Rows: 3 Total: 0.30";
    private static final String EMPTY_SUMMARY = "Rows: 0 Total: 0.00";

    private static Connection connection;
    private static JasperReport report;

    @BeforeAll
    static void createDatabase() throws Exception {
        connection = DriverManager.getConnection("jdbc:h2:mem:orders;DB_CLOSE_DELAY=-1");
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE orders (id INT PRIMARY KEY, region VARCHAR(20),"
                    + " customer VARCHAR(40), amount DECIMAL(10, 2))");
            statement.execute("INSERT INTO orders VALUES (1, 'north', 'Alpha', 0.10),"
                    + " (2, 'north', 'Beta', 0.20), (3, 'north', NULL, NULL),"
                    + " (4, 'south', 'Gamma', 5.00)");
        }
        report = Reports.compileResource("/reports/orders.jrxml");
    }

    @AfterAll
    static void closeDatabase() throws SQLException {
        connection.close();
    }

    @Test
    void jdbcQueryBindsParametersAndRunsAFreshStatementPerFill() throws Exception {
        for (int run = 0; run < 2; run++) {
            JasperPrint print = fillJdbc(report, "north");
            List<String> texts = Reports.printedTexts(print);
            assertTrue(texts.contains("Alpha"));
            assertTrue(texts.contains("(no customer)"));
            assertTrue(texts.contains(NORTH_SUMMARY), texts.toString());
            assertTrue(Reports.pdfText(print, 1).contains(NORTH_SUMMARY));
        }
    }

    @Test
    void jdbcQueryTreatsInjectedTextAsABoundValue() throws Exception {
        List<String> texts = Reports.printedTexts(fillJdbc(report, "north' OR '1'='1"));
        assertTrue(texts.contains(EMPTY_SUMMARY), texts.toString());
    }

    @Test
    void rawSubstitutionExecutesUntrustedTextAsSql() throws Exception {
        String raw = Reports.readResource("/reports/orders.jrxml")
                .replace("region = $P{Region}", "region = '$P!{Region}'");
        JasperReport unsafe = Reports.compileSource(raw);
        assertTrue(Reports.printedTexts(fillJdbc(unsafe, "north"))
                .contains(NORTH_SUMMARY));
        List<String> injected = Reports.printedTexts(fillJdbc(unsafe, "north' OR '1'='1"));
        assertTrue(injected.contains("Rows: 4 Total: 5.30"), injected.toString());
    }

    @Test
    void emptyJdbcResultKeepsSummaryWithZeroTotal() throws Exception {
        List<String> texts = Reports.printedTexts(fillJdbc(report, "east"));
        assertTrue(texts.contains("Synthetic orders"));
        assertTrue(texts.contains(EMPTY_SUMMARY), texts.toString());
    }

    @Test
    void collectionDataSourceIsConsumedByTheFillThatUsesIt() throws Exception {
        List<Map<String, ?>> rows = List.of(order("Alpha", "0.10"), order("Beta", "0.20"),
                order(null, null));
        JRMapCollectionDataSource shared = new JRMapCollectionDataSource(rows);
        assertTrue(Reports.printedTexts(fill(shared)).contains(NORTH_SUMMARY));
        assertTrue(Reports.printedTexts(fill(shared)).contains(EMPTY_SUMMARY));
        assertTrue(Reports.printedTexts(fill(new JRMapCollectionDataSource(rows)))
                .contains(NORTH_SUMMARY));
    }

    @Test
    void beanDataSourceUsesGetterProperties() throws Exception {
        List<Order> orders = List.of(new Order("Alpha", new BigDecimal("0.10")),
                new Order("Beta", new BigDecimal("0.20")), new Order(null, null));
        assertSummary(new JRBeanCollectionDataSource(orders), NORTH_SUMMARY);
        assertSummary(new JRBeanCollectionDataSource(List.of()), EMPTY_SUMMARY);
    }

    @Test
    void csvDataSourceConvertsDecimalTextButKeepsBlankTextAsEmpty() throws Exception {
        List<String> texts = Reports.printedTexts(
                fill(csv("customer,amount\nAlpha,0.10\nBeta,0.20\n,\n")));
        assertTrue(texts.contains(NORTH_SUMMARY), texts.toString());
        assertFalse(texts.contains("(no customer)"));
        assertSummary(csv("customer,amount\n"), EMPTY_SUMMARY);
    }

    @Test
    void jsonDataSourceSelectsRecordsAndKeepsNulls() throws Exception {
        String json = """
                {"orders": [
                  {"customer": "Alpha", "amount": 0.10},
                  {"customer": "Beta", "amount": 0.20},
                  {"customer": null, "amount": null}
                ]}
                """;
        assertSummary(new JsonDataSource(utf8(json), "orders"), NORTH_SUMMARY);
        assertSummary(new JsonDataSource(utf8("{\"orders\": []}"), "orders"), EMPTY_SUMMARY);
    }

    @Test
    void xmlDataSourceSelectsNodesWithFieldDescriptions() throws Exception {
        String xml = """
                <orders>
                  <order><customer>Alpha</customer><amount>0.10</amount></order>
                  <order><customer>Beta</customer><amount>0.20</amount></order>
                  <order/>
                </orders>
                """;
        assertSummary(new JRXmlDataSource(utf8(xml), "/orders/order"), NORTH_SUMMARY);
        assertSummary(new JRXmlDataSource(utf8("<orders/>"), "/orders/order"), EMPTY_SUMMARY);
    }

    public static final class Order {
        private final String customer;
        private final BigDecimal amount;

        Order(String customer, BigDecimal amount) {
            this.customer = customer;
            this.amount = amount;
        }

        public String getCustomer() {
            return customer;
        }

        public BigDecimal getAmount() {
            return amount;
        }
    }

    private static void assertSummary(JRDataSource dataSource, String expected) throws Exception {
        List<String> texts = Reports.printedTexts(fill(dataSource));
        assertTrue(texts.contains(expected), texts.toString());
        if (expected.equals(NORTH_SUMMARY)) {
            assertTrue(texts.contains("Alpha"));
            assertTrue(texts.contains("(no customer)"));
            assertEquals(1, texts.stream().filter("0.20"::equals).count());
        }
    }

    private static JRCsvDataSource csv(String content) {
        JRCsvDataSource dataSource = new JRCsvDataSource(new StringReader(content));
        dataSource.setUseFirstRowAsHeader(true);
        return dataSource;
    }

    private static ByteArrayInputStream utf8(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

    private static Map<String, ?> order(String customer, String amount) {
        Map<String, Object> row = new HashMap<>();
        row.put("customer", customer);
        row.put("amount", amount == null ? null : new BigDecimal(amount));
        return row;
    }

    private static JasperPrint fillJdbc(JasperReport template, String region) throws JRException {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("Region", region);
        return JasperFillManager.fillReport(template, parameters, connection);
    }

    private static JasperPrint fill(JRDataSource dataSource) throws JRException {
        return JasperFillManager.fillReport(report, new HashMap<>(), dataSource);
    }
}

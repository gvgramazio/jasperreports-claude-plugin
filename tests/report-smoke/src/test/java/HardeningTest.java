import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.HashMap;
import java.util.Map;

import net.sf.jasperreports.engine.DefaultJasperReportsContext;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRPropertiesUtil;
import net.sf.jasperreports.engine.JRRuntimeException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperReportsContext;
import net.sf.jasperreports.engine.SimpleJasperReportsContext;
import net.sf.jasperreports.compilers.ReportClassFilter;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.export.HtmlExporter;
import net.sf.jasperreports.engine.query.JRAbstractQueryExecuter;
import net.sf.jasperreports.engine.util.DeserializationClassFilter;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.renderers.BatikUserAgent;
import net.sf.jasperreports.repo.DefaultRepositoryService;
import org.junit.jupiter.api.Test;

class HardeningTest {
    @Test
    void reportsVersionMatchedSecurityDefaults() {
        JasperReportsContext context = DefaultJasperReportsContext.getInstance();
        JRPropertiesUtil properties = JRPropertiesUtil.getInstance(context);

        assertFalse(properties.getBooleanProperty(ReportClassFilter.PROPERTY_CLASS_FILTER_ENABLED));
        assertTrue(properties.getBooleanProperty(DeserializationClassFilter.PROPERTY_CLASS_FILTER_ENABLED));
        assertTrue(properties.getBooleanProperty(JRAbstractQueryExecuter.PROPERTY_QUERY_PARAMETER_CLAUSE_ENABLED));
        assertFalse(properties.getBooleanProperty(DefaultRepositoryService.PROPERTY_URL_FILTER_ENABLED));
        assertTrue(properties.getBooleanProperty(DefaultRepositoryService.PROPERTY_FILES_ENABLED));
        assertFalse(properties.getBooleanProperty(BatikUserAgent.PROPERTY_ALLOW_EXTERNAL_RESOURCES));
        assertFalse(properties.getBooleanProperty(HtmlExporter.PROPERTY_HREF_FILTER_ENABLED));
    }

    @Test
    void enabledReportClassFilterRejectsAnUnlistedExpressionResult() throws Exception {
        SimpleJasperReportsContext context = newContext();
        context.setProperty(ReportClassFilter.PROPERTY_CLASS_FILTER_ENABLED, "true");
        assertTrue(new ReportClassFilter(context).isFilteringEnabled());
        String jrxml = """
                <jasperReport name="hardeningExpression" language="groovy" pageWidth="200" pageHeight="100"
                    columnWidth="180" leftMargin="10" rightMargin="10" topMargin="10" bottomMargin="10">
                  <title height="20">
                    <element kind="textField" uuid="00000000-0000-0000-0000-000000000001"
                        x="0" y="0" width="100" height="20">
                      <expression><![CDATA[new java.util.Random()]]></expression>
                    </element>
                  </title>
                </jasperReport>
                """;
        JasperDesign design = JRXmlLoader.load(context,
                new ByteArrayInputStream(jrxml.getBytes(StandardCharsets.UTF_8)));
        var report = JasperCompileManager.getInstance(context).compile(design);

        JRException failure = assertThrows(JRException.class,
                () -> JasperFillManager.getInstance(context).fill(
                        report, new HashMap<>(), new JREmptyDataSource(1)));
        assertTrue(Reports.rootCause(failure).getMessage().contains("java.util.Random"));
    }

    @Test
    void disabledRawQueryClausesFailBeforeSqlExecution() throws Exception {
        SimpleJasperReportsContext context = newContext();
        context.setProperty(JRAbstractQueryExecuter.PROPERTY_QUERY_PARAMETER_CLAUSE_ENABLED, "false");
        String jrxml = """
                <jasperReport name="hardeningQuery" pageWidth="200" pageHeight="100"
                    columnWidth="180" leftMargin="10" rightMargin="10" topMargin="10" bottomMargin="10">
                  <parameter name="Clause" class="java.lang.String"/>
                  <query language="sql"><![CDATA[SELECT 1 WHERE $P!{Clause}]]></query>
                  <field name="VALUE" class="java.lang.Integer"/>
                  <detail>
                    <band height="20"/>
                  </detail>
                </jasperReport>
                """;
        JasperDesign design = JRXmlLoader.load(context,
                new ByteArrayInputStream(jrxml.getBytes(StandardCharsets.UTF_8)));
        var report = JasperCompileManager.getInstance(context).compile(design);

        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:hardening")) {
            JRRuntimeException failure = assertThrows(JRRuntimeException.class,
                    () -> JasperFillManager.getInstance(context).fill(
                            report, new HashMap<>(Map.of("Clause", "1=1")), connection));
            assertNotNull(failure.getMessage());
            assertTrue(failure.getMessage().toLowerCase().contains("not allowed"));
        }
    }

    @Test
    void urlWhitelistRejectsAnUnlistedRemoteResourceWithoutFetchingIt() {
        SimpleJasperReportsContext context = newContext();
        context.setProperty(DefaultRepositoryService.PROPERTY_URL_FILTER_ENABLED, "true");
        context.setProperty(DefaultRepositoryService.PROPERTY_URL_WHITELIST_PREFIX + "assets",
                "https://assets\\.example\\.test/reports/.*");

        DefaultRepositoryService repository = new DefaultRepositoryService(context);

        assertNull(repository.getInputStream("https://untrusted.example.invalid/image.svg"));
    }

    private static SimpleJasperReportsContext newContext() {
        return new SimpleJasperReportsContext(DefaultJasperReportsContext.getInstance());
    }
}

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.export.JRCsvExporter;
import net.sf.jasperreports.engine.export.JRCsvMetadataExporter;
import net.sf.jasperreports.engine.export.JRXmlExporter;
import net.sf.jasperreports.export.SimpleCsvExporterConfiguration;
import net.sf.jasperreports.export.SimpleCsvMetadataExporterConfiguration;
import net.sf.jasperreports.export.SimpleCsvMetadataReportConfiguration;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleWriterExporterOutput;
import net.sf.jasperreports.export.SimpleXmlExporterOutput;
import net.sf.jasperreports.json.export.JsonMetadataExporter;
import net.sf.jasperreports.json.export.SimpleJsonMetadataReportConfiguration;
import net.sf.jasperreports.json.export.XmlMetadataExporter;
import org.h2.tools.Csv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

class DataExportsTest {
    private static final String[] COLUMNS = {"id", "name", "amount", "note"};
    private static final String QUOTED_NAME = "caf\u00e9; \"wide\"";
    private static final String MULTILINE_NOTE = "First line\nA&B <ok> ]]> end";
    private static JasperReport report;

    @BeforeAll
    static void compileFixture() throws Exception {
        report = Reports.compileResource("/reports/data-exports.jrxml");
    }

    @Test
    void metadataCsvPreservesColumnsEscapingAndExplicitFormulaPolicy() throws Exception {
        JasperPrint print = fill(rows());
        assertEquals(2, print.getPages().size());

        List<List<String>> csv = parseCsv(exportMetadataCsv(print, false, false), null);
        assertEquals(List.of("id", "name", "amount", "note"), csv.get(0));
        assertEquals(5, csv.size());
        assertEquals(List.of("1", QUOTED_NAME, "12.50", MULTILINE_NOTE), csv.get(1));
        assertEquals(Arrays.asList("2", "=1+1", null, null), csv.get(2));
        assertEquals(Arrays.asList("3", null, "0.00", null), csv.get(3));
        assertEquals(Arrays.asList("4", null, "4.25", "end"), csv.get(4));

        List<List<String>> escaped = parseCsv(exportMetadataCsv(print, true, false), null);
        assertEquals(" =1+1", escaped.get(2).get(1));
        assertEquals(QUOTED_NAME, escaped.get(1).get(1));
    }

    @Test
    void carriageReturnCanBeNormalizedDespiteFieldEnclosure() throws Exception {
        JasperPrint print = fill(List.of(row(5, "first\rsecond", "1.00", "end")));
        byte[] output = exportMetadataCsv(print, false, true);
        String text = new String(output, StandardCharsets.UTF_8);
        assertTrue(text.contains("\"first\nsecond\""));
        assertFalse(text.contains("first\rsecond"));
        List<List<String>> enclosedCsv = parseCsv(output, null);
        assertEquals(2, enclosedCsv.size());
        assertEquals(List.of("5", "first\nsecond", "1.00", "end"), enclosedCsv.get(1));
    }

    @Test
    void layoutCsvAlsoExportsUnmappedReportText() throws Exception {
        JasperPrint print = fill(rows());
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        JRCsvExporter exporter = new JRCsvExporter();
        SimpleCsvExporterConfiguration configuration = new SimpleCsvExporterConfiguration();
        configuration.setFieldDelimiter(";");
        configuration.setRecordDelimiter("\r\n");
        exporter.setConfiguration(configuration);
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setExporterOutput(new SimpleWriterExporterOutput(output, StandardCharsets.UTF_8.name()));
        exporter.exportReport();

        List<List<String>> csv = parseCsv(output.toByteArray(), COLUMNS);
        assertTrue(csv.stream().flatMap(List::stream).anyMatch("Decorative report title"::equals));
        assertTrue(csv.stream().flatMap(List::stream).anyMatch(QUOTED_NAME::equals));
    }

    @Test
    void metadataJsonAndXmlPreserveSchemaTypedValuesAndEscaping() throws Exception {
        JasperPrint print = fill(rows());
        JsonNode json = new ObjectMapper().readTree(exportJson(print, null));
        assertTrue(json.isArray());
        assertEquals(4, json.size());
        List<String> jsonKeys = new ArrayList<>();
        json.get(0).fieldNames().forEachRemaining(jsonKeys::add);
        assertEquals(List.of("id", "name", "amount", "note"), jsonKeys);
        assertTrue(json.get(0).get("id").isNumber());
        assertEquals(1, json.get(0).get("id").intValue());
        assertEquals(QUOTED_NAME, json.get(0).get("name").textValue());
        assertTrue(json.get(0).get("amount").isNumber());
        assertEquals(0, new BigDecimal("12.50").compareTo(json.get(0).get("amount").decimalValue()));
        assertEquals(MULTILINE_NOTE, json.get(0).get("note").textValue());
        assertTrue(json.get(1).get("amount").isNull());
        assertEquals("", json.get(1).get("note").textValue());
        assertEquals("", json.get(2).get("name").textValue());
        assertEquals("", json.get(3).get("name").textValue());

        Document xml = parseXml(exportMetadataXml(print));
        Element root = xml.getDocumentElement();
        assertEquals("records", root.getTagName());
        NodeList records = root.getElementsByTagName("record");
        assertEquals(4, records.getLength());
        Element first = (Element) records.item(0);
        assertEquals(List.of("id", "name", "amount", "note"), elementNames(first));
        assertEquals("1", first.getElementsByTagName("id").item(0).getTextContent());
        assertEquals(QUOTED_NAME, first.getElementsByTagName("name").item(0).getTextContent());
        assertEquals("12.50", first.getElementsByTagName("amount").item(0).getTextContent());
        assertEquals(MULTILINE_NOTE, first.getElementsByTagName("note").item(0).getTextContent());
        Element second = (Element) records.item(1);
        assertEquals("null", second.getElementsByTagName("amount").item(0).getTextContent());
        assertEquals("", second.getElementsByTagName("note").item(0).getTextContent());
    }

    @Test
    void printXmlIsNotSemanticMetadataXml() throws Exception {
        JasperPrint print = fill(rows());
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        JRXmlExporter exporter = new JRXmlExporter();
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setExporterOutput(new SimpleXmlExporterOutput(output, StandardCharsets.UTF_8.name()));
        exporter.exportReport();

        Document xml = parseXml(output.toByteArray());
        assertEquals("jasperPrint", xml.getDocumentElement().getLocalName());
        assertEquals(2, xml.getElementsByTagNameNS("*", "page").getLength());
        assertEquals(0, xml.getElementsByTagName("record").getLength());
    }

    @Test
    void rejectsInvalidSchemaAndDetectsEmptyMetadataOutput(@TempDir Path temp) throws Exception {
        Path invalidSchema = temp.resolve("invalid-schema.json");
        Files.writeString(invalidSchema, "{\"_type\":\"array\"}");
        SimpleJsonMetadataReportConfiguration configuration = new SimpleJsonMetadataReportConfiguration();
        configuration.setOverrideHints(true);
        configuration.setJsonSchemaResource(invalidSchema.toString());
        assertThrows(JRException.class, () -> exportJson(fill(rows()), configuration));

        JasperPrint empty = fill(List.of());
        assertTrue(empty.getPages().isEmpty());
        assertEquals(0, exportJson(empty, null).length);
        byte[] emptyXml = exportMetadataXml(empty);
        assertEquals("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n",
                new String(emptyXml, StandardCharsets.UTF_8));
        assertThrows(SAXException.class, () -> parseXml(emptyXml));
    }

    private static JasperPrint fill(List<Map<String, ?>> rows) throws JRException {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put(JRParameter.REPORT_LOCALE, Locale.US);
        parameters.put(JRParameter.REPORT_TIME_ZONE, TimeZone.getTimeZone("UTC"));
        return JasperFillManager.fillReport(report, parameters, new JRMapCollectionDataSource(rows));
    }

    private static List<Map<String, ?>> rows() {
        return List.of(
                row(1, QUOTED_NAME, "12.50", MULTILINE_NOTE),
                row(2, "=1+1", null, null),
                row(3, "", "0.00", ""),
                row(4, null, "4.25", "end"));
    }

    private static Map<String, ?> row(int id, String name, String amount, String note) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", id);
        row.put("name", name);
        row.put("amount", amount == null ? null : new BigDecimal(amount));
        row.put("note", note);
        return row;
    }

    private static byte[] exportMetadataCsv(JasperPrint print, boolean escapeFormula, boolean forceEnclosure)
            throws JRException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        JRCsvMetadataExporter exporter = new JRCsvMetadataExporter();
        SimpleCsvMetadataReportConfiguration reportConfiguration = new SimpleCsvMetadataReportConfiguration();
        reportConfiguration.setColumnNames(COLUMNS);
        reportConfiguration.setWriteHeader(true);
        SimpleCsvMetadataExporterConfiguration outputConfiguration = new SimpleCsvMetadataExporterConfiguration();
        outputConfiguration.setFieldDelimiter(";");
        outputConfiguration.setRecordDelimiter("\r\n");
        outputConfiguration.setEscapeFormula(escapeFormula);
        outputConfiguration.setForceFieldEnclosure(forceEnclosure);
        exporter.setConfiguration(reportConfiguration);
        exporter.setConfiguration(outputConfiguration);
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setExporterOutput(new SimpleWriterExporterOutput(output, StandardCharsets.UTF_8.name()));
        exporter.exportReport();
        return output.toByteArray();
    }

    private static byte[] exportJson(JasperPrint print, SimpleJsonMetadataReportConfiguration configuration)
            throws JRException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        JsonMetadataExporter exporter = new JsonMetadataExporter();
        if (configuration != null) {
            exporter.setConfiguration(configuration);
        }
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setExporterOutput(new SimpleWriterExporterOutput(output, StandardCharsets.UTF_8.name()));
        exporter.exportReport();
        return output.toByteArray();
    }

    private static byte[] exportMetadataXml(JasperPrint print) throws JRException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        XmlMetadataExporter exporter = new XmlMetadataExporter();
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setExporterOutput(new SimpleWriterExporterOutput(output, StandardCharsets.UTF_8.name()));
        exporter.exportReport();
        return output.toByteArray();
    }

    private static List<List<String>> parseCsv(byte[] bytes, String[] columnNames) throws Exception {
        Csv parser = new Csv();
        parser.setFieldSeparatorRead(';');
        parser.setCaseSensitiveColumnNames(true);
        parser.setPreserveWhitespace(true);
        List<List<String>> rows = new ArrayList<>();
        try (ResultSet result = parser.read(
                new StringReader(new String(bytes, StandardCharsets.UTF_8)), columnNames)) {
            if (columnNames == null) {
                List<String> header = new ArrayList<>();
                for (int i = 1; i <= result.getMetaData().getColumnCount(); i++) {
                    header.add(result.getMetaData().getColumnLabel(i));
                }
                rows.add(header);
            }
            while (result.next()) {
                List<String> row = new ArrayList<>();
                for (int i = 1; i <= result.getMetaData().getColumnCount(); i++) {
                    row.add(result.getString(i));
                }
                rows.add(row);
            }
        }
        return rows;
    }

    private static Document parseXml(byte[] bytes) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        return factory.newDocumentBuilder().parse(new ByteArrayInputStream(bytes));
    }

    private static List<String> elementNames(Element element) {
        List<String> names = new ArrayList<>();
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child.getNodeType() == Node.ELEMENT_NODE) {
                names.add(child.getNodeName());
            }
        }
        return names;
    }
}

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.math.BigDecimal;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRPrintElement;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.util.JRFontNotFoundException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

class StylesFontsTest {
    private static final String TEMPLATE = "<template><![CDATA[\"styles/labels.jrtx\"]]></template>";
    private static final String SIGNED = "<style name=\"Signed\" style=\"Amount\">";
    private static final String MULTILINGUAL = "Zürich – Ελληνικά – Привет";

    @Test
    void templateStylesAreInheritedAndConditionalStyleMarksNegativeAmounts() throws Exception {
        List<JRPrintText> texts = texts(fill(Reports.compileResource("/reports/styled-labels.jrxml")));

        JRPrintText label = texts.get(0);
        assertEquals(MULTILINGUAL, label.getFullText());
        assertEquals("DejaVu Sans", label.getFontName());
        assertEquals(9f, label.getFontSize());
        assertTrue(label.isBold());
        assertEquals(new Color(0x1F, 0x3A, 0x5F), label.getForecolor());
        assertEquals(Color.BLACK, texts.get(1).getForecolor());
        assertEquals("-3.00", texts.get(3).getFullText());
        assertEquals(new Color(0xCC, 0, 0), texts.get(3).getForecolor());
    }

    @Test
    void pdfEmbedsPackagedFontAndKeepsNonAsciiText() throws Exception {
        byte[] pdf = JasperExportManager.exportReportToPdf(fill(Reports.compileResource("/reports/styled-labels.jrxml")));

        try (PDDocument document = Loader.loadPDF(pdf)) {
            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains(MULTILINGUAL), text);
            assertTrue(text.contains("Łódź refund"), text);
            List<PDFont> fonts = fonts(document);
            assertEquals(2, fonts.size());
            for (PDFont font : fonts) {
                assertTrue(font.isEmbedded(), font.getName());
                assertTrue(font.getName().matches("[A-Z]{6}\\+DejaVuSans(-Bold)?"), font.getName());
            }
        }
    }

    @Test
    void javaLogicalFontSilentlyDropsNonLatinGlyphsInPdf() throws Exception {
        String source = Reports.readResource("/reports/styled-labels.jrxml")
                .replace(TEMPLATE, "<style name=\"Label\" fontName=\"SansSerif\"/><style name=\"Amount\" fontName=\"SansSerif\"/>");
        byte[] pdf = JasperExportManager.exportReportToPdf(fill(Reports.compileSource(source)));

        try (PDDocument document = Loader.loadPDF(pdf)) {
            String text = new PDFTextStripper().getText(document);
            assertFalse(text.contains("Ελληνικά"), text);
            assertFalse(text.contains("Łódź"), text);
            assertTrue(text.contains("Zürich"), text);
            List<PDFont> fonts = fonts(document);
            assertEquals(1, fonts.size());
            assertEquals("Helvetica", fonts.get(0).getName());
            assertFalse(fonts.get(0).isEmbedded());
        }
    }

    @Test
    void missingFontCompilesButFailsWhenFilled() throws Exception {
        String source = Reports.readResource("/reports/styled-labels.jrxml")
                .replace(SIGNED, "<style name=\"Signed\" style=\"Amount\" fontName=\"No Such Font\">");
        JasperReport report = Reports.compileSource(source);

        Exception failure = assertThrows(Exception.class, () -> fill(report));
        Throwable cause = Reports.rootCause(failure);
        assertTrue(cause instanceof JRFontNotFoundException, cause.toString());
        assertEquals("Font \"No Such Font\" is not available to the JVM. See the Javadoc for more details.", cause.getMessage());

        JasperReport ignoring = Reports.compileSource(source.replace(TEMPLATE,
                "<property name=\"net.sf.jasperreports.awt.ignore.missing.font\" value=\"true\"/>" + TEMPLATE));
        assertTrue(JasperExportManager.exportReportToPdf(fill(ignoring)).length > 0);
    }

    @Test
    void missingTemplateFailsWhenFilled() throws Exception {
        JasperReport report = Reports.compileSource(Reports.readResource("/reports/styled-labels.jrxml")
                .replace("styles/labels.jrtx", "styles/missing.jrtx"));

        Throwable cause = Reports.rootCause(assertThrows(Exception.class, () -> fill(report)));
        assertTrue(cause instanceof JRException, cause.toString());
        assertEquals("Byte data not found at: styles/missing.jrtx.", cause.getMessage());
    }

    @Test
    void localStyleReplacesTemplateStyleWithTheSameName() throws Exception {
        String source = Reports.readResource("/reports/styled-labels.jrxml")
                .replace("<field name=\"label\"", "<style name=\"Label\" fontName=\"DejaVu Sans\" fontSize=\"14\"/><field name=\"label\"");
        JRPrintText label = texts(fill(Reports.compileSource(source))).get(0);

        assertEquals(14f, label.getFontSize());
        assertFalse(label.isBold());
        assertEquals(Color.BLACK, label.getForecolor());
    }

    @Test
    void templateConditionalStyleAcceptsOnlySimpleReferences() throws Exception {
        Path template = Files.createTempDirectory("jrtx").resolve("conditional.jrtx");
        Files.writeString(template, "<jasperTemplate><style name=\"Signed\" fontName=\"DejaVu Sans\"><conditionalStyle forecolor=\"#CC0000\">"
                + "<conditionExpression><![CDATA[$F{amount}.signum() < 0]]></conditionExpression></conditionalStyle></style></jasperTemplate>");
        String original = Reports.readResource("/reports/styled-labels.jrxml");
        String source = original.replaceAll("(?s)<style name=\"Signed\".*?</style>",
                "<template><![CDATA[\"" + template.toString().replace("\\", "/") + "\"]]></template>");
        assertFalse(source.equals(original));
        JasperReport report = Reports.compileSource(source);

        Throwable cause = Reports.rootCause(assertThrows(Exception.class, () -> fill(report)));
        assertEquals("Interpreted expression $F{amount}.signum() < 0 is not a simple parameter/field/variable/resource message reference.", cause.getMessage());
    }

    @Test
    void customFontExtensionOnTheClasspathRegistersAndEmbedsFamily() throws Exception {
        Path extension = Files.createTempDirectory("font-extension");
        Files.createDirectories(extension.resolve("fonts"));
        Files.writeString(extension.resolve("jasperreports_extension.properties"),
                "net.sf.jasperreports.extension.registry.factory.simple.font.families=net.sf.jasperreports.engine.fonts.SimpleFontExtensionsRegistryFactory\n"
                + "net.sf.jasperreports.extension.simple.font.families.synthetic=fonts/synthetic-fonts.xml\n");
        Files.writeString(extension.resolve("fonts/synthetic-fonts.xml"), "<fontFamilies><fontFamily name=\"Synthetic Serif\">"
                + "<normal>net/sf/jasperreports/fonts/dejavu/DejaVuSerif.ttf</normal><bold>net/sf/jasperreports/fonts/dejavu/DejaVuSerif-Bold.ttf</bold>"
                + "<pdfEncoding>Identity-H</pdfEncoding><pdfEmbedded>true</pdfEmbedded></fontFamily></fontFamilies>");
        String source = Reports.readResource("/reports/styled-labels.jrxml")
                .replace(TEMPLATE, "<style name=\"Label\" fontName=\"Synthetic Serif\"/><style name=\"Amount\" fontName=\"Synthetic Serif\"/>");
        Thread thread = Thread.currentThread();
        ClassLoader previous = thread.getContextClassLoader();
        try (URLClassLoader loader = new URLClassLoader(new URL[] {extension.toUri().toURL()}, previous)) {
            thread.setContextClassLoader(loader);
            byte[] pdf = JasperExportManager.exportReportToPdf(fill(Reports.compileSource(source)));
            try (PDDocument document = Loader.loadPDF(pdf)) {
                assertTrue(new PDFTextStripper().getText(document).contains(MULTILINGUAL));
                List<PDFont> fonts = fonts(document);
                assertEquals(1, fonts.size());
                assertTrue(fonts.get(0).getName().endsWith("+DejaVuSerif"), fonts.get(0).getName());
                assertTrue(fonts.get(0).isEmbedded());
            }
        } finally {
            thread.setContextClassLoader(previous);
        }
    }

    private static JasperPrint fill(JasperReport report) throws JRException {
        return JasperFillManager.fillReport(report, new HashMap<>(), new JRMapCollectionDataSource(List.of(
                row(MULTILINGUAL, "12.50"), row("Łódź refund", "-3.00"))));
    }

    private static List<JRPrintText> texts(JasperPrint print) {
        List<JRPrintText> texts = new ArrayList<>();
        for (JRPrintElement element : print.getPages().get(0).getElements()) {
            if (element instanceof JRPrintText text) {
                texts.add(text);
            }
        }
        return texts;
    }

    private static List<PDFont> fonts(PDDocument document) throws Exception {
        List<PDFont> fonts = new ArrayList<>();
        PDResources resources = document.getPage(0).getResources();
        for (var name : resources.getFontNames()) {
            fonts.add(resources.getFont(name));
        }
        return fonts;
    }

    private static Map<String, ?> row(String label, String amount) {
        Map<String, Object> row = new HashMap<>();
        row.put("label", label);
        row.put("amount", new BigDecimal(amount));
        return row;
    }
}

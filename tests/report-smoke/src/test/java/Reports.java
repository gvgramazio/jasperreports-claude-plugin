import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRPrintElement;
import net.sf.jasperreports.engine.JRPrintFrame;
import net.sf.jasperreports.engine.JRPrintPage;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.pdf.JRPdfExporter;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

final class Reports {
    private Reports() {
    }

    static JasperReport compileResource(String resource) throws JRException, IOException {
        try (InputStream source = Objects.requireNonNull(
                Reports.class.getResourceAsStream(resource), resource)) {
            return JasperCompileManager.compileReport(source);
        }
    }

    static String readResource(String resource) throws IOException {
        try (InputStream input = Objects.requireNonNull(
                Reports.class.getResourceAsStream(resource), resource)) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    static JasperReport compileSource(String source) throws JRException {
        return JasperCompileManager.compileReport(
                new ByteArrayInputStream(source.getBytes(StandardCharsets.UTF_8)));
    }

    static byte[] pdfBytes(JasperPrint print) throws JRException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        JRPdfExporter exporter = new JRPdfExporter();
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(output));
        exporter.exportReport();
        return output.toByteArray();
    }

    static String pdfText(JasperPrint print, int expectedPages) throws Exception {
        try (PDDocument document = Loader.loadPDF(pdfBytes(print))) {
            assertEquals(expectedPages, document.getNumberOfPages());
            return new PDFTextStripper().getText(document);
        }
    }

    static List<String> printedTexts(JasperPrint print) {
        List<String> texts = new ArrayList<>();
        for (JRPrintPage page : print.getPages()) {
            collectTexts(page.getElements(), texts);
        }
        return texts;
    }

    private static void collectTexts(List<JRPrintElement> elements, List<String> texts) {
        for (JRPrintElement element : elements) {
            if (element instanceof JRPrintText text && text.getFullText() != null) {
                texts.add(text.getFullText());
            } else if (element instanceof JRPrintFrame frame) {
                collectTexts(frame.getElements(), texts);
            }
        }
    }

    static Throwable rootCause(Throwable failure) {
        Throwable cause = failure;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause;
    }
}

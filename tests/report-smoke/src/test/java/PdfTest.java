import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.pdf.JRPdfExporter;
import net.sf.jasperreports.pdf.SimplePdfExporterConfiguration;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

class PdfTest {
    private static final String USER_PASSWORD = "synthetic-user-password";
    private static final String OWNER_PASSWORD = "synthetic-owner-password";

    @Test
    void encryptedPdfRequiresPasswordAndPreservesText() throws Exception {
        String source = """
                <?xml version="1.0" encoding="UTF-8"?>
                <jasperReport name="synthetic-pdf" language="java" pageWidth="200" pageHeight="100"
                    columnWidth="160" leftMargin="20" rightMargin="20" topMargin="20" bottomMargin="20">
                    <detail>
                        <band height="20">
                            <element kind="staticText" x="0" y="0" width="160" height="20">
                                <text><![CDATA[synthetic PDF text]]></text>
                            </element>
                        </band>
                    </detail>
                </jasperReport>
                """;
        JasperPrint print = JasperFillManager.fillReport(
                Reports.compileSource(source), new HashMap<>(), new JREmptyDataSource());
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        JRPdfExporter exporter = new JRPdfExporter();
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(output));
        SimplePdfExporterConfiguration configuration = new SimplePdfExporterConfiguration();
        configuration.setEncrypted(true);
        configuration.set128BitKey(true);
        configuration.setUserPassword(USER_PASSWORD);
        configuration.setOwnerPassword(OWNER_PASSWORD);
        exporter.setConfiguration(configuration);
        exporter.exportReport();

        byte[] pdf = output.toByteArray();
        assertThrows(InvalidPasswordException.class, () -> Loader.loadPDF(pdf));
        try (PDDocument document = Loader.loadPDF(pdf, USER_PASSWORD)) {
            assertTrue(document.isEncrypted());
            assertEquals(1, document.getNumberOfPages());
            assertTrue(new PDFTextStripper().getText(document).contains("synthetic PDF text"));
        }
    }
}

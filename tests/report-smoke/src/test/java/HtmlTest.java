import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import net.sf.jasperreports.engine.DefaultJasperReportsContext;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRRuntimeException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.HtmlExporter;
import net.sf.jasperreports.engine.export.HtmlResourceHandler;
import net.sf.jasperreports.engine.SimpleJasperReportsContext;
import net.sf.jasperreports.export.SimpleHtmlExporterOutput;
import net.sf.jasperreports.export.SimpleHtmlReportConfiguration;
import net.sf.jasperreports.export.SimpleExporterInput;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class HtmlTest {
    private static final String LOGO_PATH = "images/logo.png";
    private static final String SAFE_HREF = "https://safe.example.test/reports/42";
    private static final Pattern IMAGE_SOURCE = Pattern.compile("<img[^>]+src=\"([^\"]+)\"");
    private static final Path PREVIEW_DIRECTORY = Path.of("target", "html-preview");

    private static net.sf.jasperreports.engine.JasperReport report;

    @BeforeAll
    static void compileFixture() throws Exception {
        report = Reports.compileResource("/reports/html-report.jrxml");
    }

    @Test
    void exportsServableImageAndAllowedHyperlink() throws Exception {
        JasperPrint print = fill(LOGO_PATH, SAFE_HREF);
        Path htmlPath = PREVIEW_DIRECTORY.resolve("report.html");
        Files.createDirectories(PREVIEW_DIRECTORY);

        HtmlExporter exporter = configuredExporter();
        SimpleHtmlExporterOutput output = new SimpleHtmlExporterOutput(htmlPath.toFile());
        output.setImageHandler(new DirectoryResourceHandler(PREVIEW_DIRECTORY));
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setExporterOutput(output);
        exporter.exportReport();

        String html = Files.readString(htmlPath);
        assertTrue(html.contains("Open synthetic report"));
        assertTrue(html.contains("href=\"" + SAFE_HREF + "\""));
        Matcher imageSource = IMAGE_SOURCE.matcher(html);
        assertTrue(imageSource.find(), "HTML should contain a separately served image");

        Path resourcePath = PREVIEW_DIRECTORY.resolve(imageSource.group(1)).normalize();
        assertTrue(resourcePath.startsWith(PREVIEW_DIRECTORY.resolve("images")));
        assertTrue(Files.isRegularFile(resourcePath));
        BufferedImage image = ImageIO.read(resourcePath.toFile());
        assertNotNull(image);
    }

    @Test
    void rejectsHyperlinksOutsideTheConfiguredAllowList() throws Exception {
        JasperPrint print = fill(LOGO_PATH, "javascript:alert(1)");
        HtmlExporter exporter = configuredExporter();
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setExporterOutput(new SimpleHtmlExporterOutput(new StringBuilder()));

        JRRuntimeException failure = assertThrows(JRRuntimeException.class, exporter::exportReport);
        assertTrue(failure.getMessage().contains("not allowed"));
    }

    @Test
    void missingReportImageFailsDuringFill() {
        JRException failure = assertThrows(JRException.class,
                () -> fill("images/missing.png", SAFE_HREF));
        assertTrue(Reports.rootCause(failure).getMessage().contains("images/missing.png"));
    }

    private static HtmlExporter configuredExporter() {
        SimpleJasperReportsContext context =
                new SimpleJasperReportsContext(DefaultJasperReportsContext.getInstance());
        context.setProperty(HtmlExporter.PROPERTY_HREF_FILTER_ENABLED, "true");
        context.setProperty(HtmlExporter.PROPERTY_PREFIX_HREF_ALLOW_PATTERN + "safe",
                "https://safe\\.example\\.test/reports/.*");

        HtmlExporter exporter = new HtmlExporter(context);
        SimpleHtmlReportConfiguration configuration = new SimpleHtmlReportConfiguration();
        configuration.setEmbedImage(false);
        exporter.setConfiguration(configuration);
        return exporter;
    }

    private static JasperPrint fill(String imagePath, String href) throws JRException {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("ImagePath", imagePath);
        parameters.put("Target", href);
        return JasperFillManager.fillReport(report, parameters, new JREmptyDataSource(1));
    }

    private static final class DirectoryResourceHandler implements HtmlResourceHandler {
        private final Path directory;

        private DirectoryResourceHandler(Path directory) {
            this.directory = directory;
        }

        @Override
        public String getResourcePath(String id) {
            Path relativePath = safeRelativePath(id);
            return "images/" + relativePath.toString().replace('\\', '/');
        }

        @Override
        public void handleResource(String id, byte[] data) {
            Path imageRoot = directory.resolve("images");
            Path imagePath = imageRoot.resolve(safeRelativePath(id)).normalize();
            if (!imagePath.startsWith(imageRoot)) {
                throw new IllegalArgumentException("HTML image resource path escapes its output directory");
            }
            try {
                Files.createDirectories(imagePath.getParent());
                Files.write(imagePath, data);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        private static Path safeRelativePath(String id) {
            Path relativePath = Path.of(id).normalize();
            if (relativePath.isAbsolute() || relativePath.startsWith("..")) {
                throw new IllegalArgumentException("HTML image resource ID is not a safe relative path");
            }
            return relativePath;
        }
    }
}

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicBoolean;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.pdf.JRPdfExporter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

class SpringIntegrationTest {
    @Test
    void servesPackagedPdfAndMapsUnknownAndRenderingFailures() throws Exception {
        try (PackagedInvoiceJar packaged = PackagedInvoiceJar.create();
                ConfigurableApplicationContext context = new SpringApplicationBuilder(TestApplication.class)
                        .resourceLoader(new DefaultResourceLoader(packaged.classLoader()))
                        .web(WebApplicationType.SERVLET)
                        .properties("server.port=0", "spring.main.banner-mode=off")
                        .run()) {
            int port = ((WebServerApplicationContext) context).getWebServer().getPort();
            URI baseUri = URI.create("http://127.0.0.1:" + port);
            HttpClient client = HttpClient.newHttpClient();
            TestInvoiceService service = context.getBean(TestInvoiceService.class);
            assertEquals("jar", service.templateResourceProtocol);

            HttpResponse<byte[]> response = client.send(
                    HttpRequest.newBuilder(baseUri.resolve("/api/reports/invoice")).GET().build(),
                    HttpResponse.BodyHandlers.ofByteArray());
            assertEquals(200, response.statusCode());
            assertTrue(response.headers().firstValue(HttpHeaders.CONTENT_TYPE)
                    .orElseThrow().startsWith(MediaType.APPLICATION_PDF_VALUE));
            assertEquals(ContentDisposition.attachment().filename("invoice.pdf").build().toString(),
                    response.headers().firstValue(HttpHeaders.CONTENT_DISPOSITION).orElseThrow());
            assertTrue(new String(response.body(), StandardCharsets.ISO_8859_1).startsWith("%PDF-"));

            HttpResponse<String> unknown = client.send(
                    HttpRequest.newBuilder(baseUri.resolve("/api/reports/not-registered")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(404, unknown.statusCode());

            service.failNextRender.set(true);
            HttpResponse<String> failure = client.send(
                    HttpRequest.newBuilder(baseUri.resolve("/api/reports/invoice")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(500, failure.statusCode());
            assertTrue(failure.headers().firstValue(HttpHeaders.CONTENT_TYPE)
                    .orElseThrow().startsWith(MediaType.APPLICATION_JSON_VALUE));
            assertTrue(failure.body().contains("Report generation failed"));
            assertFalse(failure.body().contains("Synthetic report generation failure"));
        }
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    static class TestApplication {
        @Bean
        TestInvoiceService reportService(ResourceLoader resourceLoader) throws IOException, JRException {
            return new TestInvoiceService(resourceLoader);
        }

        @Bean
        ReportController reportController(TestInvoiceService reportService) {
            return new ReportController(reportService);
        }

        @Bean
        ReportErrorHandler reportErrorHandler() {
            return new ReportErrorHandler();
        }
    }

    @RestController
    static class ReportController {
        private final TestInvoiceService reportService;

        ReportController(TestInvoiceService reportService) {
            this.reportService = reportService;
        }

        @GetMapping(value = "/api/reports/{reportId}", produces = MediaType.APPLICATION_PDF_VALUE)
        ResponseEntity<byte[]> pdf(@PathVariable("reportId") String reportId) throws JRException {
            if (!"invoice".equals(reportId)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            ContentDisposition.attachment().filename("invoice.pdf").build().toString())
                    .body(reportService.renderInvoice());
        }
    }

    @RestControllerAdvice
    static class ReportErrorHandler {
        @ExceptionHandler(JRException.class)
        ResponseEntity<Map<String, String>> reportFailure(JRException failure) {
            return ResponseEntity.internalServerError()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "Report generation failed"));
        }
    }

    static class TestInvoiceService {
        private final JasperReport template;
        private final String templateResourceProtocol;
        private final AtomicBoolean failNextRender = new AtomicBoolean();

        TestInvoiceService(ResourceLoader resourceLoader) throws IOException, JRException {
            Resource resource = resourceLoader.getResource(
                    "classpath:" + PackagedInvoiceJar.TEMPLATE_RESOURCE);
            templateResourceProtocol = resource.getURL().getProtocol();
            try (InputStream input = resource.getInputStream()) {
                template = JasperCompileManager.compileReport(input);
            }
        }

        byte[] renderInvoice() throws JRException {
            if (failNextRender.getAndSet(false)) {
                throw new JRException("Synthetic report generation failure");
            }

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("Title", "Synthetic invoice");
            parameters.put(JRParameter.REPORT_LOCALE, Locale.US);
            parameters.put(JRParameter.REPORT_TIME_ZONE, TimeZone.getTimeZone("UTC"));
            Map<String, ?> row = Map.of(
                    "label", "Packaged item",
                    "amount", new BigDecimal("1.25"),
                    "invoiceDate", Date.valueOf("2025-01-15"));
            JasperPrint print = JasperFillManager.fillReport(template, parameters,
                    new JRMapCollectionDataSource(List.of(row)));

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            JRPdfExporter exporter = new JRPdfExporter();
            exporter.setExporterInput(new SimpleExporterInput(print));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(output));
            exporter.exportReport();
            return output.toByteArray();
        }
    }
}

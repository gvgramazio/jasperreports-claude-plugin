import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import com.lowagie.text.ExceptionConverter;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.pdf.JRPdfExporter;
import org.junit.jupiter.api.Test;

class JavaIntegrationTest {
    private static final String TEMPLATE_CACHE_KEY = "invoice:fixture-v1";
    private static final int WORKERS = 4;

    @Test
    void loadsTemplateFromPackagedJarAndCachesItForIndependentConcurrentFills() throws Exception {
        try (PackagedInvoiceJar packaged = PackagedInvoiceJar.create()) {
            ExecutorService executor = Executors.newFixedThreadPool(WORKERS);
            try {
                Map<String, JasperReport> cache = new ConcurrentHashMap<>();
                AtomicInteger compileCount = new AtomicInteger();
                CountDownLatch ready = new CountDownLatch(WORKERS);
                CountDownLatch start = new CountDownLatch(1);
                List<Future<JasperReport>> loads = new ArrayList<>();

                for (int index = 0; index < WORKERS; index++) {
                    loads.add(executor.submit(() -> {
                        ready.countDown();
                        assertTrue(start.await(5, TimeUnit.SECONDS));
                        return cache.computeIfAbsent(TEMPLATE_CACHE_KEY, key -> {
                            compileCount.incrementAndGet();
                            try {
                                return compilePackagedTemplate(packaged.classLoader());
                            } catch (Exception e) {
                                throw new CompletionException(e);
                            }
                        });
                    }));
                }

                assertTrue(ready.await(5, TimeUnit.SECONDS));
                start.countDown();
                JasperReport cached = loads.get(0).get();
                for (Future<JasperReport> load : loads) {
                    assertSame(cached, load.get());
                }
                assertEquals(1, compileCount.get());

                List<Future<List<String>>> fills = new ArrayList<>();
                for (int index = 0; index < WORKERS; index++) {
                    int id = index;
                    fills.add(executor.submit(() -> Reports.printedTexts(fill(cached, id))));
                }
                for (int index = 0; index < WORKERS; index++) {
                    List<String> texts = fills.get(index).get();
                    String amount = "0.0" + (index + 1);
                    assertTrue(texts.contains("Invoice-" + index), texts.toString());
                    assertTrue(texts.contains("Item-" + index), texts.toString());
                    assertTrue(texts.contains("Total: " + amount), texts.toString());
                }
            } finally {
                executor.shutdownNow();
                assertTrue(executor.awaitTermination(
                        Duration.ofSeconds(5).toMillis(), TimeUnit.MILLISECONDS));
            }
        }
    }

    @Test
    void exportFailurePropagatesAndCallerClosesOutputStream() throws Exception {
        JasperReport report = Reports.compileResource("/" + PackagedInvoiceJar.TEMPLATE_RESOURCE);
        JasperPrint print = fill(report, 1);
        FailingOutputStream output = new FailingOutputStream();
        JRPdfExporter exporter = new JRPdfExporter();
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(output));

        ExceptionConverter failure;
        try (output) {
            failure = assertThrows(ExceptionConverter.class, exporter::exportReport);
        }

        assertTrue(failure.getMessage().contains("Synthetic output failure"));
        assertTrue(output.closed);
    }

    private static JasperReport compilePackagedTemplate(ClassLoader loader) throws Exception {
        URL resource = loader.getResource(PackagedInvoiceJar.TEMPLATE_RESOURCE);
        assertNotNull(resource, PackagedInvoiceJar.TEMPLATE_RESOURCE);
        assertEquals("jar", resource.getProtocol());
        try (InputStream input = loader.getResourceAsStream(PackagedInvoiceJar.TEMPLATE_RESOURCE)) {
            assertNotNull(input, PackagedInvoiceJar.TEMPLATE_RESOURCE);
            return Reports.compileSource(new String(input.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static JasperPrint fill(JasperReport report, int id) throws JRException {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("Title", "Invoice-" + id);
        parameters.put(JRParameter.REPORT_LOCALE, Locale.US);
        parameters.put(JRParameter.REPORT_TIME_ZONE, TimeZone.getTimeZone("UTC"));
        Map<String, ?> row = Map.of(
                "label", "Item-" + id,
                "amount", new BigDecimal("0.0" + (id + 1)),
                "invoiceDate", Date.valueOf("2025-01-15"));
        return JasperFillManager.fillReport(report, parameters, new JRMapCollectionDataSource(List.of(row)));
    }

    private static final class FailingOutputStream extends OutputStream {
        private boolean closed;

        @Override
        public void write(int value) throws IOException {
            throw new IOException("Synthetic output failure");
        }

        @Override
        public void close() {
            closed = true;
        }
    }
}

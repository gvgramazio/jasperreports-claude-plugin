import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import com.lowagie.text.ExceptionConverter;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.fill.JRSwapFileVirtualizer;
import net.sf.jasperreports.engine.util.JRSwapFile;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.pdf.JRPdfExporter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PerformanceTest {
    private static final Pattern BENCHMARK_LINE = Pattern.compile(
            "BENCH mode=(baseline|virtualized) rows=(\\d+) pages=(\\d+) fill_ms=(\\d+) export_ms=(\\d+) peak_heap_delta_kib=(\\d+) pdf_bytes=(\\d+) text_sha256=([0-9a-f]{64})");
    private static final int BENCHMARK_HEAP_MIB = 512;

    @Test
    void measuresFixedDatasetWithAndWithoutVirtualization() throws Exception {
        BenchmarkResult baseline = runBenchmark("baseline");
        BenchmarkResult virtualized = runBenchmark("virtualized");

        assertEquals(3_000, baseline.rows);
        assertEquals(baseline.rows, virtualized.rows);
        assertTrue(baseline.pages > 1);
        assertEquals(baseline.pages, virtualized.pages);
        assertTrue(baseline.fillMillis > 0);
        assertTrue(virtualized.fillMillis > 0);
        assertTrue(baseline.exportMillis > 0);
        assertTrue(virtualized.exportMillis > 0);
        assertTrue(baseline.pdfBytes > 0);
        assertEquals(baseline.pdfBytes, virtualized.pdfBytes);
        assertEquals(baseline.textSha256, virtualized.textSha256);

        System.out.printf(
                "PERFORMANCE baseline heap=%d KiB fill=%d ms export=%d ms; virtualized heap=%d KiB fill=%d ms export=%d ms; pages=%d%n",
                baseline.peakHeapDeltaKiB, baseline.fillMillis, baseline.exportMillis,
                virtualized.peakHeapDeltaKiB, virtualized.fillMillis, virtualized.exportMillis,
                baseline.pages);
    }

    @Test
    void cleansVirtualizerFilesAfterSuccessfulAndFailedExports(@TempDir Path tempDirectory)
            throws Exception {
        JasperReport report;
        try (var input = PerformanceTest.class.getResourceAsStream("/reports/paged-notes.jrxml")) {
            report = JasperCompileManager.compileReport(input);
        }
        List<Map<String, ?>> rows = smallRows();

        assertVirtualizerCleanup(report, rows, tempDirectory.resolve("success"), false);
        assertVirtualizerCleanup(report, rows, tempDirectory.resolve("failure"), true);
    }

    private static BenchmarkResult runBenchmark(String mode) throws Exception {
        String classPath = System.getProperty(
                "surefire.test.class.path", System.getProperty("java.class.path"));
        Path output = Files.createTempFile("jasper-performance-result-", ".log");
        Path java = Path.of(System.getProperty("java.home"), "bin", "java");
        ProcessBuilder builder = new ProcessBuilder(
                java.toString(),
                "-Xms128m",
                "-Xmx" + BENCHMARK_HEAP_MIB + "m",
                "-Djava.awt.headless=true",
                "-Duser.timezone=UTC",
                "-cp",
                classPath,
                PerformanceBenchmark.class.getName(),
                mode);
        builder.redirectErrorStream(true);
        builder.redirectOutput(output.toFile());
        builder.environment().remove("JAVA_TOOL_OPTIONS");
        builder.environment().remove("JDK_JAVA_OPTIONS");

        try {
            Process process = builder.start();
            if (!process.waitFor(Duration.ofMinutes(2).toSeconds(), TimeUnit.SECONDS)) {
                process.destroyForcibly();
                fail("Performance benchmark timed out in " + mode + " mode");
            }
            String log = Files.readString(output);
            assertEquals(0, process.exitValue(), log);
            Matcher matcher = BENCHMARK_LINE.matcher(log);
            assertTrue(matcher.find(), log);
            return new BenchmarkResult(
                    matcher.group(1),
                    Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3)),
                    Long.parseLong(matcher.group(4)),
                    Long.parseLong(matcher.group(5)),
                    Long.parseLong(matcher.group(6)),
                    Long.parseLong(matcher.group(7)),
                    matcher.group(8));
        } finally {
            Files.deleteIfExists(output);
        }
    }

    private static void assertVirtualizerCleanup(
            JasperReport report, List<Map<String, ?>> rows, Path directory, boolean failExport)
            throws Exception {
        Files.createDirectory(directory);
        JRSwapFileVirtualizer virtualizer = new JRSwapFileVirtualizer(
                1, new JRSwapFile(directory.toString(), 4096, 100));
        try {
            Map<String, Object> parameters = new HashMap<>();
            parameters.put(JRParameter.REPORT_VIRTUALIZER, virtualizer);
            JasperPrint print = JasperFillManager.fillReport(
                    report, parameters, new JRMapCollectionDataSource(rows));
            try (Stream<Path> files = Files.list(directory)) {
                assertTrue(files.findAny().isPresent(), "Virtualizer should spill report pages");
            }

            if (failExport) {
                JRPdfExporter exporter = new JRPdfExporter();
                exporter.setExporterInput(new SimpleExporterInput(print));
                exporter.setExporterOutput(
                        new SimpleOutputStreamExporterOutput(new FailingOutputStream()));
                assertThrows(ExceptionConverter.class, exporter::exportReport);
            } else {
                assertTrue(Reports.pdfBytes(print).length > 0);
            }
        } finally {
            virtualizer.cleanup();
        }

        try (Stream<Path> files = Files.list(directory)) {
            assertFalse(files.findAny().isPresent(), "Virtualizer files should be removed");
        }
    }

    private static List<Map<String, ?>> smallRows() {
        List<Map<String, ?>> rows = new ArrayList<>();
        for (int id = 0; id < 30; id++) {
            rows.add(Map.of("id", id, "note", "Cleanup row " + id + " " + "test ".repeat(30)));
        }
        return rows;
    }

    private record BenchmarkResult(
            String mode,
            int rows,
            int pages,
            long fillMillis,
            long exportMillis,
            long peakHeapDeltaKiB,
            long pdfBytes,
            String textSha256) {
    }

    private static final class FailingOutputStream extends OutputStream {
        @Override
        public void write(int value) throws IOException {
            throw new IOException("Synthetic PDF output failure");
        }
    }
}

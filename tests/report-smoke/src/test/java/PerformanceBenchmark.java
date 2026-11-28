import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.fill.JRSwapFileVirtualizer;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.pdf.JRPdfExporter;
import net.sf.jasperreports.engine.util.JRSwapFile;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public final class PerformanceBenchmark {
    private static final int ROW_COUNT = 3_000;
    private static final String NOTE = "Synthetic performance row ".repeat(24);

    private PerformanceBenchmark() {
    }

    public static void main(String[] args) throws Exception {
        boolean virtualized = args.length == 1 && "virtualized".equals(args[0]);
        if (!virtualized && (args.length != 1 || !"baseline".equals(args[0]))) {
            throw new IllegalArgumentException("Expected baseline or virtualized mode");
        }

        JasperReport report = Reports.compileResource("/reports/paged-notes.jrxml");
        List<Map<String, ?>> rows = rows(ROW_COUNT);
        Path output = Files.createTempFile("jasper-performance-", ".pdf");
        Path virtualizerDirectory = virtualized
                ? Files.createTempDirectory("jasper-performance-virtualizer-") : null;
        JRSwapFileVirtualizer virtualizer = virtualized
                ? new JRSwapFileVirtualizer(1, new JRSwapFile(virtualizerDirectory.toString(), 4096, 100))
                : null;

        long baselineHeapBytes = usedHeapBytes();
        AtomicLong peakHeapBytes = new AtomicLong(baselineHeapBytes);
        AtomicBoolean sampleHeap = new AtomicBoolean(true);
        Thread sampler = new Thread(() -> sampleHeap(sampleHeap, peakHeapBytes), "heap-sampler");
        sampler.setDaemon(true);
        sampler.start();

        try {
            Map<String, Object> parameters = new HashMap<>();
            if (virtualizer != null) {
                parameters.put(JRParameter.REPORT_VIRTUALIZER, virtualizer);
            }

            long fillStarted = System.nanoTime();
            JasperPrint print = JasperFillManager.fillReport(report, parameters,
                    new JRMapCollectionDataSource(rows));
            long fillMillis = elapsedMillis(fillStarted);
            int pageCount = print.getPages().size();

            long exportStarted = System.nanoTime();
            JRPdfExporter exporter = new JRPdfExporter();
            exporter.setExporterInput(new SimpleExporterInput(print));
            try (OutputStream stream = Files.newOutputStream(output)) {
                exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(stream));
                exporter.exportReport();
            }
            long exportMillis = elapsedMillis(exportStarted);
            long pdfBytes = Files.size(output);

            sampleHeap.set(false);
            sampler.join();
            long heapDeltaKiB = Math.max(0, peakHeapBytes.get() - baselineHeapBytes) / 1024;
            String textHash;
            try (PDDocument document = Loader.loadPDF(output.toFile())) {
                if (document.getNumberOfPages() != pageCount) {
                    throw new IllegalStateException("Exported PDF page count differs from the filled report");
                }
                byte[] text = new PDFTextStripper().getText(document).getBytes(StandardCharsets.UTF_8);
                textHash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text));
            }
            System.out.printf(Locale.ROOT,
                    "BENCH mode=%s rows=%d pages=%d fill_ms=%d export_ms=%d peak_heap_delta_kib=%d pdf_bytes=%d text_sha256=%s%n",
                    virtualized ? "virtualized" : "baseline", ROW_COUNT, pageCount,
                    fillMillis, exportMillis, heapDeltaKiB, pdfBytes, textHash);
        } finally {
            sampleHeap.set(false);
            sampler.join();
            if (virtualizer != null) {
                virtualizer.cleanup();
            }
            Files.deleteIfExists(output);
            if (virtualizerDirectory != null) {
                try (var files = Files.list(virtualizerDirectory)) {
                    if (files.findAny().isPresent()) {
                        throw new IllegalStateException("Virtualizer left files after cleanup");
                    }
                }
                Files.delete(virtualizerDirectory);
            }
        }
    }

    private static List<Map<String, ?>> rows(int count) {
        List<Map<String, ?>> rows = new ArrayList<>(count);
        for (int id = 0; id < count; id++) {
            rows.add(Map.of("id", id, "note", "Row " + id + ": " + NOTE));
        }
        return rows;
    }

    private static void sampleHeap(AtomicBoolean sample, AtomicLong peak) {
        while (sample.get()) {
            peak.accumulateAndGet(usedHeapBytes(), Math::max);
            try {
                Thread.sleep(2);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        peak.accumulateAndGet(usedHeapBytes(), Math::max);
    }

    private static long usedHeapBytes() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }

    private static long elapsedMillis(long started) {
        return (System.nanoTime() - started) / 1_000_000;
    }
}

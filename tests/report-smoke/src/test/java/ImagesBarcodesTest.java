import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRPrintElement;
import net.sf.jasperreports.engine.JRPrintImage;
import net.sf.jasperreports.engine.JRRuntimeException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.junit.jupiter.api.Test;

class ImagesBarcodesTest {
    private static final String URL = "https://example.test/track/ABC123";

    @Test
    void packagedLogoLoadsAndBarcodesDecodeToTheirValues() throws Exception {
        JasperPrint print = fill(source(), new HashMap<>(), label("SKU-00042", URL));
        List<JRPrintImage> images = images(print);

        assertEquals(3, images.size());
        assertNotNull(images.get(0).getRenderer());
        assertEquals(List.of("SKU SKU-00042"), Reports.printedTexts(print));
        BufferedImage page = render(print, 2f);
        assertEquals("SKU-00042", decode(page, images.get(1), 2f));
        assertEquals(URL, decode(page, images.get(2), 2f));

        int bitmaps = 0;
        int forms = 0;
        try (PDDocument pdf = Loader.loadPDF(Reports.pdfBytes(print))) {
            PDResources resources = pdf.getPage(0).getResources();
            for (COSName name : resources.getXObjectNames()) {
                if (resources.getXObject(name) instanceof PDImageXObject image) {
                    bitmaps++;
                    assertEquals(60, image.getWidth());
                } else if (resources.getXObject(name) instanceof PDFormXObject) {
                    forms++;
                }
            }
        }
        assertEquals(1, bitmaps);
        assertEquals(2, forms);
    }

    @Test
    void missingImageFailsTheFillUnlessOnErrorTypeIsSet() throws Exception {
        Map<String, Object> missing = new HashMap<>();
        missing.put("Logo", "images/missing.png");

        JRException failure = assertThrows(JRException.class, () -> fill(source(), missing, label("SKU-1", URL)));
        assertEquals("Byte data not found at: images/missing.png.", Reports.rootCause(failure).getMessage());
        assertNull(images(fill(onError("Blank"), missing, label("SKU-1", URL))).get(0).getRenderer());
        assertNotNull(images(fill(onError("Icon"), missing, label("SKU-1", URL))).get(0).getRenderer());
    }

    @Test
    void nullImageAndNullCodesPrintNothingWithoutFailing() throws Exception {
        Map<String, Object> noLogo = new HashMap<>();
        noLogo.put("Logo", null);

        List<JRPrintImage> images = images(fill(source(), noLogo, label(null, null)));
        assertEquals(1, images.size());
        assertNull(images.get(0).getRenderer());
    }

    @Test
    void ean13AddsTheCheckDigitAndRejectsBadInputWithAnUncheckedFillError() throws Exception {
        String ean = source().replace("barcode4j:Code128", "barcode4j:EAN13");

        JasperPrint print = fill(ean, new HashMap<>(), label("400638133393", URL));
        assertEquals("4006381333931", decode(render(print, 2f), images(print).get(1), 2f));
        assertEquals("Checksum is bad (2). Expected: 1",
                Reports.rootCause(assertThrows(JRRuntimeException.class, () -> fill(ean, new HashMap<>(), label("4006381333932", URL)))).getMessage());
        assertEquals("Invalid characters found. Valid are 0-9 only. Message: ABC",
                Reports.rootCause(assertThrows(JRRuntimeException.class, () -> fill(ean, new HashMap<>(), label("ABC", URL)))).getMessage());
    }

    @Test
    void narrowElementShrinksTheBarcodeUntilItNeedsAHigherResolution() throws Exception {
        String sku = "SKU-0000000000042";
        JasperPrint wide = fill(source(), new HashMap<>(), label(sku, URL));
        JasperPrint narrow = fill(source().replace("width=\"240\" height=\"50\"", "width=\"60\" height=\"50\""), new HashMap<>(), label(sku, URL));
        JRPrintImage narrowBarcode = images(narrow).get(1);

        assertEquals(60, narrowBarcode.getWidth());
        assertEquals(sku, decode(render(wide, 4f), images(wide).get(1), 4f));
        assertThrows(NotFoundException.class, () -> decode(render(narrow, 4f), narrowBarcode, 4f));
        assertEquals(sku, decode(render(narrow, 8f), narrowBarcode, 8f));
    }

    @Test
    void missingBarcodeModuleFailsToCompile() throws Exception {
        String failure = Reports.failureWithoutModule("jasperreports-barcode4j-", "net.sf.jasperreports.engine.JasperCompileManager",
                "compileReport", source().getBytes(StandardCharsets.UTF_8));
        assertTrue(failure.startsWith("Could not resolve type id 'barcode4j:Code128' as a subtype of"), failure);
    }

    private static String source() throws Exception {
        return Reports.readResource("/reports/shipping-label.jrxml");
    }

    private static String onError(String type) throws Exception {
        return source().replace("width=\"120\" height=\"40\">", "width=\"120\" height=\"40\" onErrorType=\"" + type + "\">");
    }

    private static JasperPrint fill(String source, Map<String, Object> parameters, Map<String, ?> label) throws Exception {
        JasperReport report = Reports.compileSource(source);
        return JasperFillManager.fillReport(report, parameters, new JRMapCollectionDataSource(List.of(label)));
    }

    private static List<JRPrintImage> images(JasperPrint print) {
        List<JRPrintImage> images = new ArrayList<>();
        for (JRPrintElement element : print.getPages().get(0).getElements()) {
            if (element instanceof JRPrintImage image) {
                images.add(image);
            }
        }
        return images;
    }

    private static BufferedImage render(JasperPrint print, float zoom) throws JRException {
        return (BufferedImage) JasperPrintManager.printPageToImage(print, 0, zoom);
    }

    private static String decode(BufferedImage page, JRPrintElement element, float zoom) throws NotFoundException {
        int width = Math.round(element.getWidth() * zoom);
        int height = Math.round(element.getHeight() * zoom);
        int quietZone = 40;
        BufferedImage crop = new BufferedImage(width + 2 * quietZone, height + 2 * quietZone, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = crop.createGraphics();
        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, crop.getWidth(), crop.getHeight());
        graphics.drawImage(page.getSubimage(Math.round(element.getX() * zoom), Math.round(element.getY() * zoom), width, height), quietZone, quietZone, null);
        graphics.dispose();
        int[] pixels = crop.getRGB(0, 0, crop.getWidth(), crop.getHeight(), null, 0, crop.getWidth());
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new RGBLuminanceSource(crop.getWidth(), crop.getHeight(), pixels)));
        return new MultiFormatReader().decode(bitmap, Map.of(DecodeHintType.TRY_HARDER, true)).getText();
    }

    private static Map<String, ?> label(String sku, String trackingUrl) {
        Map<String, Object> label = new HashMap<>();
        label.put("sku", sku);
        label.put("trackingUrl", trackingUrl);
        return label;
    }
}

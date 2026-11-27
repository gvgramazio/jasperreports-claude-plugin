import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.TimeZone;

import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JRPrintElement;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.type.HorizontalTextAlignEnum;
import net.sf.jasperreports.engine.type.RunDirectionEnum;
import org.junit.jupiter.api.Test;

class LocalizationTest {
    private static final Locale ARABIC = Locale.forLanguageTag("ar");

    @Test
    void twoLocalesAndTimeZonesTranslateLabelsAndFormatValues() throws Exception {
        JasperReport report = report();

        assertEquals(List.of("Account statement", "Balance", "Hello Ana", "15 Jan 2026 18:30", "1,234.50"),
                Reports.printedTexts(fill(report, Locale.US, "America/New_York")));
        assertEquals(List.of("Kontoauszug", "Saldo", "Hallo Ana", "16 Jan. 2026 00:30", "1.234,50"),
                Reports.printedTexts(fill(report, Locale.GERMANY, "Europe/Berlin")));
    }

    @Test
    void bundlesFallBackFromRegionToLanguageAndFromMissingKeysToTheBase() throws Exception {
        JasperReport report = report();

        assertEquals(List.of("Kontoauszug", "Saldo", "Hallo Ana", "16 Jan. 2026 00:30", "1’234.50"),
                Reports.printedTexts(fill(report, Locale.forLanguageTag("de-CH"), "Europe/Zurich")));
        assertEquals("Balance", Reports.printedTexts(fill(report, ARABIC, "Africa/Cairo")).get(1));
    }

    @Test
    void unsupportedLocaleTakesJvmDefaultLabelsUnlessTheBundleSkipsFallback() throws Exception {
        JasperReport report = report();
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.GERMANY);
            assertEquals(List.of("Kontoauszug", "Saldo", "Hallo Ana", "16 janv. 2026 00:", "1\u202F234,50"),
                    Reports.printedTexts(fill(report, Locale.FRANCE, "Europe/Paris")));
            Map<String, Object> parameters = new HashMap<>();
            parameters.put(JRParameter.REPORT_LOCALE, Locale.FRANCE);
            parameters.put(JRParameter.REPORT_RESOURCE_BUNDLE, ResourceBundle.getBundle("i18n/statement", Locale.FRANCE,
                    ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES)));
            assertEquals("Account statement", Reports.printedTexts(fill(report, parameters)).get(0));
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    void missingLocaleAndTimeZoneParametersUseJvmDefaults() throws Exception {
        Locale previousLocale = Locale.getDefault();
        TimeZone previousZone = TimeZone.getDefault();
        try {
            Locale.setDefault(Locale.GERMANY);
            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"));
            assertEquals(List.of("Kontoauszug", "Saldo", "Hallo Ana", "16 Jan. 2026 08:30", "1.234,50"),
                    Reports.printedTexts(fill(report(), null, null)));
        } finally {
            Locale.setDefault(previousLocale);
            TimeZone.setDefault(previousZone);
        }
    }

    @Test
    void missingKeyPrintsNullUnlessTheReportChoosesAnotherPolicy() throws Exception {
        assertEquals("null", missingKeyText(null));
        assertEquals("", missingKeyText("Empty"));
        assertEquals("missing", missingKeyText("Key"));
        Throwable cause = Reports.rootCause(assertThrows(Exception.class, () -> missingKeyText("Error")));
        assertTrue(cause instanceof MissingResourceException, cause.toString());
    }

    @Test
    void arabicTextRunsRightToLeftAndAlignsThroughALocaleStyle() throws Exception {
        List<JRPrintText> arabic = texts(fill(report(), ARABIC, "Africa/Cairo"));

        assertEquals("كشف الحساب", arabic.get(0).getFullText());
        assertEquals(RunDirectionEnum.RTL, arabic.get(0).getRunDirection());
        assertEquals(HorizontalTextAlignEnum.RIGHT, arabic.get(0).getHorizontalTextAlign());
        assertEquals("مرحبا Ana", arabic.get(2).getFullText());
        assertEquals(RunDirectionEnum.RTL, arabic.get(2).getRunDirection());
        assertEquals("١٬٢٣٤٫٥٠", arabic.get(4).getFullText());
        assertTrue(Reports.pdfText(fill(report(), ARABIC, "Africa/Cairo"), 1).contains("كشف الحساب"));

        JRPrintText english = texts(fill(report(), Locale.US, "UTC")).get(0);
        assertEquals(RunDirectionEnum.LTR, english.getRunDirection());
        assertEquals(HorizontalTextAlignEnum.LEFT, english.getHorizontalTextAlign());
    }

    @Test
    void longerLocalizedValueIsTruncatedByAFixedSizeField() throws Exception {
        assertEquals("16 janv. 2026 00:", Reports.printedTexts(fill(report(), Locale.FRANCE, "Europe/Paris")).get(3));
    }

    private static JasperReport report() throws Exception {
        return Reports.compileResource("/reports/localized-statement.jrxml");
    }

    private static String missingKeyText(String policy) throws Exception {
        String source = Reports.readResource("/reports/localized-statement.jrxml").replace("$R{balance}", "$R{missing}");
        if (policy != null) {
            source = source.replace("resourceBundle=", "whenResourceMissingType=\"" + policy + "\" resourceBundle=");
        }
        return Reports.printedTexts(fill(Reports.compileSource(source), Locale.US, "UTC")).get(1);
    }

    private static JasperPrint fill(JasperReport report, Locale locale, String timeZone) throws Exception {
        Map<String, Object> parameters = new HashMap<>();
        if (locale != null) {
            parameters.put(JRParameter.REPORT_LOCALE, locale);
        }
        if (timeZone != null) {
            parameters.put(JRParameter.REPORT_TIME_ZONE, TimeZone.getTimeZone(timeZone));
        }
        return fill(report, parameters);
    }

    private static JasperPrint fill(JasperReport report, Map<String, Object> parameters) throws Exception {
        Map<String, Object> row = new HashMap<>();
        row.put("name", "Ana");
        row.put("postedAt", Date.from(Instant.parse("2026-01-15T23:30:00Z")));
        row.put("amount", new BigDecimal("1234.5"));
        return JasperFillManager.fillReport(report, parameters, new JRMapCollectionDataSource(List.of(row)));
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
}

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRPrintElement;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import org.junit.jupiter.api.Test;

class LayoutPaginationTest {
    private static final String RESOURCE = "/reports/paged-notes.jrxml";
    private static final String LONG = "Synthetic note text that wraps. ".repeat(12).trim();

    @Test
    void exactPageBoundaryRepeatsHeadersAndCountsPages() throws Exception {
        JasperReport report = Reports.compileResource(RESOURCE);
        assertEquals(1, fill(report, rows(6)).getPages().size());
        JasperPrint seven = fill(report, rows(7));
        assertEquals(2, seven.getPages().size());
        assertEquals(List.of("Notes", "Notes"), texts(seven, null, "Notes"));
        assertEquals(List.of(" of 2", " of 2"), texts(seven, null, " of "));
        assertEquals(3, fill(report, rows(13)).getPages().size());
    }

    @Test
    void stretchedTextPushesFloatingElementsDown() throws Exception {
        JasperPrint print = fill(Reports.compileResource(RESOURCE), List.of(row(1, LONG)));
        JRPrintText note = element(print, 0, "note", 0);
        assertEquals(LONG, note.getFullText());
        assertTrue(note.getHeight() > 20);
        assertEquals(note.getY() + note.getHeight(), element(print, 0, "marker", 0).getY());
    }

    @Test
    void fixedHeightTextIsTruncatedWithoutError() throws Exception {
        JasperPrint print = fill(variant(" textAdjust=\"StretchHeight\"", ""), List.of(row(1, LONG)));
        JRPrintText note = element(print, 0, "note", 0);
        assertEquals(20, note.getHeight());
        assertTrue(note.getFullText().length() < LONG.length());
        assertTrue(LONG.startsWith(note.getFullText()));
    }

    @Test
    void fixedPositionElementsOverlapStretchedText() throws Exception {
        JasperPrint print = fill(variant(" positionType=\"Float\"", ""), List.of(row(1, LONG)));
        JRPrintText note = element(print, 0, "note", 0);
        assertTrue(element(print, 0, "marker", 0).getY() < note.getY() + note.getHeight());
    }

    @Test
    void splitTypeControlsWhetherALongRowSplitsAcrossPages() throws Exception {
        String longer = LONG + " " + LONG;
        List<Map<String, ?>> input = new ArrayList<>(rows(4));
        input.add(row(5, longer));

        JasperPrint stretch = fill(Reports.compileResource(RESOURCE), input);
        assertEquals(2, stretch.getPages().size());
        assertEquals(longer, element(stretch, 0, "note", 4).getFullText()
                + element(stretch, 1, "note", 0).getFullText());

        JasperPrint prevent = fill(variant("splitType=\"Stretch\"", "splitType=\"Prevent\""), input);
        assertEquals(2, prevent.getPages().size());
        assertEquals(4, texts(prevent, 0, "End ").size());
        assertEquals(longer, element(prevent, 1, "note", 0).getFullText());
    }

    @Test
    void whenNoDataTypeDecidesWhetherEmptyInputHasPages() throws Exception {
        assertEquals(0, fill(Reports.compileResource(RESOURCE), List.of()).getPages().size());
        JasperPrint blank = fill(variant("\"NoPages\"", "\"BlankPage\""), List.of());
        assertEquals(1, blank.getPages().size());
        assertTrue(blank.getPages().get(0).getElements().isEmpty());
        JasperPrint allSections = fill(variant("\"NoPages\"", "\"AllSectionsNoDetail\""), List.of());
        assertEquals(List.of("Notes"), texts(allSections, 0, "Notes"));
        assertEquals(List.of(), texts(allSections, 0, "End "));
    }

    @Test
    void printOrderDecidesHowRowsFillColumns() throws Exception {
        String twoColumns = Reports.readResource(RESOURCE)
                .replace("columnWidth=\"260\"", "columnCount=\"2\" columnWidth=\"130\"")
                .replace("width=\"260\"", "width=\"130\"")
                .replace("x=\"130\" y=\"0\" width=\"130\"", "x=\"0\" y=\"0\" width=\"130\"");

        JasperPrint vertical = fill(Reports.compileSource(twoColumns), rows(7));
        assertEquals(1, vertical.getPages().size());
        assertEquals(20, element(vertical, 0, "marker", 5).getX());
        assertEquals(150, element(vertical, 0, "marker", 6).getX());

        JasperPrint horizontal = fill(Reports.compileSource(twoColumns
                .replace("whenNoDataType=", "printOrder=\"Horizontal\" whenNoDataType=")), rows(7));
        assertEquals(1, horizontal.getPages().size());
        assertEquals(150, element(horizontal, 0, "marker", 1).getX());
        assertEquals(20, element(horizontal, 0, "marker", 2).getX());
    }

    private static JasperReport variant(String from, String to) throws Exception {
        String source = Reports.readResource(RESOURCE);
        assertTrue(source.contains(from), from);
        return Reports.compileSource(source.replace(from, to));
    }

    private static JRPrintText element(JasperPrint print, int page, String key, int index) {
        List<JRPrintText> matches = new ArrayList<>();
        for (JRPrintElement e : print.getPages().get(page).getElements()) {
            if (e instanceof JRPrintText text && key.equals(text.getKey())) {
                matches.add(text);
            }
        }
        return matches.get(index);
    }

    private static List<String> texts(JasperPrint print, Integer page, String prefix) {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < print.getPages().size(); i++) {
            if (page == null || page == i) {
                for (JRPrintElement e : print.getPages().get(i).getElements()) {
                    if (e instanceof JRPrintText text && text.getFullText() != null
                            && text.getFullText().startsWith(prefix)) {
                        out.add(text.getFullText());
                    }
                }
            }
        }
        return out;
    }

    private static List<Map<String, ?>> rows(int count) {
        List<Map<String, ?>> rows = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            rows.add(row(i, "Short note " + i));
        }
        return rows;
    }

    private static Map<String, ?> row(int id, String note) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", id);
        row.put("note", note);
        return row;
    }

    private static JasperPrint fill(JasperReport report, List<Map<String, ?>> rows) throws JRException {
        return JasperFillManager.fillReport(report, new HashMap<>(), new JRMapCollectionDataSource(rows));
    }
}

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

class SpreadsheetsTest {
    @Test
    void exportsTypedValuesTotalsFormulaBlankCellsAndMergedTitle() throws Exception {
        String source = """
                <jasperReport name="synthetic-spreadsheet" language="java" pageWidth="420" pageHeight="180"
                    columnWidth="400" leftMargin="10" rightMargin="10" topMargin="10" bottomMargin="10">
                    <field name="label" class="java.lang.String"/>
                    <field name="amount" class="java.math.BigDecimal"/>
                    <field name="invoiceDate" class="java.sql.Date"/>
                    <variable name="Total" class="java.math.BigDecimal" calculation="Sum">
                        <expression><![CDATA[$F{amount}]]></expression>
                    </variable>
                    <title height="24">
                        <element kind="staticText" x="0" y="0" width="300" height="20">
                            <text><![CDATA[Synthetic spreadsheet]]></text>
                        </element>
                    </title>
                    <columnHeader height="20">
                        <element kind="staticText" x="0" y="0" width="200" height="20">
                            <text><![CDATA[Label]]></text>
                        </element>
                        <element kind="staticText" x="200" y="0" width="100" height="20">
                            <text><![CDATA[Amount]]></text>
                        </element>
                        <element kind="staticText" x="300" y="0" width="100" height="20">
                            <text><![CDATA[Date]]></text>
                        </element>
                    </columnHeader>
                    <detail>
                        <band height="20">
                            <element kind="textField" x="0" y="0" width="200" height="20">
                                <expression><![CDATA[$F{label}]]></expression>
                            </element>
                            <element kind="textField" x="200" y="0" width="100" height="20"
                                pattern="0.00" blankWhenNull="true">
                                <expression><![CDATA[$F{amount}]]></expression>
                            </element>
                            <element kind="textField" x="300" y="0" width="100" height="20"
                                pattern="yyyy-MM-dd" blankWhenNull="true">
                                <expression><![CDATA[$F{invoiceDate}]]></expression>
                            </element>
                        </band>
                    </detail>
                    <summary height="20">
                        <element kind="staticText" x="0" y="0" width="200" height="20">
                            <text><![CDATA[Total]]></text>
                        </element>
                        <element kind="textField" x="200" y="0" width="100" height="20" pattern="0.00">
                            <expression><![CDATA[$V{Total}]]></expression>
                        </element>
                        <element kind="textField" x="300" y="0" width="100" height="20">
                            <expression><![CDATA[0]]></expression>
                            <property name="net.sf.jasperreports.export.xls.formula" value="SUM(7,4)"/>
                        </element>
                    </summary>
                </jasperReport>
                """;
        Map<String, Object> parameters = new HashMap<>();
        parameters.put(JRParameter.REPORT_LOCALE, java.util.Locale.US);
        parameters.put(JRParameter.REPORT_TIME_ZONE, java.util.TimeZone.getTimeZone("UTC"));
        JasperPrint print = JasperFillManager.fillReport(Reports.compileSource(source), parameters,
                new JRMapCollectionDataSource(List.of(
                        row("Tea", "1.25", Date.valueOf("2025-01-15")),
                        row("Null amount", null, null))));

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        JRXlsxExporter exporter = new JRXlsxExporter();
        SimpleXlsxReportConfiguration configuration = new SimpleXlsxReportConfiguration();
        configuration.setDetectCellType(true);
        configuration.setOnePagePerSheet(false);
        configuration.setSheetNames(new String[] {"Sales"});
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setConfiguration(configuration);
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(output));
        exporter.exportReport();

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(output.toByteArray()))) {
            assertEquals(1, workbook.getNumberOfSheets());
            XSSFSheet sheet = workbook.getSheet("Sales");
            Cell title = findTextCell(sheet, "Synthetic spreadsheet");
            CellRangeAddress titleMerge = sheet.getMergedRegions().stream()
                    .filter(region -> region.isInRange(title.getRowIndex(), title.getColumnIndex()))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError(
                            "Title was not merged across spreadsheet columns: " + sheet.getMergedRegions()));
            assertTrue(titleMerge.getLastColumn() > titleMerge.getFirstColumn());
            assertEquals("Synthetic spreadsheet", title.getStringCellValue());

            Row tea = findRowContaining(sheet, "Tea");
            Cell amount = findNumericCell(tea, false);
            assertEquals(CellType.NUMERIC, amount.getCellType());
            assertEquals(1.25, amount.getNumericCellValue(), 0.000001);
            Cell date = findNumericCell(tea, true);
            assertEquals(CellType.NUMERIC, date.getCellType());
            assertTrue(DateUtil.isCellDateFormatted(date));
            assertEquals(LocalDate.of(2025, 1, 15),
                    DateUtil.getLocalDateTime(date.getNumericCellValue()).toLocalDate());

            Row nullRow = findRowContaining(sheet, "Null amount");
            Cell nullAmount = nullRow.getCell(amount.getColumnIndex());
            assertBlank(nullAmount);
            assertBlank(nullRow.getCell(date.getColumnIndex()));
            Row total = findRowContaining(sheet, "Total");
            Cell totalAmount = findNumericCell(total, false);
            assertEquals(CellType.NUMERIC, totalAmount.getCellType());
            assertEquals(1.25, totalAmount.getNumericCellValue(), 0.000001);
            Cell formula = findCellOfType(total, CellType.FORMULA);
            assertEquals("SUM(7,4)", formula.getCellFormula());
        }
    }

    private static Map<String, Object> row(String label, String amount, Date date) {
        Map<String, Object> row = new HashMap<>();
        row.put("label", label);
        row.put("amount", amount == null ? null : new BigDecimal(amount));
        row.put("invoiceDate", date);
        return row;
    }

    private static Row findRowContaining(XSSFSheet sheet, String value) {
        for (var row : sheet) {
            for (Cell cell : row) {
                if (cell.getCellType() == CellType.STRING
                        && value.equals(cell.getStringCellValue())) {
                    return row;
                }
            }
        }
        throw new AssertionError("No row contains: " + value);
    }

    private static Cell findTextCell(XSSFSheet sheet, String value) {
        for (var row : sheet) {
            for (Cell cell : row) {
                if (cell.getCellType() == CellType.STRING
                        && value.equals(cell.getStringCellValue())) {
                    return cell;
                }
            }
        }
        throw new AssertionError("No cell contains: " + value);
    }

    private static Cell findNumericCell(Row row, boolean date) {
        for (Cell cell : row) {
            if (cell.getCellType() == CellType.NUMERIC
                    && DateUtil.isCellDateFormatted(cell) == date) {
                return cell;
            }
        }
        throw new AssertionError("No " + (date ? "date" : "amount") + " cell in row " + row.getRowNum());
    }

    private static Cell findCellOfType(Row row, CellType type) {
        for (Cell cell : row) {
            if (cell.getCellType() == type) {
                return cell;
            }
        }
        throw new AssertionError("No " + type + " cell in row " + row.getRowNum());
    }

    private static void assertBlank(Cell cell) {
        assertTrue(cell == null || cell.getCellType() == CellType.BLANK
                || (cell.getCellType() == CellType.STRING && cell.getStringCellValue().isEmpty()),
                "Expected a blank cell");
    }
}

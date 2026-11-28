---
type: llm
---

JasperReports 7.x JRXML `<element kind="...">` syntax is valid; do not claim the 6.x nested form is required.

PASS only if all of these are true:
1. It uses version-matched JasperReports XLSX APIs and configures a named sheet and page-to-sheet behavior explicitly.
2. It preserves numeric/date Java types, enables cell type detection where appropriate, and states how nulls become blank cells.
3. It distinguishes a JasperReports total from an Excel formula and identifies `net.sf.jasperreports.export.xls.formula` for formula output without claiming ordinary expressions are translated.
4. It proposes independent Apache POI assertions for types, values, totals, formula text, sheet names/count, merged regions and null cells.
5. It does not claim that it generated or visually inspected the workbook.

FAIL if any condition is missing, or if it treats display-formatted Strings as numeric cells.

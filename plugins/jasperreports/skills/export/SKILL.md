---
name: export
description: Configure and validate JasperReports PDF, XLSX, HTML, CSV, or other requested exports, including format-specific layout, fonts, modules, and data types. Use for report output/export behavior, not diagnosing a reported compile, fill or export error (use debug), engine migration, report layout that is not specific to one format, or unrelated file conversion.
---

# Export a JasperReports report

## Establish requirements

Identify the exact engine and Java versions, requested formats, existing exporter code, installed extension modules, locale and timezone, font and resource packaging, and whether the output is page-oriented or data-oriented. Ask for unresolved requirements: sheet names, cell types and formulas, PDF compliance or encryption, HTML resource delivery, or CSV escaping and null semantics.

## Workflow

1. Compile and fill with the consuming project's engine. Configure the matching exporter through its supported input, output and configuration APIs. Check the version-matched API; do not reuse an old package import from memory.
2. Add only the needed modules at the engine's exact version. In 7.x the core alone may not supply PDF, spreadsheet or chart support. The tested 7.1.1 fixture uses `jasperreports-pdf` with `net.sf.jasperreports.pdf.JRPdfExporter` for PDF and `jasperreports-excel-poi` with `JRXlsxExporter` for XLSX; verify the choices for other releases.
3. Keep format-specific choices scoped to the requested export path:
   - **PDF:** use packaged and embedded fonts (see [styles-fonts](../styles-fonts/SKILL.md)), and inspect glyph coverage, wrapping, pagination and image quality. PDF/A or PDF/UA requires an implementation supported by the exact version and edition, plus external conformance checks; an ordinary PDF exporter or a property flag does not certify compliance.
   - **XLSX/XLS:** align element boundaries to avoid fragmented grids, and keep numeric and date values typed through supported cell-type detection or configuration. Do not convert everything to formatted strings or assume that PDF geometry makes a useful spreadsheet. Verify formulas and merged cells explicitly. In the tested 7.1.1 runtime, `SimpleXlsxReportConfiguration` with `detectCellType`, `onePagePerSheet` set to false and a sheet name produced numeric amount and date cells from typed text fields, blank cells for nulls, and a single sheet for a report whose PDF export spans two pages.
   - **HTML:** account for image and resource handlers, links and embedding. Test the actual browser delivery path and resource policy.
   - **CSV and metadata:** distinguish export of the laid-out report from semantic dataset or metadata export. Validate escaping, field order and the null policy.
   - **DOCX, PPTX and ODF:** verify the editable structure and format-specific pagination limits; do not promise pixel identity across exporters.
4. Reuse a filled print only when its data, pagination and resource assumptions fit every export. If an alternate export needs different fill settings, fill again with fresh data. Do not disable pagination globally for every output; scope flow-oriented settings to the exporter that needs them (see [layout-pagination](../layout-pagination/SKILL.md)).
5. Export to bounded paths with a proper stream and resource lifecycle. Propagate failures using the project's conventions; never return an empty "successful" file.

## Validate and deliver

Assert output with an independent parser: PDF text and page count, spreadsheet cell types, values and sheets, parsed CSV, or HTML resource and browser checks. Then inspect the rendering where relevant. State the tested format, dependency and configuration changes, commands and actual results. File existence alone is insufficient.

Without tools, provide version-qualified guidance and label export and render checks unverified. Do not request production data or silently install a converter.

## Sources

- [Exporter API](https://jasperreports.sourceforge.net/api/index.html)
- [Configuration reference](https://jasperreports.sourceforge.net/config.reference.html)
- [Exporter samples](https://jasperreports.sourceforge.net/sample.reference/README.html)
- [Version and edition changes](https://github.com/Jaspersoft/jasperreports/blob/master/changes.txt)

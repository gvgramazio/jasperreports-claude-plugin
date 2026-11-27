---
name: export
description: Configure and validate JasperReports PDF, XLSX, HTML, CSV, or other requested exports, including format-specific layout, fonts, modules, and data types. Use for report output/export behavior, not engine migration or unrelated file conversion.
---

# Export a JasperReports report

## Establish requirements

Identify exact engine/Java versions, requested formats, existing exporter code,
installed extension modules, locale/timezone, font/resource packaging and whether
the output is page-oriented or data-oriented. Ask for unresolved requirements:
sheet names/types/formulas, PDF compliance/encryption, HTML resource delivery,
or CSV escaping/null semantics.

## Workflow

1. Compile/fill using the consuming project's engine. Configure the matching
   exporter via its supported input/output/configuration APIs. Check the
   version-matched API; do not reuse an old package import from memory.
2. Add only needed modules at the engine's matching version. In 7.x the core
   alone may not supply PDF, spreadsheet or chart support. The tested 7.1.1
   fixture uses `jasperreports-pdf` and
   `net.sf.jasperreports.pdf.JRPdfExporter` for PDF, and
   `jasperreports-excel-poi` with `JRXlsxExporter` for XLSX; verify choices for
   other releases.
3. Keep format-specific choices scoped to the requested export path:
   - **PDF:** use appropriate packaged/embedded fonts, inspect glyph coverage,
     wrapping, pagination and image quality. PDF/A or PDF/UA requires a
     version/edition-supported implementation and external conformance checks;
     an ordinary PDF exporter or a property flag does not certify compliance.
   - **XLSX/XLS:** align element boundaries to avoid fragmented grids; preserve
     numeric/date values using supported cell-type detection/configuration.
     Do not convert everything to formatted strings or assume PDF geometry
     makes a useful spreadsheet. Verify formulas and merged cells explicitly.
   - **HTML:** account for images/resource handlers, links and embedding.
     Test the actual browser delivery path and resource policy.
   - **CSV / metadata:** distinguish export of the laid-out report from semantic
     dataset/metadata export. Validate escaping, field order and null policy.
   - **DOCX/PPTX/ODF:** verify editable structure and format-specific pagination
     limits; do not promise pixel identity across all exporters.
4. Reuse a filled print only when data/pagination/resource assumptions permit.
   If an alternate export needs different fill settings, fill independently
   with fresh data. Do not globally disable pagination for every output.
5. Export to bounded paths with proper stream/resource lifecycle. Propagate
   failures using project conventions; never return an empty "successful" file.

## Validate and deliver

Assert output with an independent parser: PDF text/page count, spreadsheet cell
types/values/sheets, parsed CSV, or HTML resource/browser checks. Then inspect
rendering where relevant. State tested format, dependency/configuration changes,
commands and actual results. File existence alone is insufficient.

Without tools, provide version-qualified guidance and label export/render checks
unverified. Do not request production data or silently install a converter.

## Sources

- [Exporter API](https://jasperreports.sourceforge.net/api/index.html)
- [Configuration reference](https://jasperreports.sourceforge.net/config.reference.html)
- [Exporter samples](https://jasperreports.sourceforge.net/sample.reference/README.html)
- [Version and edition changes](https://github.com/Jaspersoft/jasperreports/blob/master/changes.txt)

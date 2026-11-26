---
name: compile-test
description: Compile, fill, export, and regression-test JasperReports reports with deterministic synthetic fixtures. Use when asked whether a JRXML report is actually validated, including when only XML well-formedness has been checked, or to build a report test pipeline. Distinguish XML parsing from engine compilation and output validation; do not invoke for unrelated application XML.
---

# Compile and test reports

## Establish the contract

Determine exact engine/Java versions, expression language and dependencies,
report/resource paths, parameter/data-source types and requested output formats.
Find existing Maven/Gradle tests first. Use the project's real compiler/runtime
classpath, not an unrelated JasperReports version. Ask for measurable expectations
such as text, exact totals, page count, spreadsheet types and no-data behavior.

## Pipeline

1. **Compile:** load JRXML using the target engine and compile it, for example
   with `JasperCompileManager`. Report parse errors separately from expression
   compilation errors. Validate subreports/styles and optional modules too.
   Generic XML parsing is only a preliminary check.
2. **Fill:** use `JasperFillManager` with the actual parameter/data contract.
   Create a fresh data source for each fill; cursors may be exhausted after use.
   Use beans/maps for data-bearing reports and `JREmptyDataSource` only when its
   virtual-record semantics fit the report. Use fixed locales/timezones/dates.
3. **Inspect print:** assert pages, expected text and business totals. Traverse
   frames when needed; a report's text may not be a direct page child.
4. **Export:** run the required exporter with its matching extension modules and
   configurations. Check an independently parsed output, not just file existence:
   PDF text/pages, XLSX cell values/types/sheets, HTML resources, or CSV values.
5. **Render:** inspect output for long text, clipping, overlap, blank pages,
   fonts and page breaks. Structural output checks do not replace visual review.

## Focused cases

Cover ordinary data, empty input, nulls, long text and a page boundary, selecting
only cases relevant to the report change. Add a failing compile/contract/resource
case to prove the harness catches errors. Use fixed synthetic data and explicit
assertions; do not snapshot binary PDF bytes with timestamps/metadata.

Execute trusted templates only. Do not deserialize unknown compiled reports,
connect production databases, install tools silently, or upload fixture output
to a third-party service. Keep temporary/output paths bounded and clean up
resources/virtualizers in the application's established lifecycle.

## Deliver

List the tested report/version, commands, assertions, actual results and remaining
visual/format gaps. Preserve exception causes and failed exit status. If tools or
dependencies are unavailable, state the blocked stage and provide a reproducible
command; never substitute a successful XML check for a successful engine test.

## Sources

- [JasperReports API](https://jasperreports.sourceforge.net/api/index.html)
- [Official test and sample projects](https://github.com/Jaspersoft/jasperreports)

Verify all APIs/modules against the target release.

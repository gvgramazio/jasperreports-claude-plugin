---
name: author
description: Create or edit JasperReports JRXML reports from a specification, or clarify missing engine, data, and business rules before authoring. Use when asked what information a report needs or whether its requirements are sufficient; do not invent tax, rounding, null, or no-data behavior. Detect 6.x versus 7.x syntax before editing and do not treat migration as ordinary authoring.
---

# Author a JasperReports report

## Before editing

Identify the exact engine/Java versions, existing JRXML dialect, data-source
schema, parameter types, required locale/timezone, page size, and output formats.
Use existing reports and build tests as prior art. Ask for missing business
rules, totals, no-data behavior or layout requirements; do not invent them.
If tools are unavailable, request a manifest and representative template.

## Workflow

1. Use the project's dialect throughout. In 7.x, text fields use
   `element kind="textField"` with `expression`; do not paste 6.x
   `reportElement` and `textFieldExpression` syntax into it. A 7.x XML parser
   alone cannot load legacy 6.x JRXML. Use exact-version examples for components.
2. Define fields and parameters with actual Java types. Use BigDecimal for
   monetary arithmetic when the input contract requires decimal precision.
   Handle nulls explicitly; distinguish a null field from an absent field.
3. Separate query parameters from expression parameters. In JDBC queries,
   `$P{...}` is bound, `$P!{...}` substitutes raw SQL text, and `$X{...}` builds
   supported query clauses. Never substitute user-controlled SQL identifiers
   or fragments without a strict allowlist. Do not open a production connection.
4. Choose bands, group sort order, variable calculations/reset types and expression
   evaluation times deliberately. Group headers/footers depend on ordered input;
   totals evaluated too early can look plausible but be wrong.
5. Keep elements within the printable column width and band boundaries:
   for one column, columnWidth must fit pageWidth minus left/right margins.
   Account for float/stretch/split behavior, repeated headers, long strings,
   null/empty inputs and page boundaries. Do not disable pagination globally
   to fix a PDF problem if the application also relies on paged exports.
6. Reuse styles, packaged resources and font extensions. Do not hardcode a local
   absolute path or rely on a developer-only font. Do not change unrelated UUIDs,
   data contracts or report geometry.
7. Compile with the project's engine and expression classpath, then fill with
   synthetic data and export the required format. A well-formed XML file is
   not proof of a compilable or correctly rendered report.

## Validate and deliver

Provide the edited template, its data/parameter contract, and exact validation
commands/results. Check normal, empty, null and long-text cases; assert business
values and inspect output for clipping/overlap/page breaks. Where execution or
visual inspection is unavailable, label those checks unverified and give the
next executable step rather than claiming a finished rendering.

## Sources

- [Official samples](https://jasperreports.sourceforge.net/sample.reference/README.html)
- [API](https://jasperreports.sourceforge.net/api/index.html)
- [Release format changes](https://github.com/Jaspersoft/jasperreports/blob/master/changes.txt)

Use examples from the detected version, not necessarily the current online API.

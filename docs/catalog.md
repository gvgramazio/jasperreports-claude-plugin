# Skill catalog and roadmap

This is a practical catalog, not a promise to support every extension or product.
Only rows that link to a skill implementation are implemented. A new skill needs a distinct
trigger, useful workflow, version-matched references, and behavioral tests;
do not split every report element into a separate skill.

## Initial release

| Skill | Scope | Implementation |
| --- | --- | --- |
| discover | Engine/Java versions, build/classpath, source/resource inventory | [Initial](../plugins/jasperreports/skills/discover/SKILL.md) |
| author | JRXML, fields/parameters, expressions, basic bands and layout | [Initial](../plugins/jasperreports/skills/author/SKILL.md) |
| compile-test | Compile/fill/export pipeline, fixtures and regression assertions | [Initial](../plugins/jasperreports/skills/compile-test/SKILL.md) |
| debug | XML/compile/fill/export failures, minimal reproduction | [Initial](../plugins/jasperreports/skills/debug/SKILL.md) |
| export | Requested exporter configuration and output-specific trade-offs | [Initial](../plugins/jasperreports/skills/export/SKILL.md) |
| migrate | 6.x to 7.x, minor upgrades, extensions and compiled artifacts | [Initial](../plugins/jasperreports/skills/migrate/SKILL.md) |

These six cover the report development loop. Export and author are deliberately
broad first; split them only when real use cases show their instructions are too
large or selection is unreliable.

## Next: common report construction

| Skill | Useful tasks | Acceptance examples | Implementation |
| --- | --- | --- | --- |
| data-sources | JDBC, beans/maps, CSV, XML, JSON/JSONQL; parameter binding | Null/empty inputs, fresh cursor per fill, injection-safe query | [Implemented](../plugins/jasperreports/skills/data-sources/SKILL.md) |
| expressions-groups | Types, variables, evaluation/reset times, totals, sorting | Exact totals and group resets, BigDecimal and null cases | [Implemented](../plugins/jasperreports/skills/expressions-groups/SKILL.md) |
| layout-pagination | Stretch/float, split rules, headers/footers, multi-column reports | Long text, exact page boundaries, no-data and large input | [Implemented](../plugins/jasperreports/skills/layout-pagination/SKILL.md) |
| subreports-datasets | Parameters, dataset runs, resource paths and return values | Packaged-JAR lookup, independent cursors, missing resource failure | [Implemented](../plugins/jasperreports/skills/subreports-datasets/SKILL.md) |
| tables-crosstabs | Tabular components, measures, row/column groups | Empty groups, subtotals, multi-page output | [Implemented](../plugins/jasperreports/skills/tables-crosstabs/SKILL.md) |
| styles-fonts | JRTX, conditional styles, font extensions and embedding | Headless runtime, missing font, rendered glyphs | [Implemented](../plugins/jasperreports/skills/styles-fonts/SKILL.md) |
| localization | Locale/timezone, bundles, RTL, Unicode, number/date formats | Two locales and timezones, translations and glyph inspection | [Implemented](../plugins/jasperreports/skills/localization/SKILL.md) |
| charts | Chart datasets, series, customizers, supported chart modules | Correct series/totals, missing extension, version differences | [Implemented](../plugins/jasperreports/skills/charts/SKILL.md) |
| images-barcodes | Image paths/streams, SVG, barcode extensions, sizing | Missing images, packaged assets, independent barcode decoding | [Implemented](../plugins/jasperreports/skills/images-barcodes/SKILL.md) |

## Then: application and output specialization

| Proposed skill | Useful tasks | Acceptance examples |
| --- | --- | --- |
| java-integration | Stream/resource lifecycle, concurrency, compiled-template caching | Packaged application, independent fills, propagated failures |
| spring-integration | Spring Boot services/controllers, resources and response headers | Integration test for media type, filename, errors and packaged JAR |
| pdf | Fonts, encryption, PDF/A and PDF/UA requirements | Text extraction, font checks, external compliance validator |
| spreadsheets | XLS/XLSX grid design, types, formulas and sheet settings | POI assertions for dates, decimals, totals and merged cells |
| html | Images/resources, links and web embedding | Browser render, resource resolution and hyperlink policy |
| data-exports | CSV, JSON/XML metadata exports versus page-oriented output | Parsed values and schema, escaping and null policy |
| office-exports | DOCX, PPTX, ODT/ODS and format-specific limits | Open output with independent parser and inspect pagination |
| performance | Compile/fill/export timings, virtualization and memory | Fixed data/heap benchmark, temp cleanup and measured improvement |
| extensions | Font registries, query executers, scriptlets, components | Registration and packaging tests on exact target version |
| build-packaging | Maven/Gradle, compile tasks, BOM/modules, CI/container packaging | Clean build and runtime artifact/resource tests |

## Optional or advanced

| Proposed skill | Boundary / prerequisite |
| --- | --- |
| report-review | Promote reviewer guidance to a skill if chat users need it; test prioritization and false positives |
| hardening | Trusted-template policy, query/resource restrictions, output risks; version-specific configuration and negative tests |
| accessibility | Document edition/version limits, PDF tagging and external conformance verification; never certify from JRXML alone |
| books-batch | Report parts/books, batch export and per-document resources |
| server-deploy | JasperReports **Server** REST/repository workflows; separate server version, authentication and sandbox |
| studio-workflow | Designer/source synchronization and supported conversions; do not claim GUI access without tools |
| io-integration | JasperReports **IO** REST workflows; separate product and deployed API version |

## Release gates

- **0.1.x:** six initial skills plus reviewer, packaging/runtime checks, then
  run and refine all initial Claude eval cases before claiming behavioral quality.
- **0.2.x:** common construction skills, with synthetic report fixtures per feature.
- **0.3.x:** integration/export specialists and independent output inspection.
- **Later:** optional Server/IO connectors and a local reporting MCP server.

For each proposed skill, open one issue using the skill proposal template and
one small PR. Include a natural trigger, a non-trigger, an edge/failure case,
observable acceptance criteria, and the exact tested runtime versions.
Do not publish all catalog entries as thin, untested prompts.

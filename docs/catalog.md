# Skill catalog and roadmap

This is a practical catalog, not a promise to support every extension or product. Only rows that link to a skill implementation are implemented; proposed rows link to their tracking issue. A new skill needs a distinct trigger, useful workflow, version-matched references, and behavioral tests; do not split every report element into a separate skill, and prefer extending an existing skill when its trigger already covers the task.

## Report development loop

| Skill | Scope | Status |
| --- | --- | --- |
| discover | Engine/Java versions, build/classpath, source/resource inventory | [Implemented](../plugins/jasperreports/skills/discover/SKILL.md) |
| author | JRXML, fields/parameters, expressions, basic bands and layout | [Implemented](../plugins/jasperreports/skills/author/SKILL.md) |
| compile-test | Compile/fill/export pipeline, fixtures and regression assertions | [Implemented](../plugins/jasperreports/skills/compile-test/SKILL.md) |
| debug | XML/compile/fill/export failures, minimal reproduction | [Implemented](../plugins/jasperreports/skills/debug/SKILL.md) |
| export | Exporter configuration and output-specific trade-offs, including DOCX, PPTX and ODT/ODS limits ([#32](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/32)) | [Implemented](../plugins/jasperreports/skills/export/SKILL.md) |
| migrate | 6.x to 7.x, upgrades within 7.x, extensions and compiled artifacts ([#16](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/16)) | [Implemented](../plugins/jasperreports/skills/migrate/SKILL.md) |

These six cover the report development loop. Export and author are deliberately broad; split them only when real use cases show their instructions are too large or selection is unreliable. Review of existing reports is covered by the `report-reviewer` agent rather than a separate skill.

## Common report construction

| Skill | Useful tasks | Acceptance examples | Status |
| --- | --- | --- | --- |
| data-sources | JDBC, beans/maps, CSV, XML, JSON/JSONQL; parameter binding; Excel and Studio data adapters ([#69](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/69)) | Null/empty inputs, fresh cursor per fill, injection-safe query | [Implemented](../plugins/jasperreports/skills/data-sources/SKILL.md) |
| expressions-groups | Types, variables, evaluation/reset times, totals, sorting | Exact totals and group resets, BigDecimal and null cases | [Implemented](../plugins/jasperreports/skills/expressions-groups/SKILL.md) |
| layout-pagination | Stretch/float, split rules, headers/footers, multi-column reports | Long text, exact page boundaries, no-data and large input | [Implemented](../plugins/jasperreports/skills/layout-pagination/SKILL.md) |
| subreports-datasets | Parameters, dataset runs, resource paths and return values | Packaged-JAR lookup, independent cursors, missing resource failure | [Implemented](../plugins/jasperreports/skills/subreports-datasets/SKILL.md) |
| tables-crosstabs | Tabular components, measures, row/column groups | Empty groups, subtotals, multi-page output | [Implemented](../plugins/jasperreports/skills/tables-crosstabs/SKILL.md) |
| styles-fonts | JRTX, conditional styles, font extensions and embedding | Headless runtime, missing font, rendered glyphs | [Implemented](../plugins/jasperreports/skills/styles-fonts/SKILL.md) |
| localization | Locale/timezone, bundles, RTL, Unicode, number/date formats | Two locales and timezones, translations and glyph inspection | [Implemented](../plugins/jasperreports/skills/localization/SKILL.md) |
| charts | Chart datasets, series, customizers, supported chart modules | Correct series/totals, missing extension, version differences | [Implemented](../plugins/jasperreports/skills/charts/SKILL.md) |
| images-barcodes | Image paths/streams, SVG, barcode extensions, sizing | Missing images, packaged assets, independent barcode decoding | [Implemented](../plugins/jasperreports/skills/images-barcodes/SKILL.md) |

## Next: application, output and security specialization

| Proposed skill | Useful tasks | Acceptance examples | Status |
| --- | --- | --- | --- |
| java-integration | Stream/resource lifecycle, concurrency, compiled-template caching, export cancellation | Packaged application, independent fills, propagated failures | [#26](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/26) |
| spring-integration | Spring Boot services/controllers, resources and response headers | Integration test for media type, filename, errors and packaged JAR | [#27](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/27) |
| pdf | Fonts, encryption, OpenPDF 1 or 3 module choice, PDF/A and PDF/UA requirements and edition limits | Text extraction, font checks, external conformance validator; never certify from JRXML alone | [#28](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/28) |
| spreadsheets | XLS/XLSX grid design, types, formulas and sheet settings | POI assertions for dates, decimals, totals and merged cells | [#29](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/29) |
| html | Images/resources, links, link allow lists and web embedding | Browser render, resource resolution and hyperlink policy | [#30](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/30) |
| data-exports | CSV, JSON/XML metadata exports versus page-oriented output | Parsed values and schema, escaping and null policy | [#31](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/31) |
| performance | Compile/fill/export timings, virtualization, governors and memory | Fixed data/heap benchmark, temp cleanup and measured improvement | [#33](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/33) |
| build-packaging | Maven plugin and Ant tasks, Gradle, BOM/modules, CI/container packaging | Clean build and runtime artifact/resource tests | [#35](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/35) |
| hardening | Trusted-template policy, class and deserialization filters, query, URL and resource restrictions, output risks | Version-specific configuration and negative tests | [#37](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/37) |

## Optional or advanced

| Proposed skill | Boundary / prerequisite | Status |
| --- | --- | --- |
| extensions | Custom query executers, scriptlets, functions and components; font extensions stay in styles-fonts | [#34](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/34) |
| books-batch | Report parts/books, batch export and per-document resources | [#39](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/39) |
| server-deploy | JasperReports **Server** REST/repository workflows; separate server version, authentication and sandbox | [#40](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/40) |
| io-integration | JasperReports **IO** REST workflows; separate product and deployed API version | [#42](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/42) |

Not planned as separate skills: accessibility is part of pdf, office formats are part of export, Studio conversions stay in migrate and data adapters in data-sources, and report review is the `report-reviewer` agent.

## Release gates

- **0.1.x:** the six development-loop skills plus the reviewer agent, packaging/runtime checks and Claude eval cases. Reached.
- **0.2.x:** common construction skills, with synthetic report fixtures per feature. Reached; the first tagged release is tracked in [#48](https://github.com/gvgramazio/jasperreports-claude-plugin/issues/48).
- **0.3.x:** integration, output and security specialists with independent output inspection.
- **Later:** optional Server/IO connectors and a local reporting MCP server.

For each proposed skill, use its issue (or open one with the skill proposal template) and one small PR. Include a natural trigger, a non-trigger, an edge/failure case, observable acceptance criteria, and the exact tested runtime versions. Do not publish catalog entries as thin, untested prompts.

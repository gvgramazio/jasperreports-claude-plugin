# JasperReports plugin

24 version-aware skills and a read-only reviewer agent for projects built on the JasperReports Library. Claude first identifies the project's exact engine and Java versions, then authors, compiles, tests, debugs, exports, integrates, hardens or migrates reports using that version's JRXML dialect and APIs.

This is a community plugin. It is not an official Jaspersoft or Anthropic product, and it does not cover JasperReports Server, Studio, or IO APIs. It is a Code-first preview; chat and Cowork support, full behavioral release acceptance and visual/conformance certification remain unverified.

## Install

In a Claude Code session, add the marketplace at its `stable` branch, which points at the latest release, before installing:

```text
/plugin marketplace add gvgramazio/jasperreports-claude-plugin#stable
/plugin install jasperreports@jasperreports-tools
```

## Skills

| Command | Purpose |
| --- | --- |
| `/jasperreports:discover` | Identify engine version, build, resources, and validation commands |
| `/jasperreports:author` | Create or edit a report using the project's JRXML dialect |
| `/jasperreports:compile-test` | Compile, fill, and test reports with deterministic fixtures |
| `/jasperreports:debug` | Diagnose failures at the correct pipeline stage |
| `/jasperreports:export` | Configure PDF, XLSX, HTML, CSV, and other requested exports |
| `/jasperreports:migrate` | Plan and validate engine, template, and dependency migration |
| `/jasperreports:data-sources` | Connect JDBC, bean, Map, CSV, XML, and JSON data with safe query parameters |
| `/jasperreports:expressions-groups` | Calculate typed totals, group subtotals, and evaluation and reset times |
| `/jasperreports:layout-pagination` | Fix clipped or overlapping text, split rules, page breaks, page numbers and empty-input pages |
| `/jasperreports:subreports-datasets` | Wire subreports and dataset runs with packaged lookup, per-record data and return values |
| `/jasperreports:tables-crosstabs` | Build and debug table and crosstab components, totals, empty cells and overflow |
| `/jasperreports:styles-fonts` | Package JRTX styles, conditional styles and embedded font extensions |
| `/jasperreports:localization` | Localize labels, dates, numbers, time zones and right-to-left text |
| `/jasperreports:charts` | Build charts with the charts module and verify series against totals |
| `/jasperreports:images-barcodes` | Load packaged images and add barcodes that decode to the right values |
| `/jasperreports:java-integration` | Integrate packaged reports with Java caching, concurrency and resource ownership |
| `/jasperreports:spring-integration` | Build Spring HTTP endpoints with safe routing, PDF headers and error mapping |
| `/jasperreports:pdf` | Verify PDF fonts, encryption and PDF/A or PDF/UA requirements |
| `/jasperreports:spreadsheets` | Preserve XLS/XLSX cell types, formulas, sheets, merges and nulls |
| `/jasperreports:html` | Deliver HTML images and resources with deliberate hyperlink policy |
| `/jasperreports:data-exports` | Validate CSV and JSON/XML metadata schema, escaping and null contracts |
| `/jasperreports:performance` | Measure compile/fill/export costs and virtualizer trade-offs |
| `/jasperreports:build-packaging` | Align modules and verify packaged resources and runtime dependencies |
| `/jasperreports:hardening` | Review trusted-template policy and version-specific query/resource controls |

Describe the task naturally and Claude selects the matching skill, or invoke a skill explicitly. The `jasperreports:report-reviewer` agent performs bounded, read-only reviews; it cannot compile reports or certify visual output.

The repository's dated testing evidence and full catalog are available in its [documentation](https://github.com/gvgramazio/jasperreports-claude-plugin/tree/master/docs), which is not bundled in the installed plugin. The reference fixture uses JasperReports 7.1.1 and Java 17; rerun validation on the consuming project's actual versions.

## Safety

The skills are instructions, not an execution sandbox. Do not run untrusted JRXML expressions, deserialize untrusted compiled reports, or give production credentials to test fixtures.

Source, documentation, and issue tracker: https://github.com/gvgramazio/jasperreports-claude-plugin. This plugin's original content is covered by the bundled [MIT license](LICENSE).

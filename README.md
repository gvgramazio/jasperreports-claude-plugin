# JasperReports skills for Claude

A community-maintained Claude Code plugin for **JasperReports Library**. Not an official Jaspersoft or Anthropic product. JasperReports Server, Studio, and IO are distinct products; this plugin does not imply support for their APIs.

## Status

This is a Code-first preview with 24 skills and one read-only reviewer; see the [changelog](CHANGELOG.md) for the released version. Skills are portable instructions; chat and Cowork support is not yet verified. The runtime fixture pins JasperReports **7.1.1** and Java **17**; this is not a claim that every 7.x version has been tested. Migration guidance covers the 6.x/7.x boundary, but supported Studio conversion remains unverified.

There are three separate validation layers:

1. Repository tests check packaging, links, eval coverage, and governance files.
2. Java tests compile, fill, and export a real report using synthetic data.
3. Claude evals check skill selection and response behavior. These require an authenticated Claude Code installation and are not replaced by layers 1 or 2.

See [testing](docs/testing.md) for dated evidence, commands and release acceptance criteria. Targeted evals are not the full three-run, with/without-plugin release gate, and parser checks do not certify visual output or PDF conformance.

## Install or develop

With Claude Code installed, load the checkout for one development session:

```sh
claude --plugin-dir ./plugins/jasperreports
```

To install the latest release, run these commands in Claude Code:

```text
/plugin marketplace add gvgramazio/jasperreports-claude-plugin#stable
/plugin install jasperreports@jasperreports-tools
```

The `stable` branch points at the latest release; releases are currently prereleases, as described in the [changelog](CHANGELOG.md). Omitting `#stable` tracks `master`, which may contain unreleased changes. To switch channels, remove the marketplace with `/plugin marketplace remove jasperreports-tools`, which also uninstalls the plugin, then add it again with the other ref and reinstall.

The repository is a marketplace whose single plugin lives in [`plugins/jasperreports/`](plugins/jasperreports). Only that folder is copied when the plugin is installed; tests, docs, and repository tooling stay at the root. Validate the plugin and marketplace as described in [testing](docs/testing.md).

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

Describe the task naturally to let Claude select a skill, or invoke it explicitly. For example: "Fix this JRXML compilation error without changing the report layout." The [complete catalog and roadmap](docs/catalog.md) links to each implementation.

The `jasperreports:report-reviewer` [agent](plugins/jasperreports/agents/report-reviewer.md) performs bounded, read-only reviews. It cannot compile reports or certify visual output.

## Recommended workflow

1. Discover the project's exact JasperReports and Java versions.
2. Give Claude a report specification, expected output format, and synthetic data.
3. Make a small JRXML change, compile it, fill it, and export it.
4. Assert text, totals, page count, and format-specific behavior.
5. Inspect the rendered output, then request a report review.
6. Submit a small PR with the commands and results recorded.

Use Jaspersoft Studio when visual design or supported format conversion is needed. Do not execute untrusted JRXML expressions, deserialize untrusted compiled reports, or provide production credentials to an evaluation fixture. These skills are guidance, not an execution sandbox.

## Project navigation

- [Skill catalog and release roadmap](docs/catalog.md)
- [Platform capabilities and architecture](docs/architecture.md)
- [Testing and behavioral evaluations](docs/testing.md)
- [Contribution and Conventional Commit workflow](CONTRIBUTING.md)
- [GitHub settings and branch rules](docs/repository.md)
- [Security policy](SECURITY.md)
- [Changelog](CHANGELOG.md)
- [License](LICENSE)

## Sources

Use version-matched upstream sources, not remembered API names:

- [JasperReports repository](https://github.com/Jaspersoft/jasperreports)
- [Release changes](https://github.com/Jaspersoft/jasperreports/blob/master/changes.txt)
- [API reference](https://jasperreports.sourceforge.net/api/index.html)
- [Samples](https://jasperreports.sourceforge.net/sample.reference/README.html)
- [Configuration reference](https://jasperreports.sourceforge.net/config.reference.html)
- [Claude plugin components](https://code.claude.com/docs/en/plugins/components.md)
- [Claude platform support](https://claude.com/docs/plugins/platform-support)

Online references can describe a newer release than the consuming project. The MIT license covers this plugin's original content, not JasperReports or its dependencies, which retain their respective licenses.

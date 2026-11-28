# Testing

## 1. Structural and governance checks

Python 3.12+ is used for the repository checks. From the repository root:

```sh
python3 -m venv .venv
.venv/bin/python -m pip install -r requirements-dev.txt
.venv/bin/python -m unittest discover -s tests -v
```

These check manifest/marketplace resolution, component frontmatter, local links, positive/edge/non-trigger eval coverage, and required CI job names. Reviewer discovery is mandatory, even if its directory exists but is empty. Synthetic tool-call inputs check negative grader scopes without calling a model. They are repository-specific checks, **not the authoritative Claude validator**. GitHub Actions separately validate PR titles and individual PR commit messages. The commitlint CLI uses `commitlint.config.mjs`; its standard rules also check details such as subject case and maximum header length. The PR-title action does not enforce all of those additional commitlint rules. Both checks run on PRs rather than as part of the local Python suite.

With Claude Code installed, validate the plugin and the marketplace:

```sh
claude plugin validate ./plugins/jasperreports
claude plugin validate .
```

Use `--strict` to fail on warnings.

### Plugin installation check

The `plugin-install` CI job runs the same checks with a pinned Claude Code CLI. It needs Node.js 22+, Python 3.12+ and Git, and makes no model calls or provider authentication:

```sh
npm ci --prefix tests/plugin-install --no-audit --no-fund
python3 tests/plugin-install/check_install.py
```

The [check script](../tests/plugin-install/check_install.py) clones the committed `HEAD` into a temporary Git snapshot, so uncommitted changes are not checked. It runs `claude plugin validate --strict` on the plugin and the marketplace and prints non-blocking listing findings, such as the missing icon, as notes. It then adds the snapshot as a marketplace in a temporary profile (`HOME` and `CLAUDE_CONFIG_DIR` point inside the temporary directory, and only `PATH` and locale variables are passed), installs the plugin, and checks that the installed copy is in the profile's plugin cache. The expected skills and agents are the directories under `plugins/jasperreports/skills/` and the files under `plugins/jasperreports/agents/`; the script compares them with the validator inventory, `claude plugin details` and the cached copy. It requires the plugin manifest, README and a `LICENSE` identical to the repository license, and fails if repository tooling such as `tests/` or `docs/` is shipped. Last, it points a copy of the marketplace at a missing source path and requires the install to fail, because strict marketplace validation alone does not detect that. Output replaces temporary, repository and home paths with placeholders.

The CLI version is pinned in [package.json](../tests/plugin-install/package.json) and locked with integrity hashes in `package-lock.json`. Dependabot proposes monthly updates; review the CLI changelog and rerun the check before merging one. `node_modules/` is ignored. Its install script downloads the platform-native binary, so do not install with `--ignore-scripts`.

## 2. JasperReports runtime fixture

Prerequisites: JDK 17+ and Maven 3.9+. This is a test project, not an application dependency or a replacement for the consuming project's build:

```sh
mvn -B -ntp -f tests/report-smoke/pom.xml test
```

The fixture pins JasperReports 7.1.1 with matching PDF, font, Excel-POI, JSON and Jaxen modules, plus Apache POI 5.4.1 for independent XLSX parsing and an in-memory H2 database. It uses original 7.x JRXML and synthetic map data, fixed report locale, JVM/report timezone and headless mode. It tests compilation, decimal totals, PDF text/page extraction with PDFBox, Unicode, empty/null/long input, two-page output, repeated fills with fresh cursors, HTML text and resource delivery, hyperlink filtering, XLSX sheet names, numeric amount cells, typed date cells, null/empty values and rows across a page boundary, and rejection of an undeclared expression field. PDF pagination remains unchanged; flow-oriented settings are scoped to the XLSX exporter.

The [authored invoice](../tests/report-smoke/src/test/resources/reports/authored-invoice.jrxml) and [String-amount report](../tests/report-smoke/src/test/resources/reports/string-amount.jrxml) preserve reviewed templates returned by behavioral evaluations, with formatting, comments and synthetic UUID metadata normalized. Their tests check actual `BigDecimal` print values as well as independently parsed PDF text and page counts. The invoice covers repeated fills, null input and a zero total on empty input. The String-amount case reproduces the broken expression, preserves String callers when correcting it, and requires malformed numbers to remain visible as fill failures.

The [orders report](../tests/report-smoke/src/test/resources/reports/orders.jrxml) is shared by the data-source tests. It is filled from an in-memory H2 database and from Map, JavaBean, CSV, XML and JSON sources, each covering ordinary, null and empty records. The JDBC tests fill twice from one connection, treat an injection-shaped `$P{}` value as data, and show that the same text substituted through `$P!{}` executes as SQL. Reusing one collection data source for a second fill produces an empty report, while a fresh instance does not. The CSV source returns blank text as an empty String rather than null. XML filling requires `jasperreports-jaxen` and JSON filling requires `jasperreports-json` in 7.1.1.

The [regional sales report](../tests/report-smoke/src/test/resources/reports/regional-sales.jrxml) checks typed calculations. Ordered input with a null amount produces exact `BigDecimal` group subtotals, non-null counts, group-header totals evaluated at group end and a report total evaluated at report end. Removing the delayed evaluation time makes the header show the reset value. Unsorted input splits one region into several groups unless the report sorts it. With `AllSectionsNoDetail`, empty input prints a group footer with null values, so the fixture uses a no-data section instead. A `$V{REPORT_COUNT} > 0` print-when guard on the group header is not a fix, because it also hides the first header when there is data.

The [paged notes report](../tests/report-smoke/src/test/resources/reports/paged-notes.jrxml) checks layout and pagination on a small page whose detail area holds exactly six rows. Six, seven and thirteen rows produce one, two and three pages, with the column header and a report-evaluated page total on every page. Long text with `textAdjust="StretchHeight"` grows and pushes a floating element down; without stretching, the printed text is silently truncated to the field height, and without `positionType="Float"` the next element overlaps it. A long row near the page end splits across pages with `splitType="Stretch"` and moves whole to the next page with `Prevent`. Empty input produces zero, one blank or one header-only page for `NoPages`, `BlankPage` and `AllSectionsNoDetail`, and two-column variants place rows by vertical or horizontal print order. These checks read element positions and text from the filled `JasperPrint`; they do not render pixels.

The [customer orders report](../tests/report-smoke/src/test/resources/reports/customer-orders.jrxml) and its [order lines subreport](../tests/report-smoke/src/test/resources/reports/order-lines.jrxml) check subreports and dataset runs. A compiled subreport packaged as `reports/order-lines.jasper` in a test JAR is found through `REPORT_CLASS_LOADER`; without it the fill fails with `Resource not found at: reports/order-lines.jasper.` Each customer gets its own subreport and list data source, parameters and returned subtotal, and a summed return value produces the grand total. A total in the same band as the subreport needs `evaluationTime="Band"`; evaluated `Now`, it shows null and then the previous customer's total. One data source passed as a parameter is consumed by the first subreport, leaving later customers and the list empty. A customer without lines returns null totals.

The [sales crosstab report](../tests/report-smoke/src/test/resources/reports/sales-crosstab.jrxml) and [sales table report](../tests/report-smoke/src/test/resources/reports/sales-table.jrxml) check the crosstab and table components. The crosstab prints exact `BigDecimal` cells, row totals, column totals and a grand total. A region and quarter combination without data and a null amount both print `0` for a `Sum` measure, not null; a separate `Count` measure distinguishes them from real zero sales, and crosstab measures have no automatic `_COUNT` variable. With no input rows the crosstab prints nothing, even under `AllSectionsNoDetail`. A crosstab too wide for the page breaks its columns into stacked blocks on the same page and repeats the row headers in each block. The table prints a group-footer subtotal per region and a table-footer total, and repeats its column header when it continues on a second page. An empty table prints nothing by default; with `whenNoDataType="AllSectionsNoDetail"` on the table component, it prints headers with null totals.

The [styled labels report](../tests/report-smoke/src/test/resources/reports/styled-labels.jrxml) and its [label styles template](../tests/report-smoke/src/test/resources/styles/labels.jrtx) check styles and fonts in headless mode. The report loads the JRTX template from the classpath, inherits its font, size, weight and color, and a report-level conditional style colors negative amounts. A local style with the same name as a template style replaces it entirely rather than merging with it. A conditional style inside a JRTX template is interpreted at fill time and fails with any expression other than a simple parameter, field, variable or message reference. PDF export with the DejaVu fonts from `jasperreports-fonts` embeds subset fonts, and PDFBox extracts the Greek, Cyrillic and Polish text unchanged. A custom font extension, registered through `jasperreports_extension.properties` and a font families XML file on a test class loader, makes a new family name available and embeds its font. With the Java logical font `SansSerif`, the same text exports through non-embedded Helvetica and the non-Latin glyphs disappear without an error. A font that is not available compiles but fails at fill with `JRFontNotFoundException`, unless `net.sf.jasperreports.awt.ignore.missing.font` hides the failure, and a missing template also fails at fill.

The [localized statement report](../tests/report-smoke/src/test/resources/reports/localized-statement.jrxml) and its [resource bundles](../tests/report-smoke/src/test/resources/i18n/) check localization. Filled for `en_US` in New York and `de_DE` in Berlin, the same instant prints translated labels, a parameterized greeting through `msg()`, a different calendar date and locale-specific number separators. A `de_CH` locale falls back to the German bundle with Swiss separators, and a key missing from the Arabic bundle falls back to the base bundle. For a locale without its own bundle, labels come from the JVM default locale's bundle while dates and numbers use the requested locale; a bundle loaded with a no-fallback `ResourceBundle.Control` and passed as `REPORT_RESOURCE_BUNDLE` prints the base labels instead, and a fill without locale or time zone parameters uses the JVM defaults. A key missing from every bundle prints `null` by default, an empty string or the key with `whenResourceMissingType`, and fails with `MissingResourceException` with `Error`. Arabic labels and values print with Arabic digits on the pinned JDK, run right to left as detected from the text, and align right only through a locale-based conditional style; the PDF text extracted with PDFBox keeps the Arabic label. A longer French date is silently cut by a fixed-size field. No rendered RTL page was inspected visually.

The [sales chart report](../tests/report-smoke/src/test/resources/reports/sales-chart.jrxml) checks charts with `jasperreports-charts` and JFreeChart. A test chart customizer captures the filled JFreeChart so the tests read the category dataset rather than the image. With distinct region and quarter pairs, the series values equal the input and their sum equals the report total, and a null amount stays a missing value. When two rows share a series and category, the chart keeps only the last value, so the chart total differs from the report total; a group per pair with a summed variable and `incrementType="Group"` fixes it. In a class loader without `jasperreports-charts`, compiling the JRXML fails with `Could not resolve type id 'chart'` and loading a report compiled with the module fails with `Class net.sf.jasperreports.charts.base.JRBaseChart is not visible to deserialization.` The chart image itself is not compared.

The [shipping label report](../tests/report-smoke/src/test/resources/reports/shipping-label.jrxml) checks images and barcodes with `jasperreports-barcode4j` and the ZXing decoder it brings. A logo loads from the classpath path `images/logo.png` and exports to PDF as one bitmap, while the Code128 and QR barcodes export as vector forms. The tests render the page to an image and decode each barcode back to its field value. A missing image fails the fill with `Byte data not found at: images/missing.png.` unless `onErrorType` is `Blank` or `Icon`, a null image expression prints an empty image, and a null code expression prints no barcode element. EAN-13 adds the check digit to 12 digits and rejects a bad checksum or letters with an unchecked `JRRuntimeException` during the fill. A long Code128 value in a narrow element shrinks to fit, so it no longer decodes at 4x zoom but still decodes at 8x. In a class loader without `jasperreports-barcode4j`, compiling the JRXML fails with `Could not resolve type id 'barcode4j:Code128'`. The Barbecue component and image scaling modes are not tested.

It does not prove every skill is correct or cover migration conversion, all 7.x releases, PDF accessibility, visual geometry or application deployment. Use a version matrix and independent output validators as those features grow. No external database, GUI, credentials or production templates are involved. PDF and XLSX output stays in memory; Maven results go under the test project's `target/`.

### XLSX verification evidence

Executed 2026-11-27 with isolated Maven 3.9.11, Temurin 17.0.21.1, JasperReports 7.1.1 and Apache POI 5.4.1 (the POI version pinned by the 7.1.1 release). Sanitized command: `JAVA_HOME=<isolated JDK 17> <isolated Maven 3.9.11>/bin/mvn -B -ntp -Dmaven.repo.local=<isolated Maven cache> -f tests/report-smoke/pom.xml test`. Result: 10 tests passed; POI independently verified the named XLSX sheet, numeric decimal cells, date-formatted cell value, blank null amount/date, empty input and rows crossing a two-page report boundary. The supported Studio conversion, 6.21.3 source-runtime baseline and 7.1.1 target recompilation remain unverified; this fixture does not claim migration conversion coverage.

### Spreadsheet skill validation for issue #29

Executed 2026-11-28 with isolated Maven 3.9.11, Temurin 17.0.21.1, JasperReports 7.1.1 and Apache POI 5.4.1. Sanitized command: `JAVA_HOME=<isolated JDK 17> <isolated Maven 3.9.11>/bin/mvn -B -ntp -Dmaven.repo.local=<isolated Maven cache> -f tests/report-smoke/pom.xml -Dtest=SpreadsheetsTest,ReportSmokeTest test`. Result: 11 tests passed. POI independently verified one named sheet, the merged title range, numeric decimal and date cells, the exact date, a JasperReports numeric total, the `SUM(7,4)` formula cell and blank null amount/date cells. The existing tests also verify rows spanning a two-page report remain in one sheet. Only XLSX was exercised; XLS/BIFF, recalculation in Excel/LibreOffice and visual inspection were not tested. Claude evals and native strict plugin validation were not run; no eval usage was consumed.

### PDF verification evidence

Executed 2026-11-28 with isolated Maven 3.9.11, Temurin 17.0.21.1, JasperReports 7.1.1, PDFBox 3.0.8, and the JasperReports OpenPDF Classic dependency 1.3.43.jaspersoft.2. Sanitized command: `JAVA_HOME=<isolated JDK 17> <isolated Maven 3.9.11>/bin/mvn -B -ntp -Dmaven.repo.local=<isolated Maven cache> -f tests/report-smoke/pom.xml -Dtest=PdfTest,StylesFontsTest test`. Result: 9 tests passed. The new synthetic test verifies that the encrypted PDF rejects loading without a password and that PDFBox can extract its text with the user password. Existing font tests independently verify embedded font subsets and extraction of Greek, Cyrillic and Polish text, and demonstrate missing glyphs with a non-embedded logical font. Bouncy Castle 1.77 is test-scoped because this OpenPDF release marks it optional but encryption needs it at runtime. Structural command: `<isolated Python> -m unittest discover -s tests` — 15 tests passed. veraPDF was unavailable; PDF/A and PDF/UA conformance, visual inspection, screen-reader review and Claude evals were not run. No conformance or accessibility claim is established.

### HTML skill validation for issue #30

Executed 2026-11-28 with isolated Maven 3.9.11, Temurin 17.0.21.1 and JasperReports 7.1.1. Sanitized command: `JAVA_HOME=<isolated JDK 17> <isolated Maven 3.9.11>/bin/mvn -B -ntp -Dmaven.repo.local=<isolated Maven cache> -f tests/report-smoke/pom.xml -Dtest=HtmlTest test` — 3 tests passed. The external image handler writes its generated resource under `target/html-preview/images/`, and the test checks that the exported relative URL resolves to a parseable image. The test also verifies that an allowed HTTPS hyperlink exports, a `javascript:` hyperlink is rejected by the configured JasperReports allow-list, and a classpath image missing during fill fails explicitly. Browser inspection opened the generated HTML file: the image loaded at 60x30 and the allowed link was visible; changing its relative image URL to a missing path produced a failed browser resource request. The browser could not reach a local HTTP server in this environment, so application web-route mapping and an HTTP 404 response remain unverified.

Claude Code 2.1.332 validated the plugin with `claude plugin validate --strict ./plugins/jasperreports` — passed with one non-blocking missing-icon warning. The three HTML evals each ran once with no-plugin ablation and all scored 1.0: `html-export`, `html-missing-image`, and `html-near-miss`. Sanitized commands used `claude plugin eval ./plugins/jasperreports --case <case> --runs 1 --ablation none --threshold 1.0 --no-publish --trust-plugin --max-cost-usd <remaining-cap> -j 1`; the successive caps were `0.90`, `0.7024779`, and `0.4982361` USD. The aggregate `costUsd` values sum to `$0.6391318` (including judge calls), below the per-skill `$0.90` cap. Structural tests (`<isolated Python> -m unittest discover -s tests`) passed all 15 tests, and `git diff --check` passed. Only JasperReports 7.1.1 API behavior and local relative-file delivery were tested; accessible HTML and production routing remain unverified. No general HTML sanitization claim is made.

## 3. Claude behavioral evals

The native format is documented in [Claude plugin evals](https://code.claude.com/docs/en/plugin-evals.md). It requires Claude Code v2.1.269+ and normal provider authentication. Each skill has a natural positive and edge/failure prompt with a selection grader and concrete outcome rubric, plus a near-miss/non-trigger case. On a non-trigger case, the `skill:<name>` tag identifies the skill that must **not** be selected. Its negative grader rejects only `jasperreports:<name>`, so another appropriate skill is allowed (for example, migration instead of authoring). The globally unrelated case has no skill tag and rejects every `jasperreports:*` call, but permits skills from other plugins. Write each outcome rubric as numbered conditions that must all be true, plus a FAIL line, because the default judge model misgrades long prose criteria. Rubrics that may see JRXML state that 7.x `<element kind="...">` syntax is valid: without that statement, the default judge has failed correct answers by treating the 6.x `<textField><reportElement>` form as required.

Negative graders use `min: 0`, `max: 0`, and `arm: both`; they are scored in both arms rather than treated as positive skill-selection indicators. Structural checks require positive, edge and non-trigger coverage for every implemented skill and test the negative patterns against matching and nonmatching calls.

Do not mistake checked-in eval definitions for executed passing evaluations. These are model calls that consume account usage and may use the configured remote provider. Use only authorized synthetic inputs. Obtain approval before running a billable suite; CI intentionally does not run it.

For an approved usage allowance, count the aggregate result's `costUsd` once: it already includes judge calls. Subscription authentication consumes plan usage; this dollar value is a list-price estimate, not proof of an additional charge. Pass the remaining allowance as `--max-cost-usd` and keep concurrency at one. The ceiling is checked between runs, so an in-flight run can exceed it; stop before starting another run and obtain approval if the cumulative allowance is exceeded.

For one approved smoke case:

```sh
claude plugin eval ./plugins/jasperreports --case discover-project --runs 1 --ablation none --no-publish
```

For full acceptance after approval:

```sh
claude plugin eval ./plugins/jasperreports --runs 3 --threshold 1.0 --no-publish
```

Keep reports local with `--no-publish`; results are ignored by git. Compare with/without-plugin scores and selection indicators. With a baseline, Skill invocation graders may be diagnostic rather than counted in the score; review them explicitly. A score alone does not establish that the plugin helped. During iteration, refine inaccurate descriptions/rubrics and rerun affected cases, then repeat the full suite. Do not lower thresholds to conceal failures.

Record the actual model and namespaced Skill arguments, not only the grader score. Native reports do not retain the full trace by default; use `--keep-temp` when that evidence is needed, extract only sanitized evidence, and remove the exact temporary directory created by the run. Kept directories can contain sealed configuration written by the evaluated plugin; never execute commands or load Git configuration from inside them. Redact account/session metadata and machine paths without corrupting synthetic JRXML UUIDs or other report data.

The detailed `compile-pipeline` case allows 300 seconds after repeated 120-second timeouts with the correct skill selected but no final response. Its turn limit, outcome criteria and perfect-score threshold remain unchanged. Report timeouts as failed runs even if a later attempt succeeds.

The initial evals intentionally grant only read/skill tools. They test version-aware guidance, correct selection and honest handling of missing runtime tools, not model-generated reports executing successfully. Add trusted, scaffolded end-to-end authoring/build/export cases before claiming autonomous report production. The deterministic Java fixture tests the pipeline separately.

## Release acceptance

- Structural tests and the Java fixture pass.
- Authoritative Claude manifest validation and actual skill/agent loading pass.
- Every skill's positive/edge cases passes all outcome graders across three runs.
- Expected skill selection occurs on each with-plugin positive/edge run.
- Each per-skill near miss avoids its excluded skill; another relevant skill remains allowed.
- The unrelated request does not invoke JasperReports skills.
- Review baseline deltas, cost and noisy judge results; document no improvement.
- Inspect representative rendered output and record exact runtime/model versions.
- For claimed additional platforms, actually install and exercise them there.

Record evidence in the PR/release rather than claiming tests from file presence. Until Claude evaluations/loading and rendering are checked, treat the plugin as an initial scaffold, not a behaviorally certified release.

A release that does not meet every gate is published as a GitHub prerelease. Its release PR lists the gates that were not met and links the targeted evidence below instead; the release notes must say that it is not behaviorally certified.

## Targeted validation of issue #26

The Java integration runtime tests passed on JasperReports Library 7.1.1 and Temurin Java 17. They create a temporary JAR containing the existing synthetic invoice JRXML, load the resource through a JAR class loader, verify one cached compilation under concurrent access, and run independent fills concurrently against that cached report. A second test verifies that a PDF write failure surfaces as the 7.1.1 `ExceptionConverter` and that the caller-owned output stream closes. The fixture tests resource packaging and report integration, not the complete application deployment artifact. Export cancellation guidance is source/API-verified; cancellation itself was not runtime-tested.

Sanitized command: `<isolated Maven 3.9.11>/bin/mvn -B -ntp -Dmaven.repo.local=<isolated Maven cache> -f tests/report-smoke/pom.xml test`. Result: 75 tests passed, including both Java integration tests. The plugin structural suite (`<session Python> -m unittest discover -s tests`) passed all 15 tests. `claude plugin validate --strict ./plugins/jasperreports` passed with a non-blocking missing-icon warning.

The three `java-integration-*` Claude eval cases ran with Claude Code 2.1.332, `claude-opus-5-5`, the default judge model, no baseline and threshold 1.0. All cases passed their final runs with 3–0 judge votes. The service case initially timed out while the model attempted repository inspection; its prompt now explicitly limits the task to guidance and disables repository tools, and its rerun passed. Aggregate API-equivalent usage across all attempts was about $0.56, within the $0.90 cap. These are targeted one-run evals, not the three-run release gate.

## Targeted validation of issue #27

The Spring integration test ran on JasperReports Library 7.1.1, Java 17, Spring Boot 3.5.7, and Spring Framework 6.2.19. It starts an embedded servlet application, loads the existing synthetic invoice template from a temporary JAR, and sends HTTP requests to verify the PDF media type and fixed filename, PDF bytes, an unknown-report 404, and a generic render-failure response that does not expose the synthetic exception message. The temporary resource JAR exercises packaged classpath lookup but is not the complete application deployment artifact; production authentication, capacity limits, and large-report streaming were not exercised.

Sanitized command: `<isolated Maven 3.9.11>/bin/mvn -f tests/report-smoke/pom.xml -Dmaven.repo.local=<isolated Maven cache> -Dtest=SpringIntegrationTest test`. Result: 1 Spring integration test passed. The full report-smoke suite passed all 76 tests on the same runtime. The plugin structural suite (`<isolated Python> -m unittest discover -s tests`) passed all 15 tests, and `git diff --check` passed.

The three `spring-integration-*` eval cases cover normal endpoint design, unsafe path and response failure handling, and a report-layout non-trigger. They were not run because the Claude Code CLI was unavailable in the environment; no eval usage was consumed. Native strict plugin validation was also unavailable for the same reason. The eval cases therefore still need execution with the plugin before this skill is behaviorally certified.

## Targeted validation of issue #35

The Maven smoke project now enforces JasperReports dependency convergence, including test-scoped modules. The [build-packaging test](../tests/report-smoke/src/test/java/BuildPackagingTest.java) loads and compiles the existing invoice design through a temporary JAR class loader. The full runtime suite also exercises missing `jasperreports-charts` and `jasperreports-barcode4j` modules. The [incompatible-version fixture](../tests/build-packaging/incompatible-version/pom.xml) deliberately combines JasperReports 7.1.1 with the PDF module 7.0.0; Maven Enforcer detects the transitive 7.0.0 core conflict. This checks Maven dependency convergence and packaged-resource lookup, not a complete application distribution. Gradle builds and container images were not tested.

Sanitized command: `<isolated Maven 3.9.11>/bin/mvn -f tests/report-smoke/pom.xml -Dmaven.repo.local=<isolated Maven cache> clean package`. Result: clean package passed with all 77 report-smoke tests on JasperReports Library 7.1.1 and Java 17. Sanitized command: `<isolated Maven 3.9.11>/bin/mvn -f tests/build-packaging/incompatible-version/pom.xml -Dmaven.repo.local=<isolated Maven cache> validate`. Expected result: build rejected by the Enforcer dependency-convergence rule for `net.sf.jasperreports:jasperreports`. The plugin structural suite (`<isolated Python> -m unittest discover -s tests`) passed all 15 tests, and `git diff --check` passed.

The three `build-packaging-*` Claude eval cases were not run because the Claude Code CLI was unavailable; no eval usage was consumed. Native strict plugin validation was also unavailable. Gradle and container recommendations remain guidance, not runtime-validated examples.

## Targeted validation of issue #33

The [performance fixture](../tests/report-smoke/src/test/java/PerformanceTest.java) launches separate JVMs with a fixed 128 MiB initial and 512 MiB maximum heap, a 3,000-row synthetic input, and the same 7.1.1 PDF report, once without virtualization and once with a `JRSwapFileVirtualizer`. It compares page counts, PDF sizes, and independently extracted PDF text hashes, and tests swap-file cleanup after both successful and failing exports. Heap is a sampled peak delta during fill/export, not a profiler or a guarantee of absolute peak allocation.

One clean-package run on JasperReports Library 7.1.1 and Java 17 observed 2,572 pages. The non-virtualized baseline measured 69,688 KiB sampled heap delta, 1,257 ms fill, and 1,331 ms export; the virtualized candidate measured 72,631 KiB, 1,463 ms fill, and 1,371 ms export. This single run did not show a benefit from virtualization for this fixture; the skill treats it as a workload-specific trade-off, not a general JasperReports result.

Sanitized command: `<isolated Maven 3.9.11>/bin/mvn -f tests/report-smoke/pom.xml -Dmaven.repo.local=<isolated Maven cache> clean package`. Result: all 79 report-smoke tests passed, including both performance tests. The plugin structural suite (`<isolated Python> -m unittest discover -s tests`) passed all 15 tests, and `git diff --check` passed.

The three `performance-*` Claude eval cases were not run because the Claude Code CLI was unavailable; no eval usage was consumed. Native strict plugin validation was also unavailable. The measurements are single-run synthetic evidence, not repeated production-like benchmarks.

## Targeted validation of issue #37

The hardening skill was checked against the JasperReports 7.1.1 source and configuration reference. Four runtime tests passed: the deployed default values for seven security properties; an enabled Groovy expression class filter rejecting an unlisted synthetic result class; a context with raw query clauses disabled rejecting `$P!{...}` against an in-memory H2 connection; and the URL whitelist rejecting an unlisted reserved remote URL before any fetch. This does not establish a sandbox, arbitrary Java-expression confinement, broad filesystem isolation, or complete SSRF protection. Source metadata declares `net.sf.jasperreports.query.parameter.clause.enabled` since 7.0.7, while `changes.txt` lists the feature under 7.0.8; the skill records the discrepancy and advises checking the exact target release.

Sanitized command: `<isolated Maven 3.9.11>/bin/mvn -B -ntp -Dmaven.repo.local=<isolated Maven cache> -f tests/report-smoke/pom.xml test`. Result: 73 tests passed, including all 4 hardening tests, on JasperReports Library 7.1.1 and Temurin Java 17. The plugin structural suite (`<session Python> -m unittest discover -s tests`) passed all 15 tests. `claude plugin validate --strict ./plugins/jasperreports` passed with a non-blocking missing-icon warning.

The three `hardening-*` Claude eval cases ran with Claude Code 2.1.332, `claude-opus-5-5`, the default judge model, no baseline and threshold 1.0. The untrusted-template positive and generic-security non-trigger passed on their first run. The query/resource edge case passed on its third run after the rubric was clarified to accept denying all remote URLs when none are required, and to assess the precise scope of the default filesystem repository setting. The final run passed with 2 of 3 judge votes; the two earlier outcome-grader failures are retained in the run history. The near miss made no hardening skill call. Aggregate API-equivalent usage across all attempts was about $0.79, within the $0.90 cap. These are one-run targeted evals, not the three-run release gate.

## Targeted validation of issue #68

Executed November 27, 2026 with Claude Code 2.1.332, `claude-opus-5-5`, the default judge model, no baseline and threshold 1.0, after the six development-loop skills were reflowed, cross-linked to the construction skills and given explicit tested 7.1.1 claims. All 19 loop-skill cases ran once with the plugin, including `unrelated-request`. The first `discover-mixed` and both `migrate-major` runs failed the outcome grader on answers that met every stated condition; their prose rubrics were restated as numbered conditions with the same requirements, and both then passed 3–0. `debug-missing-module` initially selected `jasperreports:export` because the refreshed debug description excluded failures whose cause was already stated; the debug description now names missing-module exceptions and the export description excludes diagnosing reported errors, after which all debug and export cases selected the expected skill. One `debug-expression` run and one `export-formats` run ended without a final response and are counted as failed runs; both passed on rerun. Final state: every case passed its last run, and every negative case made no call to the rejected skill. API-equivalent usage was about $0.47 for discover, $0.41 for author, $0.52 for compile-test, $0.58 for debug, $0.92 for export (above the $0.90 cap with approval), $0.65 for migrate and $0.06 for the unrelated case. The 6.x to 7.x migration facts remain documented rather than runtime-tested (see #44). This is targeted evidence, not the three-run release gate.

## Targeted validation of issue #25

Executed November 27, 2026 with Claude Code 2.1.332, `claude-opus-5-5`, the default judge model, JasperReports Library 7.1.1 with `jasperreports-barcode4j` 7.1.1 and ZXing core 3.4.0, Maven 3.9.11 and Temurin Java 17. The `images-barcodes-label`, `images-barcodes-missing-image` and `images-barcodes-near-miss` cases ran with the plugin, no baseline and threshold 1.0. The first label run failed because the answer proposed no missing-image test, and the second because it repeated a documented behavior as its own test result; the skill now requires a missing-image test and tells Claude to present documented behavior as such. The third label run passed 3–0. The edge and near-miss cases passed 3–0 on their only run, before those two wording changes to the validation guidance. Both positive and edge runs invoked `jasperreports:images-barcodes` and the near miss made no skill call. API-equivalent usage was about $1.21, above the $0.90 cap with approval. The runtime tests cover classpath PNG images and barcode4j Code128, QR and EAN-13; the Barbecue component, SVG images, image scaling modes, other export formats, physical scanners and print resolutions were not tested. This is targeted evidence, not the three-run release gate.

## Targeted validation of issue #24

Executed November 27, 2026 with Claude Code 2.1.332, `claude-opus-5-5`, the default judge model, JasperReports Library 7.1.1 with `jasperreports-charts` 7.1.1 and JFreeChart 1.5.6, Maven 3.9.11 and Temurin Java 17. The `charts-totals`, `charts-missing-module` and `charts-near-miss` cases ran once with the plugin, no baseline and threshold 1.0. Both positive and edge runs invoked `jasperreports:charts` and the near miss made no skill call; all three cases passed 3–0. API-equivalent usage was about $0.40. The runtime tests cover one category bar chart; other chart types, rendered images and visual changes across engine or JFreeChart versions were not compared. This is targeted evidence, not the three-run release gate.

## Targeted validation of issue #23

Executed November 27, 2026 with Claude Code 2.1.332, `claude-opus-5-5`, the default judge model, JasperReports Library 7.1.1, Maven 3.9.11 and Temurin Java 17. The `localization-two-locales`, `localization-default-leak` and `localization-near-miss` cases ran once with the plugin, no baseline and threshold 1.0. Both positive and edge runs invoked `jasperreports:localization` and the near miss made no skill call; all three cases passed 3–0. API-equivalent usage was about $0.53. Expected separators and Arabic digits come from the locale data of the pinned JDK and can differ on other JDKs. The runtime tests check printed text, run direction and alignment and the extracted PDF text; no rendered right-to-left page was inspected visually. This is targeted evidence, not the three-run release gate.

## Targeted validation of issue #22

Executed November 27, 2026 with Claude Code 2.1.332, `claude-opus-5-5`, the default judge model, JasperReports Library 7.1.1, Maven 3.9.11 and Temurin Java 17. The `styles-fonts-glyphs`, `styles-fonts-missing-font` and `styles-fonts-near-miss` cases ran once with the plugin, no baseline and threshold 1.0. Both positive and edge runs invoked `jasperreports:styles-fonts` and the near miss made no skill call; all three cases passed 3–0. API-equivalent usage was about $0.40. The runtime tests run headless on macOS with the DejaVu fonts from `jasperreports-fonts` and a custom extension that reuses them; no Linux container, licensed corporate font or export other than PDF was tested. This is targeted evidence, not the three-run release gate.

## Targeted validation of issue #21

Executed November 27, 2026 with Claude Code 2.1.332, `claude-opus-5-5`, the default judge model, JasperReports Library 7.1.1, Maven 3.9.11 and Temurin Java 17. The `tables-crosstabs-totals`, `tables-crosstabs-empty-cells` and `tables-crosstabs-near-miss` cases ran once with the plugin, no baseline and threshold 1.0. Both positive and edge runs invoked `jasperreports:tables-crosstabs` and the near miss made no skill call; all three cases passed 3–0. A runtime probe showed that crosstab measures have no automatic `_COUNT` variable, so the skill and the edge rubric use a separate `Count` measure to tell missing cells from real zero sales. API-equivalent usage was about $0.49. The runtime tests read values and page placement from the filled report; no export format or rendered page was checked for clipped cells. This is targeted evidence, not the three-run release gate.

## Targeted validation of issue #20

Executed November 27, 2026 with Claude Code 2.1.332, `claude-opus-5-5`, the default judge model, JasperReports Library 7.1.1, Maven 3.9.11 and Temurin Java 17. The `subreports-datasets-packaged`, `subreports-datasets-shared-cursor` and `subreports-datasets-near-miss` cases ran once with the plugin, no baseline and threshold 1.0. Both positive and edge runs invoked `jasperreports:subreports-datasets` and passed 3–0, and the near miss made no skill call. The near-miss response changed only the name expression and proposed exact tests, but its rubric did not yet state that 7.x `<element kind="textField">` syntax is valid, and it failed its outcome judge 0–3. After adding that statement without changing the requirements, the unchanged case passed 3–0. API-equivalent usage was about $0.61. The runtime tests build a JAR for the packaged lookup but do not run a Spring Boot or application-server deployment. This is targeted evidence, not the three-run release gate.

## Targeted validation of issue #19

Executed November 27, 2026 with Claude Code 2.1.332, `claude-opus-5-5`, the default judge model, JasperReports Library 7.1.1, Maven 3.9.11 and Temurin Java 17. The `layout-pagination-long-text`, `layout-pagination-page-count` and `layout-pagination-near-miss` cases ran once with the plugin, no baseline and threshold 1.0. Both positive and edge runs invoked `jasperreports:layout-pagination`, and the near miss made no skill call. The page-count and near-miss cases passed 3–0. The long-text response met every rubric condition but failed its outcome judge 0–3; a manual review with the same rubric and judge model passed it while claiming that the 7.x `<element kind="textField">` syntax is invalid JRXML. All three rubrics now state that this 7.x syntax is valid, without changing their requirements, and the unchanged long-text case then passed 3–0. The other two cases were not rerun after that clarification. Including the manual review, API-equivalent usage was about $0.61. The runtime layout tests check element text, positions and page counts in the filled report; no rendered page was inspected for visual clipping. This is targeted evidence, not the three-run release gate.

## Targeted validation of issue #18

Executed November 27, 2026 with Claude Code 2.1.332, `claude-opus-5-5`, the default judge model, JasperReports Library 7.1.1, Maven 3.9.11 and Temurin Java 17. The `expressions-groups-subtotals`, `expressions-groups-unsorted` and `expressions-groups-near-miss` cases each ran twice with the plugin, no baseline and threshold 1.0. Both positive and edge runs invoked `jasperreports:expressions-groups`, and the near miss made no skill call in either run. In the first run all three outcome judges failed. The unsorted response recommended a `$V{REPORT_COUNT} > 0` guard on the group header; a runtime test then showed that this guard also hides the first header with real data, so the skill now warns against it and the edge rubric rejects it. The near-miss rubric was clarified to count a background rectangle as a visual change. In the second run the subtotal and unsorted cases passed 3–0. The near miss failed its outcome judge 0–3 again, although its response changed only a background rectangle and a `forecolor`, left calculations untouched and suggested compiling and visually checking the output; a manual review of that response with the same rubric and judge model found every condition met. Later issues showed that the default judge treats valid 7.x `<element kind="textField">` syntax as invalid, so all three rubrics now state that this syntax is valid, without changing their requirements. The unchanged near-miss case then passed 3–0; the other two cases were not rerun after that clarification. Including the manual review, API-equivalent usage was about $0.92. This is targeted evidence, not the three-run release gate.

## Targeted validation of issue #17

Executed November 27, 2026 with Claude Code 2.1.332, `claude-opus-5-5`, the default judge model, JasperReports Library 7.1.1, H2 2.5.252, Maven 3.9.11 and Temurin Java 17. The `data-sources-query`, `data-sources-reuse` and `data-sources-near-miss` cases each passed once with the plugin, no baseline and threshold 1.0. Both positive and edge cases invoked `jasperreports:data-sources`; the near miss made no skill call, and its outcome passed by a 2–1 judge vote. The first two `data-sources-reuse` runs selected the skill and gave the expected cursor and `jasperreports-jaxen` fixes but failed their outcome judges 1–2 and 0–3. A manual rubric review of the second response found every condition met, so the rubric was rewritten as four explicit conditions without changing its requirements; the unchanged case then passed 3–0. Including a third failed diagnostic run and the manual review, API-equivalent usage was about $0.75. This is targeted evidence, not the three-run release gate. The runtime data-source tests above are separate deterministic evidence; no production database or credentials were used.

## Targeted validation of issue #15

Executed November 27, 2026 with Claude Code 2.1.332 and `claude-opus-5-5`. The `export-formats`, `export-compliance` and `export-near-miss` cases each passed once with the plugin, no baseline, threshold 1.0 and local-only reports. Both positive/edge cases invoked `jasperreports:export`; the near miss made no skill call. The compliance outcome passed by a 2–1 judge vote; the other outcome votes were unanimous. Total API-equivalent usage including judges was $0.4026396; subscription authentication consumes plan usage. This is targeted evidence, not the three-run release gate, and does not establish a baseline improvement. The deterministic XLSX and PDF tests above are separate from these guidance-only evals. Visual XLSX/PDF inspection and PDF/A or PDF/UA conformance validation were not performed.

## Targeted validation of issues #11–#14

Executed November 26, 2026 with Claude Code 2.1.332, `claude-opus-5-5`, JasperReports Library 7.1.1, Maven 3.9.11, and Temurin Java 17 plus the locally installed Oracle Java 25. Every listed eval case has one successful with-plugin run, `--ablation none`, and strict score threshold 1.0; this is targeted evidence, not the three-run release gate. The aggregate list-price estimate was $1.7509888, including judges, earlier timeouts and retries; Pro authentication consumes plan usage, and the estimate is not an additional bill.

| Issue | Eval evidence | Result |
| --- | --- | --- |
| #11 `discover` | `discover-project`, `discover-mixed`, `discover-near-miss` | All final runs passed outcome and selection checks; the near miss selected no JasperReports skill. |
| #12 `author` | `author-report`, `author-missing-contract`, `author-near-miss` | All final runs passed; missing requirements invoked `jasperreports:author`, while migration invoked `jasperreports:migrate` instead. |
| #13 `compile-test` | `compile-pipeline`, `compile-xml-only`, `compile-near-miss` | All final runs passed. The two initial 120-second `compile-pipeline` runs timed out; the unchanged case passed after its timeout was raised to 300 seconds. XML-only report validation selected `compile-test`; ordinary application XML did not. |
| #14 `debug` | `debug-expression`, `debug-missing-module`, `debug-near-miss` | All final runs passed outcome and selection checks; the generic Java failure did not select a JasperReports skill. |
| Selection boundary | `unrelated-request` | Passed; no JasperReports skill was invoked. |

The authoring eval's generated 7.x JRXML was compiled and filled against JasperReports 7.1.1, then checked using the exact `BigDecimal` print value and independently parsed PDF text/page count. Normal rows produced `0.30`; empty input produced `0.00`; null label/amount input remained safe and produced the specified `1.25` total. The representative one-page PDF was rendered and visually inspected. The String-input debugging expression was also compiled and filled with `"1.25"` to verify the exact `2.25` result; the original invalid expression and nonnumeric input both failed as expected.

The deterministic report suite passed 9 tests with both Temurin Java 17 and Oracle Java 25. The 10 structural tests passed, and strict native plugin and marketplace validation passed; the plugin directory validator retains its existing missing-icon warning. Machine-generated reports remain ignored local evidence. Earlier failed attempts and single-run eval limitations are retained above; none establishes the full three-run release-acceptance gate or visual inspection of long-text/page-boundary output.

## Initial scaffold verification

Executed with isolated session-local dependencies, without global installation:

| Check | Result |
| --- | --- |
| Python 3.15.2 / PyYAML 6.0.3 repository suite | 7 tests passed |
| Maven 3.9.11 / Temurin 17.0.21.1 / JasperReports 7.1.1 fixture | 6 tests passed |
| Claude Code 2.1.329 strict plugin manifest validation | Passed; six skills and one agent discovered |
| Claude Code 2.1.329 strict marketplace validation | Passed |
| Clean local-profile marketplace install and component inventory | Passed; six skills and one agent installed |
| Claude model-driven behavioral evals | Not run; require authenticated provider access and usage approval |
| Interactive session execution and visual inspection | Not run |
| Remote GitHub rules and CI execution | Not applied/run; local configuration only |

Claude's directory-listing check also reports a missing icon. That listing-only warning does not change manifest validation; add an original supported icon before directory submission. The verification above is a baseline, not a claim that future edits or every catalog skill have been tested.

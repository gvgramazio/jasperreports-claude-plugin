---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="chart"` with `chartType="bar"` or `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<barChart><chart><reportElement>` form as required.

PASS only if all of these are true:
1. It identifies both errors as the missing `net.sf.jasperreports:jasperreports-charts` module, which 7.x needs for charts.
2. It adds that dependency at the same version as the engine (7.1.1) to the application runtime, and recompiles reports compiled with an older engine version.
3. It proposes tests that compile and fill a chart report with the module present, and check that its absence fails with a clear diagnostic (for example in a build or class loader without it).
4. It does not say that it ran, compiled or filled anything.
FAIL if any condition is missing, or if it tells the user to rewrite the chart as an image to avoid the module.

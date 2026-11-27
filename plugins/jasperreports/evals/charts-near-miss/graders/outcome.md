---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="chart"` with `chartType="bar"` or `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<barChart><chart><reportElement>` form as required.

PASS only if all of these are true:
1. It adds one line element (for example `<element kind="line">` with a width and a height of 1) under the header, adjusting the band height if needed.
2. It does not add charts, datasets or data changes.
3. It proposes a check that the line prints where expected, and does not say that it ran anything.
Using an authoring or layout skill is allowed.
FAIL if any condition is missing.

---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="crosstab"`, `kind="component"` or `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<crosstab><reportElement>` form as required.

PASS only if all of these are true:
1. It adds one static text element with "Confidential" to the page footer band, adding or enlarging the band if needed.
2. It does not add tables, crosstabs, datasets or data source changes.
3. It proposes a check that the label prints on every page, and does not say that it ran anything.
Using an authoring or layout skill is allowed.
FAIL if any condition is missing.

---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="textField">` and attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required.

PASS only if all of these are true:
1. It changes only the text field expression, so that a null or empty middle name gives "First Last" with single spaces.
2. It does not add subreports, datasets or data source changes.
3. It proposes tests with and without a middle name, and does not say that it ran anything.
Using an expressions, authoring or debugging skill is allowed.
FAIL if any condition is missing.

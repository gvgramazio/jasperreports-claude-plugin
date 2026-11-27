---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="textField">` and attributes such as `evaluationTime` written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required.

PASS only if all of these are true:
1. It changes only visual properties. Adding a filled background rectangle, an opaque element, a style or a `forecolor` attribute counts as visual.
2. It leaves variables, groups, expressions and evaluation times unchanged.
3. It suggests compiling and visually checking the output, and does not say that it rendered anything.
Using an authoring or styling skill is allowed.
FAIL if any condition is missing.

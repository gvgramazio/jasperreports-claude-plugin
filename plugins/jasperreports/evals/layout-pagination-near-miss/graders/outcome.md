---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="textField">` and attributes such as `textAdjust`, `positionType` and `stretchType` written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required.

PASS only if all of these are true:
1. It declares a `Region` parameter of type `java.lang.String`.
2. It replaces the hard-coded value with a bound `$P{Region}` query parameter, not `$P!{Region}` string substitution.
3. It leaves bands and element positions unchanged.
4. It suggests compiling and filling with a sample region, and does not say that it ran anything.
Using a data source or authoring skill is allowed.
FAIL if any condition is missing.

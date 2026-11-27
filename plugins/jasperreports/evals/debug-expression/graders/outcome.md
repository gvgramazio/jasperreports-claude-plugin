---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required for 7.x templates.

PASS only if it identifies an expression compilation/type mismatch, preserves
the stated String input contract, proposes explicit BigDecimal conversion with
null/invalid handling consistent with caller requirements, and recommends the
failing compile plus fill/value regression checks without claiming execution.
FAIL if it silently changes the field declaration to BigDecimal while callers
still send String, upgrades the engine, uses floating-point money, or swallows errors.

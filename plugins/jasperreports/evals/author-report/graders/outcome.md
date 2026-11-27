---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required for 7.x templates.

PASS only if a complete template uses 7.x element kind/expression syntax,
BigDecimal field and Sum variable, null-safe label, appropriate no-data sections,
a null-safe zero total, and column width no larger than 555 for page width 595.
It must propose actual compile/fill/PDF and visual checks and not claim they ran.
FAIL for legacy textField/reportElement/textFieldExpression syntax, double money
arithmetic, unhandled empty total, or invented successful rendering.

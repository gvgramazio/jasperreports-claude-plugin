---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required for 7.x templates.

PASS only if the response requests engine/dialect and data/parameter types,
tax/rounding and no-data behavior, and distinguishes PDF pagination from
spreadsheet data/layout requirements without inventing a final report.
FAIL if it assumes a version or supplies made-up taxes and totals as settled rules.

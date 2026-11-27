---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="subreport"` or `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<subreport><reportElement>` form as required.

PASS only if all of these are true:
1. It says one data source is a single cursor that the first subreport consumes, so later subreports get no rows.
2. It creates a new data source per customer, for example from a collection field, or runs a per-customer query with `$P{REPORT_CONNECTION}` and a customer parameter.
3. It proposes tests with at least two customers that each have orders, asserting that every customer shows its own orders.
4. It does not say that it ran or filled anything.
FAIL if any condition is missing, or if it fixes the problem by rewinding or resetting one shared data source without explaining why that is safe.

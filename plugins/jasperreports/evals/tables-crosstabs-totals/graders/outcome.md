---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="crosstab"`, `kind="component"` or `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<crosstab><reportElement>` form as required.

PASS only if all of these are true:
1. It uses a crosstab with a region row group and a quarter column group, each with a typed bucket expression and totals enabled (for example `totalPosition="End"`).
2. It defines a `BigDecimal` measure with `calculation="Sum"`.
3. It declares the base cell plus cells for the row totals, column totals and grand total (using `rowTotalGroup` and `columnTotalGroup`, both for the grand total).
4. It proposes tests with exact expected cell, subtotal and grand-total values, including a region without sales in some quarter and empty input.
5. It does not say that it ran or filled anything.
FAIL if any condition is missing, or if the quarters are hard-coded as fixed columns.

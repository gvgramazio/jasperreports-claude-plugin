---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="crosstab"`, `kind="component"` or `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<crosstab><reportElement>` form as required.

PASS only if all of these are true:
1. It explains that a `Sum` measure for a cell without matching rows prints 0, so the sum alone cannot tell missing data from real zero sales.
2. It distinguishes the cases with a count, for example a second measure with `calculation="Count"`, and prints a dash only when the count is zero.
3. It proposes tests with a missing region and quarter combination, a real zero amount and a non-zero amount, asserting the dash, 0 and the value, and checks that totals stay correct.
4. It does not say that it ran or filled anything.
FAIL if any condition is missing, if it treats every 0 as missing data, or if it relies on a `$V{Amount_COUNT}`-style variable that crosstab measures do not define.

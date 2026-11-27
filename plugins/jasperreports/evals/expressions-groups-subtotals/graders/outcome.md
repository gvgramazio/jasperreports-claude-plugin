---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="textField">` and attributes such as `evaluationTime` written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required.

PASS only if all of these are true:
1. It uses BigDecimal Sum variables: one reset per region group and one report-level total.
2. The region header total uses `evaluationTime="Group"` with the region `evaluationGroup`.
3. The title total uses `evaluationTime="Report"`.
4. It handles null amounts or a null sum explicitly, and says the input must be ordered by region.
5. It proposes tests with exact expected values and does not say that it ran or filled anything.
FAIL if any condition is missing, or if it uses Double arithmetic for the amounts or invents rounding rules.

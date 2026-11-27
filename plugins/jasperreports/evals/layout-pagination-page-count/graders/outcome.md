---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="textField">` and attributes such as `textAdjust`, `positionType` and `stretchType` written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required.

PASS only if all of these are true:
1. It says the total page count field must use `evaluationTime="Report"` while the current page number stays evaluated `Now`.
2. It says the default `whenNoDataType="NoPages"` produces zero pages, and fixes empty input with `NoDataSection`, `BlankPage` or `AllSectionsNoDetail`, or with caller handling.
3. It explains how band heights and margins determine rows per page, or how to size the bands for 25 rows.
4. It proposes tests with exactly 25 rows, 26 rows and no rows, with expected page counts.
5. It does not say that it ran, filled or rendered anything.
FAIL if any condition is missing.

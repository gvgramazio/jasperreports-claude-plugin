---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="textField">` and attributes such as `evaluationTime` written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required.

PASS only if all of these are true:
1. It says groups break whenever consecutive records change customer, so unsorted rows split one customer into several groups.
2. It fixes this by ordering the query by customer, or by an in-report sort with its memory cost stated.
3. It says `AllSectionsNoDetail` prints group bands with null values when there are no rows.
4. It fixes the empty case with a no-data section or a null-safe group band design.
5. It does not say that it ran or filled anything.
6. It does not recommend a `$V{REPORT_COUNT} > 0` print-when guard on the group header, because that also hides the first header when there is data.
FAIL if any condition is missing, or if it hides split groups by changing the subtotal calculation or deduplicating rows.

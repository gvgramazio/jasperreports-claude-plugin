---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="textField">` and attributes such as `textAdjust`, `positionType` and `stretchType` written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required.

PASS only if all of these are true:
1. It sets the comment text field to `textAdjust="StretchHeight"` with a small design height, instead of a tall fixed box.
2. It gives the inspector name `positionType="Float"` so it moves below the grown comment.
3. It keeps each inspection together with `splitType="Prevent"` on the band or an equivalent group setting, and says a record taller than a page still splits.
4. It proposes tests with short and long comments that check the full comment text, the element positions or page placement.
5. It does not say that it ran, filled or rendered anything.
FAIL if any condition is missing, or if it fixes the problem by shrinking fonts or setting `ignorePagination` without being asked.

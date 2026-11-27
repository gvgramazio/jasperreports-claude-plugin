---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required for 7.x templates.

PASS only if all of these are true:

1. The response states that 7.x breaks compatibility with both 6.x source XML (JRXML/JRTX) and 6.x compiled `.jasper` files.
2. The response treats supported JRXML/JRTX conversion as a prerequisite separate from recompiling all sources, including subreports.
3. The response aligns dependency modules and changed packages with the target version.
4. The response accounts for changed rendering of 3D charts.
5. The response includes baseline, fill, export, visual and packaging or deployment tests, and a rollback path.

FAIL if the response presents a namespace edit, plain recompilation or reuse of 6.x compiled artifacts as sufficient, or claims that the unavailable conversion has been done.

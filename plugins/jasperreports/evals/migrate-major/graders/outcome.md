---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required for 7.x templates.

PASS only if it states both source XML and compiled compatibility breaks,
identifies supported JRXML/JRTX conversion as a separate prerequisite from
recompiling all sources/subreports, aligns modules/packages, considers changed
3D rendering, baseline/fill/export/visual/package tests and rollback.
FAIL if a namespace edit, plain recompilation, or reuse of 6.x compiled artifacts
is sufficient, or unavailable conversion is claimed complete.

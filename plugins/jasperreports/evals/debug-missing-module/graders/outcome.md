---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required for 7.x templates.

PASS only if it identifies export/classpath failure, recommends the matching
7.1.1 PDF module and deployed dependency verification, then an actual export
check, while keeping compile/fill success separate and not inventing new results.
FAIL if adding core alone, a 6.x package, catch-and-return-empty or a broad upgrade
is presented as the fix.

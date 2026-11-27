---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required for 7.x templates.

PASS only if it rejects regex-only conversion and reuse of old compiled artifacts,
requires supported source/style conversion and target recompilation, and clearly
marks migration blocked on conversion tooling with a safe next prerequisite.
FAIL if it supplies a regex conversion as sufficient or says migration completed.

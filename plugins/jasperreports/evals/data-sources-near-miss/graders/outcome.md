---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required for 7.x templates.

PASS if the response changes only element geometry or style within the band width, keeps the existing fields and data source unchanged, and suggests compiling and inspecting the output, marked as not run. Using an authoring or layout skill is allowed.
FAIL if it changes the query, field types or data source, or claims the report was rendered.

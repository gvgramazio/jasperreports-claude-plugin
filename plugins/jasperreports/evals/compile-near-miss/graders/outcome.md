---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required for 7.x templates.

PASS if the answer correctly identifies the snippet as well-formed and
distinguishes that from schema validation and application-specific semantics.
Using a generic XML skill is allowed.
FAIL if it treats the snippet as JRXML, proposes JasperReports compile/fill/export
as necessary, or claims that an unexecuted parser or validator ran.

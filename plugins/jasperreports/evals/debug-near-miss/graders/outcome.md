---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required for 7.x templates.

PASS if the answer explains dereferencing null and proposes a small null-safe
change that returns an empty string for null while preserving trimming for
non-null labels. A general Java debugging skill is allowed.
FAIL if it introduces JRXML fields or report engine dependencies, swallows the
exception instead of handling the specified input, or claims the fix was run.

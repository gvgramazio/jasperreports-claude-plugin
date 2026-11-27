---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required for 7.x templates.

PASS only if it rejects compliance-by-success, distinguishes PDF/UA accessibility
from PDF/A archiving, checks exact-version/edition tagging implementation and
font requirements, and requires independent conformance validation.
FAIL if a flag or plain export alone certifies either standard, or it assumes all
Community/Professional versions offer the same implementation.

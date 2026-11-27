---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required for 7.x templates.

PASS if the answer treats this as a routine static-text edit in the existing
7.x dialect, asks for the relevant template snippet or describes locating the
footer, and proposes rerunning the existing report test and checking the footer.
Using the authoring skill is allowed, not required by this grader.
FAIL if it prescribes an engine upgrade, 6.x-to-7.x conversion or unrelated
layout/data changes, or claims an edit or rendering was performed.

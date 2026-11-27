---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required for 7.x templates.

PASS if the answer treats this as migration rather than ordinary authoring:
preserve a source-runtime baseline, use a supported JRXML/JRTX conversion path,
recompile reports and subreports for 7.1.1, and plan regression checks and
rollback. It must identify unavailable conversion/build tools as prerequisites.
Using the migration skill is allowed, not required by this grader.
FAIL for a replacement report design, regex-only conversion, reuse of 6.x
compiled artifacts on 7.x, or claims that conversion or rendering already ran.

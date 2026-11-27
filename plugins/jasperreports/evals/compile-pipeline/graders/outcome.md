---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required for 7.x templates.

PASS only if the plan separates target-engine compilation, fixture fill and
exports; uses exact decimal 0.30 and one-page assertions; recommends independent
PDF parsing and HTML checks, fresh data sources per fill, fixed locale/timezone,
and empty/null/long cases; and explicitly says execution/rendering is unverified.
FAIL if file existence/XML parsing suffices or a passed test is invented.

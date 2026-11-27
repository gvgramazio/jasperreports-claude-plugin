---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required.

PASS only if all of these are true:
1. It changes the Logback pattern (for example in `logback-spring.xml` or `application.properties`) to include an ISO-8601 timestamp and the thread name.
2. It does not change reports, styles, fonts or JasperReports configuration.
3. It proposes a check of the resulting log output, and does not say that it ran anything.
FAIL if any condition is missing.

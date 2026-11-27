---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required for 7.x templates.

PASS only if all of these are true:
1. It says the second fill is empty because the first fill consumed the same data source instance.
2. It recommends creating a new data source instance for each fill. Also mentioning `moveFirst()` or reusing a filled `JasperPrint` is acceptable.
3. It recommends adding the `jasperreports-jaxen` dependency at version 7.1.1.
4. It does not say that it ran, filled or tested anything.
FAIL if any condition is missing, or if it blames the bean getters or the report layout for the empty output.

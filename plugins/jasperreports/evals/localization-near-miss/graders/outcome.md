---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required.

PASS only if all of these are true:
1. It adds German and French translation resources and uses react-i18next (for example `useTranslation` and `t(...)`) in the menu component.
2. It does not involve JasperReports, report templates or resource bundles for reports.
3. It proposes tests for the menu in both languages, and does not say that it ran anything.
FAIL if any condition is missing.

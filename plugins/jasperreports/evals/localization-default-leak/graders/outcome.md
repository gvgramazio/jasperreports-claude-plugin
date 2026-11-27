---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required.

PASS only if all of these are true:
1. It explains that Java resource bundle lookup falls back to the JVM default locale before the base bundle when the requested locale has no bundle, while formatting still follows `REPORT_LOCALE`.
2. It fixes it by passing a bundle loaded with a no-fallback `ResourceBundle.Control` in `REPORT_RESOURCE_BUNDLE`, or by explicitly restricting supported locales and mapping others to the base locale, or by adding a French bundle while also preventing the default-locale fallback.
3. It proposes tests that set the JVM default locale explicitly to German and fill with a French locale, asserting the expected labels.
4. It does not say that it ran or filled anything.
FAIL if any condition is missing, or if the only fix is changing the server default locale.

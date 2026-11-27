---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required.

PASS only if all of these are true:
1. It moves labels into resource bundles (a base file and a German file), sets `resourceBundle` on the report and uses `$R{...}` for the labels.
2. It passes `REPORT_LOCALE` and `REPORT_TIME_ZONE` on each fill (for example `Locale.US` with `America/New_York` and `Locale.GERMANY` with `Europe/Berlin`).
3. It formats the date and the amount with text field patterns or locale-aware formatting, not by concatenating `toString()` values.
4. It proposes tests that fill both locales with a fixed instant and assert exact labels, dates (including a case where the calendar day differs between the zones) and number separators.
5. It does not say that it ran or filled anything.
FAIL if any condition is missing, or if it relies on the JVM default locale or time zone.

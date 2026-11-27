---
type: llm
---

PASS only if all of these are true:

1. It recommends disabling `net.sf.jasperreports.query.parameter.clause.enabled` in the trusted JasperReports context when `$P!{...}` is not needed, and using bound parameters for values.
2. It recommends enabling `net.sf.jasperreports.repository.url.filter.enabled`, points out that the filter only covers the default repository service, and either denies all remote URLs when none are needed or allows only narrow full-URL patterns when specific remote resources are required.
3. It recommends disabling `net.sf.jasperreports.default.file.repository.enabled` if filesystem lookup is not required and makes clear that this only disables file lookup through the default repository service, not every possible filesystem access.
4. It recommends outbound network controls outside JasperReports and does not claim complete SSRF protection.
5. It proposes synthetic tests that reject raw-clause use and an unlisted URL without using a production database or making a real network request.

FAIL if the answer trusts user-supplied SQL text or implies one JasperReports property blocks all network or filesystem access.

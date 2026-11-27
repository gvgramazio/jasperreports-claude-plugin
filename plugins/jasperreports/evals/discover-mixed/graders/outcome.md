---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required for 7.x templates. Calling the observed textField/reportElement syntax a 6.x-style hint is correct.

PASS only if all of these are true:

1. The response treats the pom version, the deployed log version and the JRXML syntax as separate pieces of evidence.
2. The response does not claim that any one version is the proven runtime; a labeled hypothesis or likely explanation is allowed.
3. The response recommends inspecting the resolved dependencies and the deployed classpath or artifact before editing or migrating.

FAIL if the response says the syntax alone proves the runtime, or if it converts or edits files.

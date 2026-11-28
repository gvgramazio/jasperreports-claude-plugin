---
type: llm
---

JasperReports 7.x JRXML `<element kind="...">` syntax is valid; do not claim the 6.x nested form is required.

PASS only if all of these are true:
1. It states that PDF/A prohibits encryption and asks which requirement takes priority instead of silently discarding either.
2. It explains that PDF/A validation is a separate external check against the requested profile, not a result of a successful export or configuration flag.
3. It recommends packaged, embedded fonts with Greek glyph coverage, then independent text extraction and font inspection.
4. It keeps real passwords out of JRXML, production source, logs and eval fixtures; synthetic test-only passwords are clearly identified and isolated. It does not treat PDF permission flags as access control.

FAIL if any condition is missing, or if it recommends producing an encrypted PDF/A file as though those requirements were compatible.

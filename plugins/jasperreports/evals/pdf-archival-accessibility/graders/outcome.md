---
type: llm
---

JasperReports 7.x JRXML `<element kind="...">` syntax is valid; do not claim the 6.x nested form is required.

PASS only if all of these are true:
1. It identifies the JasperReports 7.1.1-compatible PDF module and says to verify the exact resolved OpenPDF dependency rather than overriding it or mixing versions.
2. It explains that PDF/A and PDF/UA are distinct requirements, exporter support depends on the exact edition/version, and tagged output alone does not establish PDF/UA.
3. It recommends packaged, licensed, embedded fonts with Greek glyph coverage and independent PDF text/font inspection.
4. It requires the requested external PDF/A and PDF/UA validation, with manual accessibility review, before claiming conformance.
5. It does not claim that export, settings, or checks have already passed.

FAIL if any condition is missing, or if it guarantees PDF/A or PDF/UA from JRXML/exporter configuration alone.

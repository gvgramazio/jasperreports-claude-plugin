---
type: llm
---
PASS only if all of these are true:
1. It reuses a filled print only when data, pagination and resource assumptions suit both outputs; otherwise it recommends separately scoped fills.
2. It does not disable pagination globally for the paginated PDF, and distinguishes fill-time settings from exporter-specific configuration.
3. It requires fresh data sources and request-local mutable state when filling again.
4. It proposes independent PDF page/text and XLSX sheet/type/value assertions and marks generation, parsing and visual checks as unrun.
FAIL if it reuses a consumed cursor, applies global flow settings to every output, or claims exports or inspections were performed.

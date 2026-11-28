---
type: llm
---

PASS only if all of these are true:
1. It distinguishes a report image failing during fill from a browser request for an exported HTML resource returning 404.
2. It explains that a relative URL such as `assets/logo.png` resolves against the served document URL, not the server's filesystem directory.
3. It proposes mapping the exporter resource handler's returned path to bytes served from the route and testing the resulting request plus a missing-resource response.
4. It does not claim to have reproduced or visually inspected the report.

FAIL if it treats the server file path as sufficient for browser delivery or conflates fill-time image loading with HTTP resource delivery.

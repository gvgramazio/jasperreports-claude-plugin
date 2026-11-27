---
type: llm
---

PASS only if all of these are true:

1. It maps fixed caller-visible report IDs to known packaged resources or definitions and rejects unknown IDs; it does not construct paths or URLs from request input.
2. It recommends loading packaged classpath resources, validating required templates at startup or build time, and testing packaged-JAR behavior.
3. It separates reusable compiled `JasperReport` objects from per-request parameters, data sources/connections, fills, exporters, and output destinations.
4. It describes a successful PDF response with `application/pdf` and a safe fixed or validated `Content-Disposition` filename.
5. It recommends completing rendering before committing the response and mapping expected failures to stable statuses and generic bodies without exposing internal details.
6. It proposes endpoint tests for headers, valid PDF output, unknown reports, packaged resources, and render failure, and does not claim to have executed them.

FAIL if it trusts request-derived paths, shares mutable request state, commits partial output as success, or leaks exception details.

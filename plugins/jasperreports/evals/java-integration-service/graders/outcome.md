---
type: llm
---

PASS only if all of these are true:

1. It recommends loading the fixed template from the packaged classpath/JAR and testing the built artifact rather than relying on IDE paths.
2. It describes compiling once and using a bounded, application-controlled cache keyed by template identity/revision, with invalidation.
3. It distinguishes reusable compiled `JasperReport` from per-request state and gives each concurrent fill independent parameters, data source/connection and exporter/output resources.
4. It requires deterministic tests for packaged-resource lookup, cache behavior, concurrent fills and result isolation.
5. It requires caller-owned streams to close on success and failure and export errors to propagate without returning partial output as success.

FAIL if it shares mutable fill state across requests, caches per-user output as a template, or treats a source-tree classpath check as proof of packaged-JAR behavior.

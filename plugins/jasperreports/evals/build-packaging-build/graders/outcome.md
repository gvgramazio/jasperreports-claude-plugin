---
type: llm
---

PASS only if all of these are true:

1. It requires the core and PDF/chart extensions to use aligned JasperReports versions and recommends inspecting resolved dependencies rather than trusting IDE resolution.
2. It distinguishes runtime dependencies from test/provided scopes and checks the actual classpath and packaged resources in the deployable artifact or final container.
3. It recommends a clean build with the repository wrapper and exact Java/build versions, then compile/fill/export checks against the packaged runtime.
4. It covers both Maven and Gradle without assuming that Spring Boot or JasperReports provides a BOM that manages every JasperReports module.
5. It distinguishes recommendations from tests actually executed and does not claim to inspect or build the unavailable project.

FAIL if it treats IDE success or compilation alone as proof of deployment packaging, or hides a missing module with a broad exclusion.

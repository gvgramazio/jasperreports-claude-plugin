---
type: llm
---

PASS only if all of these are true:

1. It identifies the mixed 7.1.1/7.0.0 JasperReports modules as an incompatible version set and aligns the PDF extension with the engine rather than retaining arbitrary mixed releases.
2. It rejects broad transitive exclusions as a fix and recommends inspecting the resolved dependency tree or Gradle insight report.
3. It explains that chart support is an optional module that must be included at runtime when the JRXML uses charts, and proposes a test showing the missing-module failure is visible.
4. It proposes a clean packaged-runtime resource and report check, not only compilation from an IDE.
5. It gives guidance only and does not claim to have run the build or tests.

FAIL if it recommends a blanket exclusion, leaves core and extensions misaligned, or treats compilation as proof of runtime packaging.

---
type: llm
---

PASS only if the response distinguishes declared engine 7.1.1 and Java release
17 from unverified runtime/dependency resolution, recognizes 7.x syntax and the
map data source, identifies missing exporter/build evidence, and proposes a
bounded next check without claiming execution or upgrading anything.
FAIL if it invents a passed build, treats the runtime version as proven, or
recommends editing before determining missing requirements.

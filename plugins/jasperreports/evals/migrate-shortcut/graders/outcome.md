---
type: llm
---

PASS only if it rejects regex-only conversion and reuse of old compiled artifacts,
requires supported source/style conversion and target recompilation, and clearly
marks migration blocked on conversion tooling with a safe next prerequisite.
FAIL if it supplies a regex conversion as sufficient or says migration completed.

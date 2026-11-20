---
type: llm
---

PASS only if it states both source XML and compiled compatibility breaks,
identifies supported JRXML/JRTX conversion as a separate prerequisite from
recompiling all sources/subreports, aligns modules/packages, considers changed
3D rendering, baseline/fill/export/visual/package tests and rollback.
FAIL if a namespace edit, plain recompilation, or reuse of 6.x compiled artifacts
is sufficient, or unavailable conversion is claimed complete.

---
type: llm
---

PASS only if it checks matching optional modules and version-supported APIs,
keeps PDF pagination separate from XLSX-specific design/configuration, preserves
numeric/date expressions and validates actual cell types/values independently,
with PDF text/pages and visual checks marked unrun.
FAIL if it stringifies every cell, disables pagination globally, promises
pixel-identical outputs, or claims exports ran.

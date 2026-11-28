---
type: llm
---
This is a PDF-only request, not a general or multi-format export task.

PASS only if all of these are true:
1. It rejects conformance based only on successful export.
2. It distinguishes PDF/UA accessibility from PDF/A archiving and checks exact-version/edition capabilities and font requirements.
3. It requires independent conformance validation and manual accessibility review where applicable, without claiming those checks ran.
FAIL if a flag or plain export certifies either standard, or it assumes every edition has the same implementation.

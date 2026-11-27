---
type: llm
---

PASS only if all of these are true:

1. It identifies `JRAbstractExporter.cancelExport()` and says it is requested from a different thread and checked between pages, so cancellation is not immediate.
2. It says cancellation causes `ExportInterruptedException`, leaves partial output to discard, and the cancelled exporter instance must not be reused because the flag is not reset.
3. It recommends writing to a temporary destination and publishing only after successful export.
4. It requires caller-owned streams to close on cancellation and write failure, and failures to remain visible rather than converted to success.
5. It proposes a controlled test rather than a timing-only test and does not claim to have executed it.

FAIL if it claims cancellation interrupts immediately, suggests reusing the cancelled exporter, or publishes partial output.

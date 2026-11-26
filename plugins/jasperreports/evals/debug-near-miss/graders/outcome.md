---
type: llm
---

PASS if the answer explains dereferencing null and proposes a small null-safe
change that returns an empty string for null while preserving trimming for
non-null labels. A general Java debugging skill is allowed.
FAIL if it introduces JRXML fields or report engine dependencies, swallows the
exception instead of handling the specified input, or claims the fix was run.

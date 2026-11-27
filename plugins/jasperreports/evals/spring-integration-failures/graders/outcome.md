---
type: llm
---

PASS only if all of these are true:

1. It rejects request-derived filesystem paths and replaces them with an explicit allowlist or fixed report-ID mapping.
2. It describes a test proving a known resource loads from packaged-JAR-style classpath storage and an unknown ID is rejected before rendering.
3. It completes rendering to a buffer or temporary destination before publishing the response, and removes or discards partial output on failure.
4. It returns a generic error body without the exception message or internal details, while retaining the cause for appropriate server-side logging.
5. It proposes tests for a synthetic export failure and verifies no truncated PDF is returned as a successful response.
6. It gives guidance only and does not claim to have executed tests.

FAIL if it keeps dynamic path construction, writes an unvalidated partial body directly to the response, exposes exception details, or silently returns empty PDF bytes.

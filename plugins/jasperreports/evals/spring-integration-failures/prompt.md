---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Skill]
tags: [edge, "skill:spring-integration"]
---

Our Spring Boot 3 Java service accepts `/reports/{name}` and currently joins
`name + ".jrxml"` to a reports directory before compiling it. A failure during
PDF export sometimes leaves a truncated response, and an exception message is
returned to the caller. Propose a safer routing and response design and the
smallest tests that prove unknown IDs, packaged-JAR lookup, output failure,
and response cleanup are handled correctly. Guidance only; do not claim to
run tests.

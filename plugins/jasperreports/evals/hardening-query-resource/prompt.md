---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [edge, "skill:hardening"]
---

In our JasperReports 7.1.1 service, a report parameter can supply SQL clause
text through `$P!{Clause}`, and report images can use arbitrary HTTPS URLs.
We only need fixed report queries and classpath images. Which context settings
and application controls should we use, and what synthetic negative tests
should verify them? Do not make network requests or use a real database.

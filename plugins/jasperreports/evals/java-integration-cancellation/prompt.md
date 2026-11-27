---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [edge, "skill:java-integration"]
---

Our Java 17 service uses JasperReports 7.1.1 to export a large PDF. A caller
may cancel while the export is running, and the output is written to a file.
Which API and lifecycle behavior should the service account for? How should a
test verify cancellation and a write failure without publishing incomplete
output or leaking the stream? Do not claim to run a test.

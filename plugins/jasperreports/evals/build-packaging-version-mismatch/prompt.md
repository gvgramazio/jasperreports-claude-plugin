---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Skill]
tags: [edge, "skill:build-packaging"]
---

Our build has `jasperreports` 7.1.1 and `jasperreports-pdf` 7.0.0, while
chart JRXML fails only in CI. A developer suggests excluding every
transitive JasperReports dependency until the build passes. Explain how to
diagnose and correct the graph, what a missing optional module test should
prove, and how to verify the clean packaged runtime. Do not claim to run the
build.

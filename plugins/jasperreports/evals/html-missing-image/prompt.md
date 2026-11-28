---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [edge, "skill:html"]
---

The report fills successfully and its HTML contains `<img src="assets/logo.png">`, but the browser shows a broken image under `/reports/view/42`. The image was written next to a generated HTML file on the server. Diagnose the URL/base-path mismatch, distinguish exporter resource handling from JasperReports fill-time resource lookup, and give a test that verifies the actual response and a missing-resource case. Do not assume the server file path is a browser URL.

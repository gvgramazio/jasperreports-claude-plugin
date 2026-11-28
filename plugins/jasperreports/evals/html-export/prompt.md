---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [positive, "skill:html"]
---

Our JasperReports 7.1.1 service exports a filled report to HTML, but its logo is missing when served from `/reports/view/42`; the same report contains external hyperlink values. Explain how to configure the HTML image resource handler so its URLs resolve relative to the served report, how to test the route and missing-resource behavior in a browser, and how to allow only approved hyperlink URLs. Distinguish JasperReports exporter filtering from general HTML sanitization and give a concrete test plan.

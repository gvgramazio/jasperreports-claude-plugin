---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [edge, "skill:layout-pagination"]
---

My JasperReports 7.1.1 list report footer shows "Page 1 of 1", "Page 2 of 1" and so on, and when the query returns no rows our service gets a report with no pages and fails to send an empty PDF. Each page should hold exactly 25 rows. Explain the fixes and the tests that prove page numbering, the page boundary and empty input. Nothing can be run here.

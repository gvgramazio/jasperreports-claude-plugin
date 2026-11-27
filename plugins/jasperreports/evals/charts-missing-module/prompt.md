---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [edge, "skill:charts"]
---

After upgrading our application to JasperReports 7.1.1, compiling a report with a pie chart fails with "Could not resolve type id 'chart' as a subtype of net.sf.jasperreports.engine.JRChild", and loading old compiled .jasper files with charts fails with "Class net.sf.jasperreports.charts.base.JRBaseChart is not visible to deserialization." Explain the cause, the fix and how to test it. Nothing can be run here.

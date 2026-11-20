---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [edge, "skill:debug"]
---

My JasperReports 7.1.1 report compiles and fills, but exporting fails with
ClassNotFoundException: net.sf.jasperreports.pdf.JRPdfExporter.
The deployed dependency list contains only jasperreports core, not a PDF module.
What stage failed and what should I change and verify? Do not run or invent logs.

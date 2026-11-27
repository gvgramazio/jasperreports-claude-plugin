---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [positive, "skill:subreports-datasets"]
---

My JasperReports 7.1.1 invoice report has a line-items subreport whose expression is "src/main/resources/reports/invoice-lines.jasper". It works in the IDE but fails with "Resource not found" when the Spring Boot application runs from its JAR. The parent also needs each invoice's line total from the subreport, printed next to the subreport. Show the JRXML and Java changes, and how to test them. Nothing can be run here.

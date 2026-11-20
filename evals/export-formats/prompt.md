---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [positive, "skill:export"]
---

Configure JasperReports 7.1.1 output for both paged PDF and XLSX with numeric
amount cells and date cells. Core is installed; exporter modules need checking.
PDF should keep page breaks; Excel should not fragment the table into many
empty columns. Give scoped settings/design changes and output assertions.
No actual build/export tools are available.

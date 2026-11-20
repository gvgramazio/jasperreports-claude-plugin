---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [positive, "skill:author"]
---

Draft a simple JasperReports 7.1.1 JRXML invoice, using Java 17 expressions.
It is a single-column A4 report, 20-point margins, with Title:String parameter
and label:String and amount:BigDecimal map fields. Show each label and amount,
sum amounts exactly, and print a zero total on empty input. Use a null-safe label.
Only PDF is needed. No compiler or renderer is available here.
Return the template and concrete next validation steps.

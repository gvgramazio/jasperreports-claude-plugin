---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [positive, "skill:debug"]
---

Fix this JasperReports 7.1.1 compile failure, not a migration. The field amount
is declared java.lang.String and this Java expression is used:
$F{amount}.add(new java.math.BigDecimal("1.00")).
The compiler reports that add(BigDecimal) is undefined for String.
The actual map input is a String such as "1.25", and callers require that contract.
No compiler is available to you. What is the smallest correction and regression test?

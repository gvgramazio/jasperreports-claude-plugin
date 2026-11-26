---
max_turns: 6
timeout_seconds: 300
allowed_tools: [Read, Glob, Grep, Skill]
tags: [positive, "skill:compile-test"]
---

Design a regression test for my JasperReports 7.1.1 Java 17 report using map
fields label:String and amount:BigDecimal, a Sum total, PDF and HTML exports.
Two rows are 0.10 and 0.20; expected total is 0.30 and PDF has one page.
We already use Maven and JUnit. Include empty/null/long input and repeated fills.
You cannot run Java here. Explain exact assertions and resource handling.

---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [edge, "skill:tables-crosstabs"]
---

My JasperReports 7.1.1 crosstab sums BigDecimal amounts by region and quarter. Where a region had no sales in a quarter, the cell prints 0, but the business wants a dash there and still wants real zero sales to print 0. Explain why it happens and how to fix and test it. Nothing can be run here.

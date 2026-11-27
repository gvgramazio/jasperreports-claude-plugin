---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [edge, "skill:expressions-groups"]
---

In my JasperReports 7.1.1 report grouped by customer, the same customer appears in several separate groups with partial subtotals, and when the query returns no rows the output shows a group footer reading "Subtotal null: 0". The data comes from `SELECT customer, amount FROM invoices` and the report uses whenNoDataType="AllSectionsNoDetail". Explain both behaviors and the fixes without changing the totals' business meaning. I cannot run anything here.

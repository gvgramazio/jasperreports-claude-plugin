---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [edge, "skill:spreadsheets"]
---

In JasperReports 7.1.1, our XLSX amount fields are Strings such as `"12.50"`. Turning on `detectCellType` still leaves them as text, the JasperReports total is shown as a label string, and null amounts should be blank. We also want a live Excel formula. Explain the root causes, the formula property and how to verify the resulting cell types, values and formula without claiming the workbook was opened or recalculated.

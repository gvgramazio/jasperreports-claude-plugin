---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [positive, "skill:spreadsheets"]
---

We use JasperReports 7.1.1 and need an XLSX invoice workbook with a named sheet, numeric decimal amounts and totals, typed dates, one merged title row, a formula total, and blank cells for null amounts. It spans multiple PDF pages but should normally remain one sheet. Explain the version-appropriate configuration and a concrete Apache POI verification plan. We have not run the export; do not say that it was tested.

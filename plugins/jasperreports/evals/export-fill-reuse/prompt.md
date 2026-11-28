---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Skill]
tags: [edge, "skill:export"]
---
We are designing JasperReports 7.1.1 exports for both paginated PDF and a flow-oriented XLSX workbook. Before implementing, should we reuse one filled JasperPrint and globally disable pagination, or fill separately when the formats need different pagination/resource assumptions? Explain the scope of fill versus exporter settings, fresh data-source ownership when refilling, and independent output assertions. Give guidance only; no files or runtime are available and no error has been reported.

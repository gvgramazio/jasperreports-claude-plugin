---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [positive, "skill:data-sources"]
---

My JasperReports 7.1.1 orders report runs `SELECT customer, amount FROM orders WHERE region = '$P!{Region}' ORDER BY $P!{SortColumn}` against a JDBC connection, and both values come from a web form. Show the corrected query and Java fill code, how the connection should be handled, and which tests prove it is safe with null and empty results. No database or build tools are available here.

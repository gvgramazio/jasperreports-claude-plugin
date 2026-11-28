---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [positive, "skill:data-exports"]
---

Our JasperReports 7.1.1 report needs a CSV feed with `id`, `name`, and `amount` in that order. Names can contain semicolons, quotes and line breaks; the consumer expects UTF-8, semicolon fields, CRLF records and an agreed null policy. Some values may start with `=` and the file may be opened in a spreadsheet. Explain a metadata-export configuration and a concrete independent-parser test plan, including how formula protection affects values. Do not claim to have tested our report.

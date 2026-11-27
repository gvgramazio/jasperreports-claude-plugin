---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [edge, "skill:localization"]
---

Our JasperReports 7.1.1 reports have statement.properties (English) and statement_de.properties. On the production server, which runs with a German default locale, French customers get German labels while their dates and numbers are French. On developer machines with an English default they get English labels. Explain why and how to fix and test it. Nothing can be run here.

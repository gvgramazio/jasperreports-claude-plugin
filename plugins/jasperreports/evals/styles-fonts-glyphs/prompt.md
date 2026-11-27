---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [positive, "skill:styles-fonts"]
---

My JasperReports 7.1.1 report uses fontName="SansSerif". In the IDE the PDF looks fine, but on our headless Linux server the Greek and Polish customer names are missing from the PDF, with no error. We may ship our own licensed TTF fonts. Explain the cause, show the font packaging and JRXML changes, and how to test them. Nothing can be run here.

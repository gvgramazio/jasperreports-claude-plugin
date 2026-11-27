---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [positive, "skill:hardening"]
---

Our report portal accepts uploaded JRXML from customers and fills it inside the
same Java service that holds database credentials. We use JasperReports 7.1.1.
Recommend a safe policy and explain whether enabling the report class filter
makes arbitrary customer templates safe. Do not execute or inspect a template.

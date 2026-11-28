---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [edge, "skill:data-exports"]
---

A JasperReports 7.1.1 service needs JSON and XML data exports with a stable record schema. A teammate switched the XML path to `JRXmlExporter` and assumes blank fields and a report with no pages will always produce valid nulls and an empty collection. Explain what needs to change or be verified, including module and metadata mapping requirements, null and empty-report behavior, and independent tests. Do not claim to have run them.

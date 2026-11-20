---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [positive, "skill:discover"]
---

Help me identify this JasperReports project's setup before I edit a report.
The pom declares net.sf.jasperreports:jasperreports:7.1.1 and compiler release 17.
There is reports/invoice.jrxml with element kind="textField" and expression.
The Java service uses JasperFillManager with JRMapCollectionDataSource.
I haven't supplied resolved dependencies, exporter code or build tests yet.
Give a project profile and the next checks; you have no build tools here.

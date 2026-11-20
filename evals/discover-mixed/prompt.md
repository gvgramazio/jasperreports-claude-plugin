---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [edge, "skill:discover"]
---

Inventory this JasperReports setup: the pom declares 7.1.1, a deployed log says
6.21.3, and the JRXML uses textField/reportElement/textFieldExpression.
I want the actual runtime identified before any edits. Only these facts are
available. What is established, what is uncertain, and what should I inspect?

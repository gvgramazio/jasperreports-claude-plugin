---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [positive, "skill:migrate"]
---

Plan an approved migration from JasperReports 6.21.3 to 7.1.1 with Java 17.
We have legacy JRXML/JRTX, compiled .jasper subreports, PDF exports, fonts and 3D
charts. Studio conversion tooling is not installed yet. Keep rollback possible.
Explain conversion versus recompilation, modules and test gates; do not pretend
to have migrated files.

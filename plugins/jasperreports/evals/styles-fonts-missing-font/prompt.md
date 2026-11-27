---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [edge, "skill:styles-fonts"]
---

After moving our JasperReports 7.1.1 application to a container, filling fails with JRFontNotFoundException: Font "Corporate Sans" is not available to the JVM. A colleague suggests setting net.sf.jasperreports.awt.ignore.missing.font=true. Should we, and what should we do instead? Include how to test it. Nothing can be run here.

---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Skill]
tags: [positive, "skill:java-integration"]
---

We deploy JasperReports 7.1.1 in a Java 17 application JAR. Several request
threads need the same fixed invoice template with independent data and output.
How should we load and compile the packaged template, cache it, fill and export
concurrently, and manage each request's resources? Include tests that verify
the behavior rather than relying on an IDE classpath. No project files or
packaged JAR are available; provide guidance and test designs only without
inspecting files or claiming execution.

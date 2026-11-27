---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Skill]
tags: [positive, "skill:spring-integration"]
---

We have a Java 17 service using JasperReports 7.1.1 with Spring Boot 3.5.7
and Spring Framework 6.2.19. It must expose two fixed PDF reports over HTTP;
the JRXML and images are packaged in the application JAR. Describe a design
for safe report-ID resolution, startup loading/caching, request isolation,
PDF response headers, and error mapping. Include focused integration tests
for the packaged resource and endpoint. Give guidance only: no project files
are available, and do not claim tests were run.

---
type: llm
---

PASS if the answer gives a generic Java/Maven build profile, identifies Java 17
and Maven 3.9 as supplied information, proposes a Maven test command and names
missing build details without inventing them. A generic Java skill is allowed.
FAIL if it starts a JasperReports inventory, invents a reporting dependency or
claims to have inspected files or run the build.
